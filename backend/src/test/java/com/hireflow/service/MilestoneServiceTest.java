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

import com.hireflow.dto.MilestoneDTO;
import com.hireflow.entities.Milestone;
import com.hireflow.entities.Project;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ApiException;
import com.hireflow.messaging.EventPublisher;
import com.hireflow.repository.DeliverableRepository;
import com.hireflow.repository.MilestoneRepository;
import com.hireflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MilestoneServiceTest {

    @Mock
    private MilestoneRepository milestoneRepository;
    @Mock
    private DeliverableRepository deliverableRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProjectService projectService;
    @Mock
    private EventPublisher eventPublisher;
    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private MilestoneService milestoneService;

    private Milestone buildMilestone(String status, Long clientId) {
        User client = new User();
        client.setId(clientId);

        Project project = new Project();
        project.setId(100L);
        project.setClient(client);

        Milestone milestone = new Milestone();
        milestone.setId(5L);
        milestone.setStatus(status);
        milestone.setProject(project);
        return milestone;
    }

    @Test
    void approve_rejectsWhenNotDelivered() {
        Milestone milestone = buildMilestone("Funded", 1L);
        when(milestoneRepository.findById(5L)).thenReturn(Optional.of(milestone));

        assertThatThrownBy(() -> milestoneService.approve(1L, 5L))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void approve_releasesPaymentAndPublishesEvent() {
        Milestone milestone = buildMilestone("Delivered", 1L);
        when(milestoneRepository.findById(5L)).thenReturn(Optional.of(milestone));

        String result = milestoneService.approve(1L, 5L);

        assertThat(result).contains("approved");
        assertThat(milestone.getStatus()).isEqualTo("Released");
        verify(projectService).checkAndCompleteProject(100L);
        verify(eventPublisher).publish(any());
    }

    @Test
    void dispute_marksMilestoneDisputed() {
        Milestone milestone = buildMilestone("Delivered", 1L);
        when(milestoneRepository.findById(5L)).thenReturn(Optional.of(milestone));

        MilestoneDTO.DisputeRequest dto = new MilestoneDTO.DisputeRequest("This is a valid reason for dispute");

        String result = milestoneService.dispute(1L, 5L, dto);

        assertThat(result).contains("Dispute raised");
        assertThat(milestone.getStatus()).isEqualTo("Disputed");
        verify(eventPublisher).publish(any());
    }
}
