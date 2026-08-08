package com.hireflow.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.MilestoneChangeRequestDTO;
import com.hireflow.service.MilestoneChangeRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class MilestoneChangeRequestController {

    @Autowired
    private MilestoneChangeRequestService changeRequestService;

    @PostMapping("/projects/{projectId}/milestone-change-requests")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<MilestoneChangeRequestDTO.Response> proposeCreate(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId,
            @Valid @RequestBody MilestoneChangeRequestDTO.ProposeRequest dto) {
        return ResponseEntity.ok(changeRequestService.proposeCreate(principal.getId(), projectId, dto));
    }

    @PostMapping("/milestones/{milestoneId}/change-requests")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<MilestoneChangeRequestDTO.Response> proposeEdit(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long milestoneId,
            @Valid @RequestBody MilestoneChangeRequestDTO.ProposeRequest dto) {
        return ResponseEntity.ok(changeRequestService.proposeEdit(principal.getId(), milestoneId, dto));
    }

    @GetMapping("/projects/{projectId}/milestone-change-requests")
    public ResponseEntity<List<MilestoneChangeRequestDTO.Response>> getForProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId) {
        return ResponseEntity.ok(changeRequestService.getForProject(principal.getId(), projectId));
    }

    @PostMapping("/milestone-change-requests/{id}/accept")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<MilestoneChangeRequestDTO.Response> accept(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(changeRequestService.accept(principal.getId(), id));
    }

    @PostMapping("/milestone-change-requests/{id}/reject")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<MilestoneChangeRequestDTO.Response> reject(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
            @RequestBody MilestoneChangeRequestDTO.RespondRequest dto) {
        return ResponseEntity.ok(changeRequestService.reject(principal.getId(), id, dto));
    }

    @DeleteMapping("/milestone-change-requests/{id}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> cancel(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(changeRequestService.cancel(principal.getId(), id)));
    }
}
