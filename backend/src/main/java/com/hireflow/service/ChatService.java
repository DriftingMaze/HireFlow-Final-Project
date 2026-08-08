package com.hireflow.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.ChatDTO;
import com.hireflow.entities.ChatMessage;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;
import com.hireflow.repository.ChatMessageRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventPublisher eventPublisher;

    public List<ChatDTO.Response> getHistory(Long currentUserId, Long projectId) {
        assertParty(currentUserId, projectId);
        return chatMessageRepository.findByProjectIdOrderBySentAtAsc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public ChatDTO.Response send(Long currentUserId, Long projectId, ChatDTO.SendRequest dto) {
        Project project = assertParty(currentUserId, projectId);

        User sender = userRepository.getReferenceById(currentUserId);

        ChatMessage message = new ChatMessage();
        message.setContent(dto.getContent().trim());
        message.setProject(project);
        message.setSender(sender);

        chatMessageRepository.save(message);

        boolean senderIsClient = project.getClient() != null && project.getClient().getId().equals(currentUserId);
        eventPublisher.publish(new HireFlowEvent("chat.message.sent", currentUserId, projectId, null)
                .put("chatMessageId", message.getId())
                .put("content", message.getContent())
                .put("senderName", sender.getFullName())
                .put("senderRole", senderIsClient ? "Client" : "Freelancer"));

        return mapToDto(message);
    }

    private Project assertParty(Long currentUserId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        Long clientId = project.getClient() != null ? project.getClient().getId() : null;
        Long freelancerId = project.getFreelancer() != null ? project.getFreelancer().getId() : null;

        if (!currentUserId.equals(clientId) && !currentUserId.equals(freelancerId)) {
            throw new ApiException("Only the client or assigned freelancer can access this chat.", HttpStatus.FORBIDDEN);
        }
        return project;
    }

    private ChatDTO.Response mapToDto(ChatMessage m) {
        ChatDTO.Response dto = new ChatDTO.Response();
        dto.setId(m.getId());
        dto.setContent(m.getContent());
        dto.setSentAt(m.getSentAt());
        dto.setProjectId(m.getProject().getId());
        dto.setSenderId(m.getSender().getId());
        dto.setSenderName(m.getSender().getFullName());
        return dto;
    }
}
