package com.hireflow.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hireflow.dto.UserDTO;
import com.hireflow.entities.User;
import com.hireflow.exceptions.ResourceNotFoundException;
import com.hireflow.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserDTO.Response getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return mapToDto(user);
    }

    @Transactional
    public UserDTO.Response updateProfile(Long currentUserId, UserDTO.UpdateProfileRequest dto) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (dto.getFullName() != null) user.setFullName(dto.getFullName().trim());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone().trim());
        if (dto.getBio() != null) user.setBio(dto.getBio().trim());
        if (dto.getSkills() != null) user.setSkills(dto.getSkills().trim());

        userRepository.save(user);
        return mapToDto(user);
    }

    public UserDTO.Response mapToDto(User u) {
        UserDTO.Response dto = new UserDTO.Response();
        dto.setId(u.getId());
        dto.setFullName(u.getFullName());
        dto.setEmail(u.getEmail());
        dto.setPhone(u.getPhone());
        dto.setRole(u.getRole().name());
        dto.setBio(u.getBio());
        dto.setSkills(u.getSkills());
        dto.setBlocked(u.isBlocked());
        dto.setCreatedAt(u.getCreatedAt());
        return dto;
    }
}
