package com.hireflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hireflow.dto.ProjectDTO;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.ProjectRepository;
import com.hireflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void getById_throwsWhenProjectMissing() {
        when(projectRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getById(42L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_returnsProjectDetails() {
        User client = new User();
        client.setId(1L);
        client.setFullName("Client Carl");

        Project project = new Project();
        project.setId(42L);
        project.setTitle("Build a landing page");
        project.setStatus("Open");
        project.setClient(client);

        when(projectRepository.findById(42L)).thenReturn(Optional.of(project));

        ProjectDTO.Response dto = projectService.getById(42L);

        assertThat(dto.getId()).isEqualTo(42L);
        assertThat(dto.getTitle()).isEqualTo("Build a landing page");
    }
}
