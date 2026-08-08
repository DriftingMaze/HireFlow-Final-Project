package com.hireflow.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.ChatDTO;
import com.hireflow.service.ChatService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects/{projectId}/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping
    public ResponseEntity<List<ChatDTO.Response>> getHistory(@AuthenticationPrincipal UserPrincipal principal,
                                                               @PathVariable Long projectId) {
        return ResponseEntity.ok(chatService.getHistory(principal.getId(), projectId));
    }

    @PostMapping
    public ResponseEntity<ChatDTO.Response> send(@AuthenticationPrincipal UserPrincipal principal,
                                                   @PathVariable Long projectId,
                                                   @Valid @RequestBody ChatDTO.SendRequest dto) {
        return ResponseEntity.ok(chatService.send(principal.getId(), projectId, dto));
    }
}
