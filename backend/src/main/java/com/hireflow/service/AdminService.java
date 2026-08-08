package com.hireflow.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.AdminDTO;
import com.hireflow.dto.ChatDTO;
import com.hireflow.dto.MilestoneDTO;
import com.hireflow.dto.ProjectDTO;
import com.hireflow.dto.ScopeChangeDTO;
import com.hireflow.dto.UserDTO;
import com.hireflow.entities.ChatMessage;
import com.hireflow.entities.Deliverable;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.entities.ScopeChangeAlert;
import com.hireflow.entities.User;
import com.hireflow.enums.UserRole;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.ChatMessageRepository;
import com.hireflow.repository.DeliverableRepository;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.ScopeChangeAlertRepository;
import com.hireflow.repository.UserRepository;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;

import java.util.HashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private ScopeChangeAlertRepository scopeChangeAlertRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private EventPublisher eventPublisher;

    @Autowired
    private com.hireflow.client.AuditClient auditClient;

    @Autowired
    private DeliverableRepository deliverableRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public List<UserDTO.Response> getUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(userService::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public String blockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (user.getRole() == UserRole.Admin) {
            throw new ApiException("Cannot block admin.");
        }

        user.setBlocked(true);
        userRepository.save(user);
        return "User blocked.";
    }

    @Transactional
    public String unblockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        user.setBlocked(false);
        userRepository.save(user);
        return "User unblocked.";
    }

    public List<ProjectDTO.Response> getAllProjects() {
        return projectRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(projectService::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public String resolveDispute(Long currentUserId, Long milestoneId, AdminDTO.ResolveDisputeRequest dto) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Disputed".equals(milestone.getStatus())) {
            throw new ApiException("Milestone is not in disputed state.");
        }

        boolean clientWins = "reject".equals(dto.getResolution());

        if (clientWins) {
            paymentService.refundForMilestone(milestone);
        }

        milestone.setStatus("approve".equals(dto.getResolution()) ? "Released" : "Created");
        milestone.setDisputeNote(dto.getNote().trim());
        milestoneRepository.save(milestone);

        if ("Released".equals(milestone.getStatus())) {
            projectService.checkAndCompleteProject(milestone.getProject().getId());
        }

        eventPublisher.publish(new HireFlowEvent("dispute.resolved", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("resolution", dto.getResolution())
                .put("note", dto.getNote()));

        return "Dispute resolved: " + dto.getResolution() + ".";
    }

    public AdminDTO.DisputeEvidence getDisputeEvidence(Long milestoneId) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        Project project = milestone.getProject();
        User client = project.getClient();
        User freelancer = project.getFreelancer();

        AdminDTO.DisputeEvidence evidence = new AdminDTO.DisputeEvidence();
        evidence.setMilestone(projectService.mapToDto(project)
                .getMilestones().stream()
                .filter(m -> m.getId().equals(milestoneId)).findFirst().orElse(null));

        evidence.setProjectId(project.getId());
        evidence.setProjectTitle(project.getTitle());
        evidence.setProjectDescription(project.getDescription());
        evidence.setClientId(client != null ? client.getId() : null);
        evidence.setClientName(client != null ? client.getFullName() : null);
        evidence.setFreelancerId(freelancer != null ? freelancer.getId() : null);
        evidence.setFreelancerName(freelancer != null ? freelancer.getFullName() : null);
        evidence.setDisputeReason(milestone.getDisputeReason());
        evidence.setDisputeRaisedByRole(milestone.getDisputeRaisedByRole());

        evidence.setDeliverables(deliverableRepository.findByMilestoneIdOrderByUploadedAtDesc(milestoneId)
                .stream().map(this::mapDeliverableForAdmin).collect(Collectors.toList()));

        evidence.setChatMessages(chatMessageRepository.findByProjectIdOrderBySentAtAsc(project.getId())
                .stream().map(this::mapChatForAdmin).collect(Collectors.toList()));

        evidence.setScopeAlerts(scopeChangeAlertRepository.findByProjectIdOrderByCreatedAtDesc(project.getId())
                .stream().map(this::mapScopeAlertForAdmin).collect(Collectors.toList()));

        List<AdminDTO.AuditEventDTO> timeline = auditClient.getMilestoneTimeline(milestoneId);
        Map<Long, String> nameCache = new HashMap<>();
        for (AdminDTO.AuditEventDTO event : timeline) {
            if (event.getActorUserId() == null) continue;
            String name = nameCache.computeIfAbsent(event.getActorUserId(), uid ->
                    userRepository.findById(uid).map(User::getFullName).orElse("User #" + uid));
            event.setActorName(name);
        }
        evidence.setTimeline(timeline);

        return evidence;
    }

    private MilestoneDTO.DeliverableResponse mapDeliverableForAdmin(Deliverable d) {
        MilestoneDTO.DeliverableResponse dto = new MilestoneDTO.DeliverableResponse();
        dto.setId(d.getId());
        dto.setFileName(d.getFileName());
        dto.setFileUrl(fileStorageService.getPresignedUrl(d.getFileUrl()));
        dto.setFileSize(d.getFileSize());
        dto.setUploadedAt(d.getUploadedAt());
        dto.setMilestoneId(d.getMilestone().getId());
        return dto;
    }

    private ChatDTO.Response mapChatForAdmin(ChatMessage m) {
        ChatDTO.Response dto = new ChatDTO.Response();
        dto.setId(m.getId());
        dto.setContent(m.getContent());
        dto.setSentAt(m.getSentAt());
        dto.setProjectId(m.getProject().getId());
        dto.setSenderId(m.getSender().getId());
        dto.setSenderName(m.getSender().getFullName());
        return dto;
    }

    private ScopeChangeDTO.Response mapScopeAlertForAdmin(ScopeChangeAlert a) {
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

    public List<AdminDTO.DisputeSummary> getOpenDisputes() {
        return milestoneRepository.findByStatusOrderByCreatedAtDesc("Disputed").stream()
                .map(m -> {
                    Project project = m.getProject();
                    User client = project.getClient();
                    User freelancer = project.getFreelancer();

                    AdminDTO.DisputeSummary summary = new AdminDTO.DisputeSummary();
                    summary.setMilestoneId(m.getId());
                    summary.setMilestoneTitle(m.getTitle());
                    summary.setProjectId(project.getId());
                    summary.setProjectTitle(project.getTitle());
                    summary.setAmount(m.getAmount());
                    summary.setClientId(client != null ? client.getId() : null);
                    summary.setClientName(client != null ? client.getFullName() : null);
                    summary.setFreelancerId(freelancer != null ? freelancer.getId() : null);
                    summary.setFreelancerName(freelancer != null ? freelancer.getFullName() : null);
                    summary.setDisputeReason(m.getDisputeReason());
                    summary.setDisputeRaisedByRole(m.getDisputeRaisedByRole());
                    return summary;
                }).collect(Collectors.toList());
    }
}
