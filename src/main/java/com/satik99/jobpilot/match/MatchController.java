package com.satik99.jobpilot.match;

import com.satik99.jobpilot.ai.EmbeddingStore.BestMatch;
import com.satik99.jobpilot.auth.AuthDtos.AuthUser;
import com.satik99.jobpilot.match.MatchDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class MatchController {

    private final MatchService service;

    public MatchController(MatchService service) {
        this.service = service;
    }

    @PostMapping("/api/applications/{applicationId}/match")
    @ResponseStatus(HttpStatus.CREATED)
    public MatchReportDto match(@AuthenticationPrincipal AuthUser user, @PathVariable Long applicationId,
                                @Valid @RequestBody MatchRequest req) {
        return service.run(user.id(), applicationId, req.resumeId());
    }

    @GetMapping("/api/applications/{applicationId}/matches")
    public List<MatchReportDto> history(@AuthenticationPrincipal AuthUser user, @PathVariable Long applicationId) {
        return service.history(user.id(), applicationId);
    }

    @GetMapping("/api/resumes/{resumeId}/best-matches")
    public List<BestMatch> bestMatches(@AuthenticationPrincipal AuthUser user, @PathVariable Long resumeId) {
        return service.bestMatches(user.id(), resumeId);
    }
}