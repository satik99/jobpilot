package com.satik99.jobpilot.application;

import com.satik99.jobpilot.application.ApplicationDtos.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.satik99.jobpilot.ai.EmbeddingStore;



@Service
@Transactional
public class ApplicationService {

    private final JobApplicationRepository apps;
    private final StatusChangeRepository changes;
    private final EmbeddingStore embeddings;

    public ApplicationService(JobApplicationRepository apps, StatusChangeRepository changes, EmbeddingStore embeddings) {
        this.apps = apps;
        this.changes = changes;
        this.embeddings = embeddings;
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> list(Long userId, ApplicationStatus status, String q) {
        String pattern = "%" + (q == null ? "" : q.trim().toLowerCase()) + "%";
        return apps.search(userId, status, pattern).stream().map(ApplicationDto::from).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationDto get(Long userId, Long id) {
        return ApplicationDto.from(findOwned(userId, id));
    }

    public ApplicationDto create(Long userId, ApplicationRequest req) {
        ApplicationStatus initial = req.status() != null ? req.status() : ApplicationStatus.WISHLIST;
        JobApplication app = new JobApplication(userId);
        app.updateDetails(req);
        app.changeStatus(initial);
        apps.save(app);
        changes.save(new StatusChange(app.getId(), null, initial));
        return ApplicationDto.from(app);
    }

    public ApplicationDto update(Long userId, Long id, ApplicationRequest req) {
        JobApplication app = findOwned(userId, id);
        app.updateDetails(req); // status is changed only through changeStatus()
        embeddings.clearJobEmbedding(id);
        return ApplicationDto.from(apps.saveAndFlush(app));
    }

    public ApplicationDto changeStatus(Long userId, Long id, ApplicationStatus next) {
        JobApplication app = findOwned(userId, id);
        ApplicationStatus previous = app.getStatus();
        if (previous != next) {
            app.changeStatus(next);
            changes.save(new StatusChange(app.getId(), previous, next));
        }
        return ApplicationDto.from(apps.saveAndFlush(app));
    }

    public void delete(Long userId, Long id) {
        apps.delete(findOwned(userId, id));
    }

    @Transactional(readOnly = true)
    public List<StatusChangeDto> timeline(Long userId, Long id) {
        findOwned(userId, id);   // ownership check first
        return changes.findByApplicationIdOrderByChangedAtAsc(id).stream()
                .map(StatusChangeDto::from).toList();
    }

    private JobApplication findOwned(Long userId, Long id) {
        return apps.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }
}