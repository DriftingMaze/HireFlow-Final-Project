package com.hireflow.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.dto.ScopeChangeDTO;
import com.hireflow.entities.ScopeChangeAlert;
import com.hireflow.exceptions.ApiException;
import com.hireflow.repository.ScopeChangeAlertRepository;

@RestController
@RequestMapping("/api")
public class ScopeChangeController {

    @Autowired
    private ScopeChangeAlertRepository scopeChangeAlertRepository;

    @GetMapping("/projects/{projectId}/scope-alerts")
    public ResponseEntity<List<ScopeChangeDTO.Response>> getForProject(@PathVariable Long projectId) {
        List<ScopeChangeDTO.Response> alerts = scopeChangeAlertRepository
                .findByProjectIdAndDismissedFalseOrderByCreatedAtDesc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
        return ResponseEntity.ok(alerts);
    }

    @PreAuthorize("hasRole('Admin')")
    @GetMapping("/admin/projects/{projectId}/scope-alerts")
    public ResponseEntity<List<ScopeChangeDTO.Response>> getAllForProjectAsAdmin(@PathVariable Long projectId) {
        List<ScopeChangeDTO.Response> alerts = scopeChangeAlertRepository
                .findByProjectIdOrderByCreatedAtDesc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
        return ResponseEntity.ok(alerts);
    }

    @DeleteMapping("/scope-alerts/{alertId}")
    public ResponseEntity<Map<String, String>> dismiss(@PathVariable Long alertId) {
        ScopeChangeAlert alert = scopeChangeAlertRepository.findById(alertId)
                .orElseThrow(() -> new ApiException("Scope change alert not found.", HttpStatus.NOT_FOUND));
        alert.setDismissed(true);
        scopeChangeAlertRepository.save(alert);
        return ResponseEntity.ok(Map.of("message", "Alert dismissed."));
    }

    private ScopeChangeDTO.Response mapToDto(ScopeChangeAlert a) {
        ScopeChangeDTO.Response dto = new ScopeChangeDTO.Response();
        dto.setId(a.getId());
        dto.setProjectId(a.getProjectId());
        dto.setChatMessageId(a.getChatMessageId());
        dto.setMessageSnippet(a.getMessageSnippet());
        dto.setSenderId(a.getSenderId());
        dto.setSenderName(a.getSenderName());
        dto.setTier(a.getTier());
        dto.setReason(a.getReason());
        dto.setClassifiedBy(a.getClassifiedBy());
        dto.setDismissed(a.isDismissed());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }
}
