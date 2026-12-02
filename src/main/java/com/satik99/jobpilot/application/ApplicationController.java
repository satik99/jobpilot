package com.satik99.jobpilot.application;

import com.satik99.jobpilot.application.ApplicationDtos.*;
import com.satik99.jobpilot.auth.AuthDtos.AuthUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public List<ApplicationDto> list(@AuthenticationPrincipal AuthUser user,
                                     @RequestParam(required = false) ApplicationStatus status,
                                     @RequestParam(required = false) String q) {
        return service.list(user.id(), status, q);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDto create(@AuthenticationPrincipal AuthUser user,
                                 @Valid @RequestBody ApplicationRequest req) {
        return service.create(user.id(), req);
    }

    @GetMapping("/{id}")
    public ApplicationDto get(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.get(user.id(), id);
    }

    @PutMapping("/{id}")
    public ApplicationDto update(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                 @Valid @RequestBody ApplicationRequest req) {
        return service.update(user.id(), id, req);
    }

    @PatchMapping("/{id}/status")
    public ApplicationDto changeStatus(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                       @Valid @RequestBody StatusRequest req) {
        return service.changeStatus(user.id(), id, req.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        service.delete(user.id(), id);
    }

    @GetMapping("/{id}/timeline")
    public List<StatusChangeDto> timeline(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.timeline(user.id(), id);
    }
}