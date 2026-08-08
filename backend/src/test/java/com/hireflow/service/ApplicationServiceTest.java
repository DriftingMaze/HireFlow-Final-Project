package com.hireflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hireflow.dto.ApplicationDTO;
import com.hireflow.entities.Application;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.repository.ApplicationRepository;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EventPublisher eventPublisher;

    @InjectMocks
    private ApplicationService applicationService;

    private Project openProject(Long clientId) {
        User client = new User();
        client.setId(clientId);

        Project project = new Project();
        project.setId(100L);
        project.setStatus("Open");
        project.setClient(client);
        project.setApplications(new java.util.ArrayList<>());
        return project;
    }

    @Test
    void apply_rejectsWhenProjectNotOpen() {
        Project project = openProject(1L);
        project.setStatus("Assigned");
        when(projectRepository.findById(100L)).thenReturn(Optional.of(project));

        ApplicationDTO.ApplyRequest dto = new ApplicationDTO.ApplyRequest();
        dto.setProposal("A".repeat(60));

        assertThatThrownBy(() -> applicationService.apply(2L, 100L, dto))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void apply_savesApplicationAndPublishesEvent() {
        Project project = openProject(1L);
        when(projectRepository.findById(100L)).thenReturn(Optional.of(project));
        when(applicationRepository.existsByProjectIdAndFreelancerId(100L, 2L)).thenReturn(false);
        when(userRepository.getReferenceById(2L)).thenReturn(new User());

        ApplicationDTO.ApplyRequest dto = new ApplicationDTO.ApplyRequest();
        dto.setProposal("A very solid proposal with enough characters to pass validation.");

        String result = applicationService.apply(2L, 100L, dto);

        assertThat(result).contains("submitted successfully");
        verify(applicationRepository).save(any(Application.class));
        verify(eventPublisher).publish(any());
    }
}
