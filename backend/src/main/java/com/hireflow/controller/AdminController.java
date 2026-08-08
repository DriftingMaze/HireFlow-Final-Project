package com.hireflow.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.AdminDTO;
import com.hireflow.dto.ProjectDTO;
import com.hireflow.dto.UserDTO;
import com.hireflow.service.AdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('Admin')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO.Response>> getUsers() {
        return ResponseEntity.ok(adminService.getUsers());
    }

    @PatchMapping("/users/{id}/block")
    public ResponseEntity<Map<String, String>> blockUser(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(adminService.blockUser(id)));
    }

    @PatchMapping("/users/{id}/unblock")
    public ResponseEntity<Map<String, String>> unblockUser(@PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(adminService.unblockUser(id)));
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectDTO.Response>> getAllProjects() {
        return ResponseEntity.ok(adminService.getAllProjects());
    }

    @GetMapping("/disputes")
    public ResponseEntity<List<AdminDTO.DisputeSummary>> getOpenDisputes() {
        return ResponseEntity.ok(adminService.getOpenDisputes());
    }

    @GetMapping("/disputes/{milestoneId}/evidence")
    public ResponseEntity<AdminDTO.DisputeEvidence> getDisputeEvidence(@PathVariable Long milestoneId) {
        return ResponseEntity.ok(adminService.getDisputeEvidence(milestoneId));
    }

    @PostMapping("/disputes/{milestoneId}/resolve")
    public ResponseEntity<Map<String, String>> resolveDispute(@AuthenticationPrincipal UserPrincipal principal,
                                                                @PathVariable Long milestoneId,
                                                                @Valid @RequestBody AdminDTO.ResolveDisputeRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(adminService.resolveDispute(principal.getId(), milestoneId, dto)));
    }
}
