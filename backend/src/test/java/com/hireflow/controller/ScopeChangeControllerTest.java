package com.hireflow.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.hireflow.dto.ScopeChangeDTO;
import com.hireflow.entities.ScopeChangeAlert;
import com.hireflow.exceptions.ApiException;
import com.hireflow.repository.ScopeChangeAlertRepository;

@ExtendWith(MockitoExtension.class)
class ScopeChangeControllerTest {

    @Mock
    private ScopeChangeAlertRepository scopeChangeAlertRepository;

    @InjectMocks
    private ScopeChangeController controller;

    private ScopeChangeAlert alert(Long id, boolean dismissed) {
        ScopeChangeAlert a = new ScopeChangeAlert();
        a.setId(id);
        a.setProjectId(42L);
        a.setTier("Medium");
        a.setClassifiedBy("rule");
        a.setDismissed(dismissed);
        return a;
    }

    @Test
    void getForProject_onlyReturnsNonDismissedAlerts() {
        when(scopeChangeAlertRepository.findByProjectIdAndDismissedFalseOrderByCreatedAtDesc(42L))
                .thenReturn(List.of(alert(1L, false)));

        ResponseEntity<List<ScopeChangeDTO.Response>> response = controller.getForProject(42L);

        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).isDismissed()).isFalse();
    }

    @Test
    void dismiss_throwsNotFoundWhenAlertDoesNotExist() {
        when(scopeChangeAlertRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> controller.dismiss(999L))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void dismiss_setsDismissedTrueAndSaves() {
        ScopeChangeAlert existing = alert(1L, false);
        when(scopeChangeAlertRepository.findById(1L)).thenReturn(Optional.of(existing));

        ResponseEntity<Map<String, String>> response = controller.dismiss(1L);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(existing.isDismissed()).isTrue();
        verify(scopeChangeAlertRepository).save(existing);
    }
}
