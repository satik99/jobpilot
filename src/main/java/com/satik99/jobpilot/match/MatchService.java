package com.satik99.jobpilot.match;

import com.satik99.jobpilot.ai.AiFeedbackWriter;
import com.satik99.jobpilot.ai.AiFeedbackWriter.AiFeedback;
import com.satik99.jobpilot.ai.EmbeddingService;
import com.satik99.jobpilot.ai.EmbeddingStore;
import com.satik99.jobpilot.ai.EmbeddingStore.BestMatch;
import com.satik99.jobpilot.ai.EmbeddingStore.PendingJob;
import com.satik99.jobpilot.application.JobApplication;
import com.satik99.jobpilot.application.JobApplicationRepository;
import com.satik99.jobpilot.match.MatchDtos.MatchReportDto;
import com.satik99.jobpilot.match.SkillExtractor.JobSkills;
import com.satik99.jobpilot.match.SkillMatcher.SkillMatch;
import com.satik99.jobpilot.resume.Resume;
import com.satik99.jobpilot.resume.ResumeRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);

    private final JobApplicationRepository apps;
    private final ResumeRepository resumes;
    private final MatchReportRepository reports;
    private final SkillExtractor skills;
    private final EmbeddingStore embeddings;
    private final EmbeddingService embedder;
    private final AiFeedbackWriter feedbackWriter;

    public MatchService(JobApplicationRepository apps, ResumeRepository resumes, MatchReportRepository reports,
                        SkillExtractor skills, EmbeddingStore embeddings, EmbeddingService embedder,
                        AiFeedbackWriter feedbackWriter) {
        this.apps = apps;
        this.resumes = resumes;
        this.reports = reports;
        this.skills = skills;
        this.embeddings = embeddings;
        this.embedder = embedder;
        this.feedbackWriter = feedbackWriter;
    }

    // No surrounding transaction: OpenAI calls take seconds, and holding a DB
    // connection open that long would exhaust the pool under load.
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public MatchReportDto run(Long userId, Long applicationId, Long resumeId) {
        JobApplication app = findApp(userId, applicationId);
        String jd = app.getJobDescription();
        if (jd == null || jd.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Add a job description to this application first.");
        }
        Resume resume = findResume(userId, resumeId);

        // 1. Keyword skills (deterministic)
        JobSkills job = skills.fromJobDescription(jd);
        SkillMatch match = SkillMatcher.compare(job, skills.find(resume.getContent()));
        int skillScore = (int) Math.round(match.coverage() * 100);
        boolean jobHasSkills = !job.required().isEmpty() || !job.optional().isEmpty();

        // 2. Semantic similarity (embeddings), skipped gracefully if OpenAI fails
        Integer semanticScore = null;
        try {
            ensureResumeEmbedding(resume);
            if (!embeddings.jobHasEmbedding(app.getId())) {
                embeddings.saveJobEmbedding(app.getId(), embedder.embed(jd));
            }
            semanticScore = normalise(embeddings.similarity(app.getId(), resume.getId()));
        } catch (RuntimeException e) {
            log.warn("Embedding step failed, using skill score only: {}", e.getMessage());
        }

        // 3. Blend: 60% skills, 40% meaning
        int overall;
        if (semanticScore == null) overall = skillScore;
        else if (!jobHasSkills) overall = semanticScore;
        else overall = (int) Math.round(0.6 * skillScore + 0.4 * semanticScore);

        // 4. Feedback: AI-written, or rule-based fallback
        Optional<AiFeedback> ai = feedbackWriter.write(jd, resume.getContent(), match.missingRequired(), overall);
        String summary = ai.map(AiFeedback::summary).orElseGet(() -> summary(job, match));
        List<String> suggestions = ai.map(AiFeedback::suggestions).orElseGet(() -> suggestions(match));

        MatchReport report = new MatchReport(app.getId(), resume.getId(), overall, skillScore, semanticScore,
                match.matched(), match.missingRequired(), match.missingOptional(), summary, suggestions);
        return MatchReportDto.from(reports.save(report));
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public List<BestMatch> bestMatches(Long userId, Long resumeId) {
        Resume resume = findResume(userId, resumeId);
        ensureResumeEmbedding(resume);
        for (PendingJob job : embeddings.jobsMissingEmbedding(userId, 20)) {
            embeddings.saveJobEmbedding(job.id(), embedder.embed(job.jobDescription()));
        }
        return embeddings.rank(userId, resume.getId(), 10);
    }

    @Transactional(readOnly = true)
    public List<MatchReportDto> history(Long userId, Long applicationId) {
        findApp(userId, applicationId);
        return reports.findByApplicationIdOrderByCreatedAtDesc(applicationId).stream()
                .map(MatchReportDto::from).toList();
    }

    private void ensureResumeEmbedding(Resume resume) {
        if (!embeddings.resumeHasEmbedding(resume.getId())) {
            embeddings.saveResumeEmbedding(resume.getId(), embedder.embed(resume.getContent()));
        }
    }

    /**
     * Raw cosine similarity between a resume and a JD usually lands between ~0.25
     * (unrelated) and ~0.70 (very close). Stretch that range to 0-100.
     * This is a heuristic: tune it with your own data.
     */
    static int normalise(double cosine) {
        double scaled = (cosine - 0.25) / 0.45;
        return (int) Math.round(Math.max(0, Math.min(1, scaled)) * 100);
    }

    private JobApplication findApp(Long userId, Long id) {
        return apps.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    private Resume findResume(Long userId, Long id) {
        return resumes.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
    }

    private static String summary(JobSkills job, SkillMatch m) {
        int req = job.required().size();
        int opt = job.optional().size();
        if (req + opt == 0) {
            return "No known skills were found in this job description, so the score is based on overall similarity.";
        }
        String text = "You match %d of %d required skills".formatted(req - m.missingRequired().size(), req);
        if (opt > 0) {
            text += " and %d of %d nice-to-haves".formatted(opt - m.missingOptional().size(), opt);
        }
        return text + ".";
    }

    private static List<String> suggestions(SkillMatch m) {
        List<String> out = new ArrayList<>();
        m.missingRequired().stream().limit(3).forEach(s -> out.add(
                "If you've used " + s + ", add a resume bullet that proves it (project, outcome, numbers)."));
        if (!m.missingRequired().isEmpty()) {
            out.add("Missing required skills are worth a small project before applying: "
                    + String.join(", ", m.missingRequired()) + ".");
        }
        if (out.isEmpty()) {
            out.add("You cover every required skill. Mirror the job's wording in your summary "
                    + "and lead with your strongest matching project.");
        }
        return out;
    }
}