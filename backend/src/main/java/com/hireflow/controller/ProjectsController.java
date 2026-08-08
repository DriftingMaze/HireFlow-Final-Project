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

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.ProjectDTO;
import com.hireflow.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects")
public class ProjectsController {

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public ResponseEntity<List<ProjectDTO.Response>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(projectService.getAll(status, limit));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<List<ProjectDTO.Response>> getMy(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(projectService.getMy(principal.getId()));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('Freelancer')")
    public ResponseEntity<List<ProjectDTO.Response>> getAssigned(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(projectService.getAssigned(principal.getId()));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectDTO.Response>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) java.math.BigDecimal minBudget,
            @RequestParam(required = false) java.math.BigDecimal maxBudget,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "100") int limit) {
        return ResponseEntity.ok(projectService.search(keyword, skill, minBudget, maxBudget, status, limit));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<ProjectDTO.Response> create(@AuthenticationPrincipal UserPrincipal principal,
                                                        @Valid @RequestBody ProjectDTO.CreateRequest dto) {
        return ResponseEntity.ok(projectService.create(principal.getId(), dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> update(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable Long id,
                                                        @Valid @RequestBody ProjectDTO.UpdateRequest dto) {
        return ResponseEntity.ok(ResponseUtil.message(projectService.update(principal.getId(), id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Client')")
    public ResponseEntity<Map<String, String>> delete(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable Long id) {
        return ResponseEntity.ok(ResponseUtil.message(projectService.delete(principal.getId(), id)));
    }
}
