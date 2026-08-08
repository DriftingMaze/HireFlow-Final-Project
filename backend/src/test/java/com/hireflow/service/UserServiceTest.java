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

import com.hireflow.dto.UserDTO;
import com.hireflow.entities.User;
import com.hireflow.enums.UserRole;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setFullName("Jane Doe");
        user.setEmail("jane@example.com");
        user.setRole(UserRole.Freelancer);
        user.setBlocked(false);
        return user;
    }

    @Test
    void getById_throwsWhenUserMissing() {
        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(42L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getById_mapsUserFieldsCorrectly() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser()));

        UserDTO.Response dto = userService.getById(1L);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getFullName()).isEqualTo("Jane Doe");
        assertThat(dto.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    void updateProfile_updatesOnlyProvidedFields() {
        User user = existingUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDTO.UpdateProfileRequest dto = new UserDTO.UpdateProfileRequest();
        dto.setFullName("Jane Updated");

        UserDTO.Response result = userService.updateProfile(1L, dto);

        assertThat(result.getFullName()).isEqualTo("Jane Updated");
    }
}
