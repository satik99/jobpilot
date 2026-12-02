package com.satik99.jobpilot.resume;

import com.satik99.jobpilot.resume.ResumeDtos.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ResumeService {

    private static final int MAX_RESUMES_PER_USER = 10;

    private final ResumeRepository resumes;
    private final ResumeTextExtractor extractor;

    public ResumeService(ResumeRepository resumes, ResumeTextExtractor extractor) {
        this.resumes = resumes;
        this.extractor = extractor;
    }

    public ResumeDetail upload(Long userId, String title, MultipartFile file) {
        if (resumes.countByUserId(userId) >= MAX_RESUMES_PER_USER) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You can keep up to " + MAX_RESUMES_PER_USER + " resumes. Delete one first.");
        }
        String fileName = safeFileName(file.getOriginalFilename());
        String text = extractor.extract(file);
        String finalTitle = (title == null || title.isBlank())
                ? fileName.replaceFirst("(?i)\\.pdf$", "")
                : title.trim();
        if (finalTitle.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title must be 120 characters or fewer.");
        }
        return ResumeDetail.from(resumes.save(new Resume(userId, finalTitle, fileName, text)));
    }

    @Transactional(readOnly = true)
    public List<ResumeSummary> list(Long userId) {
        return resumes.findByUserIdOrderByCreatedAtDesc(userId).stream().map(ResumeSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public ResumeDetail get(Long userId, Long id) {
        return ResumeDetail.from(findOwned(userId, id));
    }

    public void delete(Long userId, Long id) {
        resumes.delete(findOwned(userId, id));
    }

    Resume findOwned(Long userId, Long id) {
        return resumes.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));
    }

    /** Strip any path ("../../etc/passwd") and unusual characters from the client's filename. */
    static String safeFileName(String original) {
        if (original == null || original.isBlank()) {
            return "resume.pdf";
        }
        String name = original.replaceAll(".*[/\\\\]", "")
                .replaceAll("[^A-Za-z0-9._ -]", "_");
        return name.length() > 255 ? name.substring(0, 255) : name;
    }
}