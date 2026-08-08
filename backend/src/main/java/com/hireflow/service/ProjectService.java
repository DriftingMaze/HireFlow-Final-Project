package com.hireflow.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.MilestoneDTO;
import com.hireflow.dto.ProjectDTO;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventPublisher eventPublisher;

    public List<ProjectDTO.Response> getAll(String status, int limit) {
        List<Project> projects = (status != null && !status.isEmpty())
                ? projectRepository.findByStatusOrderByCreatedAtDesc(status)
                : projectRepository.findAllByOrderByCreatedAtDesc();

        return projects.stream()
                .limit(limit)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ProjectDTO.Response> search(String keyword, String skill, BigDecimal minBudget,
                                             BigDecimal maxBudget, String status, int limit) {
        var spec = com.hireflow.specification.ProjectSpecifications
                .filter(keyword, skill, minBudget, maxBudget, status, null);

        return projectRepository.findAll(spec,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))
                .stream()
                .limit(limit)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<ProjectDTO.Response> getMy(Long currentUserId) {
        return projectRepository.findByClientIdOrderByCreatedAtDesc(currentUserId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<ProjectDTO.Response> getAssigned(Long currentUserId) {
        return projectRepository.findByFreelancerIdOrderByCreatedAtDesc(currentUserId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public ProjectDTO.Response getById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));
        return mapToDto(project);
    }

    @Transactional
    public ProjectDTO.Response create(Long currentUserId, ProjectDTO.CreateRequest dto) {

        if (dto.getMilestones() == null || dto.getMilestones().isEmpty()) {
            throw new ApiException("At least one milestone is required.");
        }

        LocalDate today = LocalDate.now();
        boolean hasPastDueDate = dto.getMilestones().stream()
                .anyMatch(m -> m.getDueDate() != null && m.getDueDate().isBefore(today));
        if (hasPastDueDate) {
            throw new ApiException("Milestone due dates must be in the future.");
        }

        BigDecimal calculatedBudget = dto.getMilestones().stream()
                .map(MilestoneDTO.CreateRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        User client = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Project project = new Project();
        project.setTitle(dto.getTitle().trim());
        project.setDescription(dto.getDescription().trim());
        project.setBudget(calculatedBudget);
        project.setClient(client);
        project.setStatus("Open");

        for (MilestoneDTO.CreateRequest m : dto.getMilestones()) {
            Milestone milestone = new Milestone();
            milestone.setTitle(m.getTitle().trim());
            milestone.setDescription(m.getDescription() != null ? m.getDescription().trim() : null);
            milestone.setAmount(m.getAmount());
            milestone.setDueDate(m.getDueDate());
            milestone.setStatus("Created");
            milestone.setProject(project);
            project.getMilestones().add(milestone);
        }

        Project saved = projectRepository.save(project);

        eventPublisher.publish(new HireFlowEvent("project.created", currentUserId, saved.getId(), null)
                .put("title", saved.getTitle())
                .put("budget", saved.getBudget()));

        return mapToDto(saved);
    }

    @Transactional
    public String update(Long currentUserId, Long id, ProjectDTO.UpdateRequest dto) {
        Project project = projectRepository.findById(id)
                .filter(p -> p.getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Open".equals(project.getStatus())) {
            throw new ApiException("Only open projects can be edited.");
        }

        if (dto.getTitle() != null) project.setTitle(dto.getTitle().trim());
        if (dto.getDescription() != null) project.setDescription(dto.getDescription().trim());
        if (dto.getBudget() != null) project.setBudget(dto.getBudget());

        projectRepository.save(project);
        return "Project updated.";
    }

    @Transactional
    public String delete(Long currentUserId, Long id) {
        Project project = projectRepository.findById(id)
                .filter(p -> p.getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Open".equals(project.getStatus())) {
            throw new ApiException("Only open projects can be deleted.");
        }

        projectRepository.delete(project);
        return "Project deleted.";
    }

    @Transactional
    public void recalculateBudget(Long projectId) {
        projectRepository.findById(projectId).ifPresent(project -> {
            BigDecimal total = project.getMilestones().stream()
                    .map(Milestone::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            project.setBudget(total);
            projectRepository.save(project);
        });
    }

    @Transactional
    public void checkAndCompleteProject(Long projectId) {
        projectRepository.findById(projectId).ifPresent(project -> {
            if (project.getMilestones().isEmpty()) return;
            boolean allReleased = project.getMilestones().stream()
                    .allMatch(m -> "Released".equals(m.getStatus()));
            if (allReleased) {
                project.setStatus("Completed");
                projectRepository.save(project);
            }
        });
    }

    public ProjectDTO.Response mapToDto(Project p) {
        ProjectDTO.Response dto = new ProjectDTO.Response();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setDescription(p.getDescription());
        dto.setBudget(p.getBudget());
        dto.setStatus(p.getStatus());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setClientId(p.getClient() != null ? p.getClient().getId() : null);
        dto.setClientName(p.getClient() != null ? p.getClient().getFullName() : "");
        dto.setFreelancerId(p.getFreelancer() != null ? p.getFreelancer().getId() : null);
        dto.setFreelancerName(p.getFreelancer() != null ? p.getFreelancer().getFullName() : null);
        dto.setMilestones(p.getMilestones().stream().map(this::mapMilestoneToDto).collect(Collectors.toList()));
        return dto;
    }

    private MilestoneDTO.Response mapMilestoneToDto(Milestone m) {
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
}
