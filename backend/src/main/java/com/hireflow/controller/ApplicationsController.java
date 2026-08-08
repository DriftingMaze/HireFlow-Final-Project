package com.hireflow.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.ApplicationDTO;
import com.hireflow.service.ApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ApplicationsController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping("/projects/{projectId}/apply")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<Map<String, String>> apply(@AuthenticationPrincipal UserPrincipal principal,
                                                       @PathVariable Long projectId,
                                                       @Valid @RequestBody ApplicationDTO.ApplyRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(applicationService.apply(principal.getId(), projectId, dto)));
    }

    @GetMapping("/projects/{projectId}/applicants")
    @PreAuthorize("hasAnyRole('Client', 'Admin')")
    public ResponseEntity<List<ApplicationDTO.Response>> getApplicants(@AuthenticationPrincipal UserPrincipal principal,
                                                                         @PathVariable Long projectId) {
        return ResponseEntity.ok(applicationService.getApplicants(principal.getId(), principal.getRole(), projectId));
    }

    @PostMapping("/projects/{projectId}/select/{freelancerId}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> selectFreelancer(@AuthenticationPrincipal UserPrincipal principal,
                                                                  @PathVariable Long projectId,
                                                                  @PathVariable Long freelancerId) {
        return ResponseEntity.ok(ResponseUtil.message(
                applicationService.selectFreelancer(principal.getId(), projectId, freelancerId)));
    }

    @GetMapping("/applications/my")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<List<ApplicationDTO.Response>> getMyApplications(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(applicationService.getMyApplications(principal.getId()));
    }
}
