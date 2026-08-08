package com.hireflow.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.ApplicationDTO;
import com.hireflow.entities.Application;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.ApplicationRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.messaging.HireFlowEvent;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventPublisher eventPublisher;

    @Transactional
    public String apply(Long currentUserId, Long projectId, ApplicationDTO.ApplyRequest dto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Open".equals(project.getStatus())) {
            throw new ApiException("Project is no longer accepting applications.");
        }
        if (project.getClient().getId().equals(currentUserId)) {
            throw new ApiException("You cannot apply to your own project.");
        }
        if (applicationRepository.existsByProjectIdAndFreelancerId(projectId, currentUserId)) {
            throw new ApiException("You have already applied to this project.", HttpStatus.CONFLICT);
        }

        User freelancer = userRepository.getReferenceById(currentUserId);

        Application application = new Application();
        application.setProject(project);
        application.setFreelancer(freelancer);
        application.setProposal(dto.getProposal().trim());
        application.setStatus("Pending");

        applicationRepository.save(application);

        eventPublisher.publish(new HireFlowEvent("application.submitted", currentUserId, projectId, null)
                .put("proposal", application.getProposal()));

        return "Application submitted successfully.";
    }

    public List<ApplicationDTO.Response> getApplicants(Long currentUserId, String currentUserRole, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if ("Client".equals(currentUserRole) && !project.getClient().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Forbidden");
        }

        return applicationRepository.findByProjectIdOrderByAppliedAtDesc(projectId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public String selectFreelancer(Long currentUserId, Long projectId, Long freelancerId) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> p.getClient().getId().equals(currentUserId))
                .orElseThrow(() -> new ResourceNotFoundException("Project not found."));

        if (!"Open".equals(project.getStatus())) {
            throw new ApiException("Project is not open.");
        }

        Application application = project.getApplications().stream()
                .filter(a -> a.getFreelancer().getId().equals(freelancerId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        for (Application app : project.getApplications()) {
            app.setStatus(app.getFreelancer().getId().equals(freelancerId) ? "Selected" : "Rejected");
        }

        project.setFreelancer(application.getFreelancer());
        project.setStatus("Assigned");

        projectRepository.save(project);

        eventPublisher.publish(new HireFlowEvent("application.selected", currentUserId, projectId, null)
                .put("freelancerId", freelancerId));

        return "Freelancer assigned successfully.";
    }

    public List<ApplicationDTO.Response> getMyApplications(Long currentUserId) {
        return applicationRepository.findByFreelancerIdOrderByAppliedAtDesc(currentUserId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private ApplicationDTO.Response mapToDto(Application a) {
        ApplicationDTO.Response dto = new ApplicationDTO.Response();
        dto.setId(a.getId());
        dto.setProposal(a.getProposal());
        dto.setStatus(a.getStatus());
        dto.setAppliedAt(a.getAppliedAt());
        dto.setProjectId(a.getProject() != null ? a.getProject().getId() : null);
        dto.setProjectTitle(a.getProject() != null ? a.getProject().getTitle() : "");
        dto.setFreelancerId(a.getFreelancer() != null ? a.getFreelancer().getId() : null);
        dto.setFreelancerName(a.getFreelancer() != null ? a.getFreelancer().getFullName() : "");
        dto.setClientId(a.getProject() != null && a.getProject().getClient() != null ? a.getProject().getClient().getId() : 0L);
        dto.setClientName(a.getProject() != null && a.getProject().getClient() != null ? a.getProject().getClient().getFullName() : "");
        return dto;
    }
}
