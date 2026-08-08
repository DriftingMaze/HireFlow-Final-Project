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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.MilestoneDTO;
import com.hireflow.service.MilestoneService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class MilestonesController {

    @Autowired
    private MilestoneService milestoneService;

    @PostMapping("/projects/{projectId}/milestones")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<MilestoneDTO.Response> create(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable Long projectId,
                                                          @Valid @RequestBody MilestoneDTO.CreateRequest dto) {
        return ResponseEntity.ok(milestoneService.create(principal.getId(), projectId, dto));
    }

    @PutMapping("/milestones/{id}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<MilestoneDTO.Response> update(@AuthenticationPrincipal UserPrincipal principal,
                                                          @PathVariable Long id,
                                                          @Valid @RequestBody MilestoneDTO.UpdateRequest dto) {
        return ResponseEntity.ok(milestoneService.update(principal.getId(), id, dto));
    }

    @DeleteMapping("/milestones/{id}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> delete(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(milestoneService.delete(principal.getId(), id)));
    }

    @PostMapping("/milestones/{id}/approve")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> approve(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(milestoneService.approve(principal.getId(), id)));
    }

    @PostMapping("/milestones/{id}/dispute")
    @PreAuthorize("hasAnyRole('Client','Freelancer')")
    public ResponseEntity<Map<String, String>> dispute(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable Long id,
                                                         @Valid @RequestBody MilestoneDTO.DisputeRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(milestoneService.dispute(principal.getId(), id, dto)));
    }

    @PostMapping("/milestones/{id}/request-revision")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> requestRevision(@AuthenticationPrincipal UserPrincipal principal,
                                                                 @PathVariable Long id,
                                                                 @Valid @RequestBody MilestoneDTO.RevisionRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(milestoneService.requestRevision(principal.getId(), id, dto)));
    }

    @PostMapping("/milestones/{id}/deliverables")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<MilestoneDTO.DeliverableResponse> uploadDeliverable(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(milestoneService.uploadDeliverable(principal.getId(), id, file));
    }

    @GetMapping("/milestones/{id}/deliverables")
    public ResponseEntity<List<MilestoneDTO.DeliverableResponse>> getDeliverables(@PathVariable Long id) {
        return ResponseEntity.ok(milestoneService.getDeliverables(id));
    }
}
