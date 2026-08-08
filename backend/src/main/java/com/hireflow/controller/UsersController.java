package com.hireflow.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hireflow.config.UserPrincipal;
import com.hireflow.dto.UserDTO;
import com.hireflow.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserDTO.Response> getMe(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(userService.getById(principal.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO.Response> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PutMapping("/me")
    public ResponseEntity<UserDTO.Response> updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                                            @Valid @RequestBody UserDTO.UpdateProfileRequest dto) {
        return ResponseEntity.ok(userService.updateProfile(principal.getId(), dto));
    }
}
