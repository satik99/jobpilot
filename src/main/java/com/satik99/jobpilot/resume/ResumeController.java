package com.satik99.jobpilot.resume;

import com.satik99.jobpilot.auth.AuthDtos.AuthUser;
import com.satik99.jobpilot.resume.ResumeDtos.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDetail upload(@AuthenticationPrincipal AuthUser user,
                               @RequestParam("file") MultipartFile file,
                               @RequestParam(value = "title", required = false) String title) {
        return service.upload(user.id(), title, file);
    }

    @GetMapping
    public List<ResumeSummary> list(@AuthenticationPrincipal AuthUser user) {
        return service.list(user.id());
    }

    @GetMapping("/{id}")
    public ResumeDetail get(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.get(user.id(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        service.delete(user.id(), id);
    }
}
