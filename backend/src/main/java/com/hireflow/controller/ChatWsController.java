package com.hireflow.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.ChatDTO;
import com.hireflow.service.ChatService;

@Controller
public class ChatWsController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/projects/{projectId}/send")
    public void send(@DestinationVariable Long projectId, ChatDTO.SendRequest payload, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        ChatDTO.Response saved = chatService.send(principal.getId(), projectId, payload);
        messagingTemplate.convertAndSend("/topic/projects/" + projectId, saved);
    }
}
