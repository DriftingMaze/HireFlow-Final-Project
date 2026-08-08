package com.hireflow.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.MilestoneChangeRequestDTO;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.MilestoneChangeRequest;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;
import com.hireflow.repository.MilestoneChangeRequestRepository;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class MilestoneChangeRequestService {

    private static final Set<String> EDITABLE_STATUSES = Set.of("Created", "Funded", "Delivered", "Disputed");

    @Autowired
    private MilestoneChangeRequestRepository changeRequestRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private EventPublisher eventPublisher;

    @Transactional
    public MilestoneChangeRequestDTO.Response proposeCreate(Long clientId, Long projectId,
                                                              MilestoneChangeRequestDTO.ProposeRequest dto) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> p.getClient().getId().equals(clientId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Assigned".equals(project.getStatus())) {
            throw new ApiException("This project doesn't have an assigned freelancer yet - "
                    + "just add the milestone directly.");
        }
        validateProposal(dto);

        MilestoneChangeRequest request = buildRequest(project, null, "CREATE", dto, clientId);
        changeRequestRepository.save(request);

        eventPublisher.publish(new HireFlowEvent("milestone.change_requested", clientId, projectId, null)
                .put("type", "CREATE").put("title", request.getProposedTitle()));

        return mapToDto(request);
    }

    @Transactional
    public MilestoneChangeRequestDTO.Response proposeEdit(Long clientId, Long milestoneId,
                                                            MilestoneChangeRequestDTO.ProposeRequest dto) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .filter(m -> m.getProject().getClient().getId().equals(clientId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        Project project = milestone.getProject();
        if (!"Assigned".equals(project.getStatus())) {
            throw new ApiException("This project doesn't have an assigned freelancer yet - edit the milestone directly.");
        }
        if (!EDITABLE_STATUSES.contains(milestone.getStatus())) {
            throw new ApiException("This milestone has already been completed and paid out - it can no longer be changed.");
        }
        if (changeRequestRepository.existsByTargetMilestoneIdAndStatus(milestoneId, "Pending")) {
            throw new ApiException("There's already a pending change request for this milestone.");
        }
        validateProposal(dto);

        MilestoneChangeRequest request = buildRequest(project, milestone, "EDIT", dto, clientId);
        changeRequestRepository.save(request);

        eventPublisher.publish(new HireFlowEvent("milestone.change_requested", clientId, project.getId(), milestoneId)
                .put("type", "EDIT").put("title", request.getProposedTitle()));

        return mapToDto(request);
    }

    @Transactional
    public MilestoneChangeRequestDTO.Response accept(Long freelancerId, Long requestId) {
        MilestoneChangeRequest request = changeRequestRepository.findById(requestId)
                .filter(r -> r.getProject().getFreelancer() != null
                        && r.getProject().getFreelancer().getId().equals(freelancerId))
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));

        if (!"Pending".equals(request.getStatus())) {
            throw new ApiException("This request has already been responded to.");
        }

        if ("CREATE".equals(request.getType())) {
            Milestone milestone = new Milestone();
            milestone.setTitle(request.getProposedTitle());
            milestone.setDescription(request.getProposedDescription());
            milestone.setAmount(request.getProposedAmount());
            milestone.setDueDate(request.getProposedDueDate());
            milestone.setStatus("Created");
            milestone.setProject(request.getProject());
            milestoneRepository.save(milestone);
        } else {
            Milestone milestone = request.getTargetMilestone();
            boolean wasFunded = Set.of("Funded", "Delivered", "Disputed").contains(milestone.getStatus());

            if (wasFunded) {
                paymentService.refundForMilestone(milestone);
            }

            milestone.setTitle(request.getProposedTitle());
            milestone.setDescription(request.getProposedDescription());
            milestone.setAmount(request.getProposedAmount());
            milestone.setDueDate(request.getProposedDueDate());
            milestone.setStatus("Created");
            milestone.setDisputeNote(null);
            milestone.setDisputeReason(null);
            milestone.setDisputeRaisedByRole(null);
            milestone.setRevisionNote(null);
            milestoneRepository.save(milestone);
        }

        request.setStatus("Accepted");
        request.setRespondedAt(LocalDateTime.now());
        changeRequestRepository.save(request);

        projectService.recalculateBudget(request.getProject().getId());

        eventPublisher.publish(new HireFlowEvent("milestone.change_accepted", freelancerId,
                request.getProject().getId(),
                request.getTargetMilestone() != null ? request.getTargetMilestone().getId() : null)
                .put("type", request.getType()).put("title", request.getProposedTitle()));

        return mapToDto(request);
    }

    @Transactional
    public MilestoneChangeRequestDTO.Response reject(Long freelancerId, Long requestId,
                                                       MilestoneChangeRequestDTO.RespondRequest dto) {
        MilestoneChangeRequest request = changeRequestRepository.findById(requestId)
                .filter(r -> r.getProject().getFreelancer() != null
                        && r.getProject().getFreelancer().getId().equals(freelancerId))
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));

        if (!"Pending".equals(request.getStatus())) {
            throw new ApiException("This request has already been responded to.");
        }

        request.setStatus("Rejected");
        request.setResponseNote(dto.getNote() != null ? dto.getNote().trim() : null);
        request.setRespondedAt(LocalDateTime.now());
        changeRequestRepository.save(request);

        eventPublisher.publish(new HireFlowEvent("milestone.change_rejected", freelancerId,
                request.getProject().getId(),
                request.getTargetMilestone() != null ? request.getTargetMilestone().getId() : null)
                .put("type", request.getType()));

        return mapToDto(request);
    }

    @Transactional
    public String cancel(Long clientId, Long requestId) {
        MilestoneChangeRequest request = changeRequestRepository.findById(requestId)
                .filter(r -> r.getRequestedBy().getId().equals(clientId))
                .orElseThrow(() -> new ResourceNotFoundException("Change request not found."));

        if (!"Pending".equals(request.getStatus())) {
            throw new ApiException("This request has already been responded to.");
        }

        request.setStatus("Cancelled");
        request.setRespondedAt(LocalDateTime.now());
        changeRequestRepository.save(request);

        return "Change request cancelled.";
    }

    public List<MilestoneChangeRequestDTO.Response> getForProject(Long userId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        boolean isParty = (project.getClient() != null && project.getClient().getId().equals(userId))
                || (project.getFreelancer() != null && project.getFreelancer().getId().equals(userId));
        if (!isParty) {
            throw new ApiException("Only the client or assigned freelancer can view this.", HttpStatus.FORBIDDEN);
        }

        return changeRequestRepository.findByProjectIdOrderByCreatedAtDesc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private void validateProposal(MilestoneChangeRequestDTO.ProposeRequest dto) {
        if (dto.getDueDate() != null && dto.getDueDate().isBefore(LocalDate.now())) {
            throw new ApiException("Due date must be in the future.");
        }
    }

    private MilestoneChangeRequest buildRequest(Project project, Milestone targetMilestone, String type,
                                                  MilestoneChangeRequestDTO.ProposeRequest dto, Long clientId) {
        User client = userRepository.getReferenceById(clientId);

        MilestoneChangeRequest request = new MilestoneChangeRequest();
        request.setProject(project);
        request.setTargetMilestone(targetMilestone);
        request.setType(type);
        request.setStatus("Pending");
        request.setProposedTitle(dto.getTitle().trim());
        request.setProposedDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        request.setProposedAmount(dto.getAmount());
        request.setProposedDueDate(dto.getDueDate());
        request.setRequestedBy(client);
        return request;
    }

    private MilestoneChangeRequestDTO.Response mapToDto(MilestoneChangeRequest r) {
        MilestoneChangeRequestDTO.Response dto = new MilestoneChangeRequestDTO.Response();
        dto.setId(r.getId());
        dto.setType(r.getType());
        dto.setStatus(r.getStatus());
        dto.setProposedTitle(r.getProposedTitle());
        dto.setProposedDescription(r.getProposedDescription());
        dto.setProposedAmount(r.getProposedAmount());
        dto.setProposedDueDate(r.getProposedDueDate());
        dto.setProjectId(r.getProject().getId());
        dto.setProjectTitle(r.getProject().getTitle());
        if (r.getTargetMilestone() != null) {
            dto.setTargetMilestoneId(r.getTargetMilestone().getId());
            dto.setTargetMilestoneTitle(r.getTargetMilestone().getTitle());
            dto.setTargetMilestoneStatus(r.getTargetMilestone().getStatus());
            dto.setRefundRequired(Set.of("Funded", "Delivered", "Disputed").contains(r.getTargetMilestone().getStatus()));
        }
        dto.setRequestedById(r.getRequestedBy().getId());
        dto.setRequestedByName(r.getRequestedBy().getFullName());
        dto.setResponseNote(r.getResponseNote());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setRespondedAt(r.getRespondedAt());
        return dto;
    }
}
