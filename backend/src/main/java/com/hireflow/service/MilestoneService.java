package com.hireflow.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hireflow.dto.MilestoneDTO;
import com.hireflow.entities.Deliverable;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.DeliverableRepository;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;

@Service
@Transactional(readOnly = true)
public class MilestoneService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf", "application/zip", "application/x-zip-compressed",
            "image/jpeg", "image/png", "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DeliverableRepository deliverableRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private EventPublisher eventPublisher;

    @Autowired
    private FileStorageService fileStorageService;

    @Transactional
    public MilestoneDTO.Response create(Long currentUserId, Long projectId, MilestoneDTO.CreateRequest dto) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> p.getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Open".equals(project.getStatus())) {
            throw new ApiException("A freelancer is already assigned to this project. "
                    + "Propose a new milestone instead so they can accept it.");
        }

        if (dto.getDueDate() != null && dto.getDueDate().isBefore(LocalDate.now())) {
            throw new ApiException("Due date must be in the future.");
        }

        Milestone milestone = new Milestone();
        milestone.setTitle(dto.getTitle().trim());
        milestone.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        milestone.setAmount(dto.getAmount());
        milestone.setDueDate(dto.getDueDate());
        milestone.setProject(project);
        milestone.setStatus("Created");

        milestoneRepository.save(milestone);
        projectService.recalculateBudget(projectId);

        eventPublisher.publish(new HireFlowEvent("milestone.created", currentUserId,
                projectId, milestone.getId())
                .put("title", milestone.getTitle())
                .put("amount", milestone.getAmount()));

        return mapToDto(milestone);
    }

    @Transactional
    public MilestoneDTO.Response update(Long currentUserId, Long id, MilestoneDTO.UpdateRequest dto) {
        Milestone milestone = milestoneRepository.findById(id)
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Open".equals(milestone.getProject().getStatus())) {
            throw new ApiException("A freelancer is already assigned to this project. "
                    + "Propose a change to this milestone instead so they can accept it.");
        }
        if (!"Created".equals(milestone.getStatus())) {
            throw new ApiException("Cannot edit a funded milestone.");
        }
        if (dto.getDueDate() != null && dto.getDueDate().isBefore(LocalDate.now())) {
            throw new ApiException("Due date must be in the future.");
        }

        String originalTitle = milestone.getTitle();
        java.math.BigDecimal originalAmount = milestone.getAmount();
        LocalDate originalDueDate = milestone.getDueDate();

        if (dto.getTitle() != null) milestone.setTitle(dto.getTitle().trim());
        if (dto.getDescription() != null) milestone.setDescription(dto.getDescription().trim());
        if (dto.getAmount() != null) milestone.setAmount(dto.getAmount());
        if (dto.getDueDate() != null) milestone.setDueDate(dto.getDueDate());

        milestoneRepository.save(milestone);
        projectService.recalculateBudget(milestone.getProject().getId());

        eventPublisher.publish(new HireFlowEvent("milestone.updated", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("originalTitle", originalTitle)
                .put("newTitle", milestone.getTitle())
                .put("originalAmount", originalAmount)
                .put("newAmount", milestone.getAmount())
                .put("originalDueDate", originalDueDate)
                .put("newDueDate", milestone.getDueDate()));

        return mapToDto(milestone);
    }

    @Transactional
    public String delete(Long currentUserId, Long id) {
        Milestone milestone = milestoneRepository.findById(id)
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Open".equals(milestone.getProject().getStatus())) {
            throw new ApiException("A freelancer is already assigned to this project. "
                    + "Milestones can no longer be deleted directly.");
        }
        if (!"Created".equals(milestone.getStatus())) {
            throw new ApiException("Cannot delete a funded milestone.");
        }

        Long projectId = milestone.getProject().getId();
        milestoneRepository.delete(milestone);
        projectService.recalculateBudget(projectId);

        return "Milestone deleted.";
    }

    @Transactional
    public String approve(Long currentUserId, Long id) {
        Milestone milestone = milestoneRepository.findById(id)
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Delivered".equals(milestone.getStatus())) {
            throw new ApiException("Milestone must be in Delivered state.");
        }

        milestone.setStatus("Released");
        milestoneRepository.save(milestone);
        projectService.checkAndCompleteProject(milestone.getProject().getId());

        eventPublisher.publish(new HireFlowEvent("milestone.approved", currentUserId,
                milestone.getProject().getId(), milestone.getId()));

        return "Milestone approved and payment released.";
    }

    @Transactional
    public String dispute(Long currentUserId, Long id, MilestoneDTO.DisputeRequest dto) {
        Milestone milestone = milestoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        Project project = milestone.getProject();
        boolean isClient = project.getClient() != null && project.getClient().getId().equals(currentUserId);
        boolean isFreelancer = project.getFreelancer() != null && project.getFreelancer().getId().equals(currentUserId);

        if (!isClient && !isFreelancer) {
            throw new ApiException("Only the client or assigned freelancer on this project can raise a dispute.");
        }

        List<String> allowedStatuses = List.of("Funded", "Delivered");
        if (!allowedStatuses.contains(milestone.getStatus())) {
            throw new ApiException("This milestone can't be disputed in its current state (" + milestone.getStatus() + ").");
        }

        milestone.setStatus("Disputed");
        milestone.setDisputeReason(dto.getReason() != null ? dto.getReason().trim() : null);
        milestone.setDisputeRaisedByRole(isClient ? "Client" : "Freelancer");
        milestoneRepository.save(milestone);

        eventPublisher.publish(new HireFlowEvent("milestone.disputed", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("raisedByRole", milestone.getDisputeRaisedByRole())
                .put("reason", milestone.getDisputeReason()));

        return "Dispute raised. Admin will review.";
    }

    @Transactional
    public String requestRevision(Long currentUserId, Long id, MilestoneDTO.RevisionRequest dto) {
        Milestone milestone = milestoneRepository.findById(id)
                .filter(m -> m.getProject().getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Delivered".equals(milestone.getStatus())) {
            throw new ApiException("Milestone must be in Delivered state.");
        }

        milestone.setStatus("Funded");
        milestone.setRevisionNote(dto.getNote() != null ? dto.getNote().trim() : null);
        milestoneRepository.save(milestone);

        eventPublisher.publish(new HireFlowEvent("milestone.revision_requested", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("note", milestone.getRevisionNote()));

        return "Revision requested. The freelancer has been asked to resubmit.";
    }

    @Transactional
    public MilestoneDTO.DeliverableResponse uploadDeliverable(Long currentUserId, Long id, MultipartFile file) {
        Milestone milestone = milestoneRepository.findById(id)
                .filter(m -> m.getProject().getFreelancer() != null
                        && m.getProject().getFreelancer().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found."));

        if (!"Funded".equals(milestone.getStatus())) {
            throw new ApiException("Milestone must be Funded to submit deliverables.");
        }

        if (file == null || file.isEmpty()) {
            throw new ApiException("No file uploaded.");
        }

        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new ApiException("Invalid file type. Allowed: PDF, ZIP, Images, Word.");
        }

        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        String objectKey = "deliverables/del_" + id + "_" + UUID.randomUUID().toString().replace("-", "") + ext;

        fileStorageService.upload(objectKey, file);

        User uploadedBy = userRepository.getReferenceById(currentUserId);

        Deliverable deliverable = new Deliverable();
        deliverable.setFileName(originalFilename);
        deliverable.setFileUrl(objectKey);
        deliverable.setFileSize(file.getSize());
        deliverable.setMilestone(milestone);
        deliverable.setUploadedBy(uploadedBy);

        deliverableRepository.save(deliverable);

        milestone.setStatus("Delivered");
        milestoneRepository.save(milestone);

        eventPublisher.publish(new HireFlowEvent("milestone.delivered", currentUserId,
                milestone.getProject().getId(), milestone.getId())
                .put("fileName", originalFilename));

        return mapDeliverableToDto(deliverable);
    }

    public List<MilestoneDTO.DeliverableResponse> getDeliverables(Long id) {
        return deliverableRepository.findByMilestoneIdOrderByUploadedAtDesc(id)
                .stream().map(this::mapDeliverableToDto).collect(Collectors.toList());
    }

    private MilestoneDTO.Response mapToDto(Milestone m) {
        MilestoneDTO.Response dto = new MilestoneDTO.Response();
        dto.setId(m.getId());
        dto.setTitle(m.getTitle());
        dto.setDescription(m.getDescription());
        dto.setAmount(m.getAmount());
        dto.setDueDate(m.getDueDate());
        dto.setStatus(m.getStatus());
        dto.setDisputeNote(m.getDisputeNote());
        dto.setDisputeReason(m.getDisputeReason());
        dto.setDisputeRaisedByRole(m.getDisputeRaisedByRole());
        dto.setRevisionNote(m.getRevisionNote());
        dto.setProjectId(m.getProject().getId());
        dto.setCreatedAt(m.getCreatedAt());
        return dto;
    }

    private MilestoneDTO.DeliverableResponse mapDeliverableToDto(Deliverable d) {
        MilestoneDTO.DeliverableResponse dto = new MilestoneDTO.DeliverableResponse();
        dto.setId(d.getId());
        dto.setFileName(d.getFileName());
        dto.setFileUrl(fileStorageService.getPresignedUrl(d.getFileUrl()));
        dto.setFileSize(d.getFileSize());
        dto.setUploadedAt(d.getUploadedAt());
        dto.setMilestoneId(d.getMilestone().getId());
        return dto;
    }
}
