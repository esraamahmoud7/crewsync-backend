package com.example.Auth.Service.controller;

import com.example.Auth.Service.dto.RegisterUserRequest;
import com.example.Auth.Service.dto.UpdateUserRequest;
import com.example.Auth.Service.dto.UserResponse;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.exceptions.UserNotFoundException;
import com.example.Auth.Service.mapper.UserMapper;
import com.example.Auth.Service.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@AllArgsConstructor
public class UserController {

    @Autowired
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {

        User user = userService.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found")
                );

        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(@RequestBody RegisterUserRequest request)
    {
        UserResponse user = userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id, @RequestBody UpdateUserRequest request)
    {
        UserResponse user = userService.updateUser(id,request);

        return ResponseEntity.ok(user);
    }

    @PatchMapping("/me/deactivate")
    public ResponseEntity<Void> deactivateAccount(
            Authentication authentication) {

        userService.deactivateAccount(authentication.getName());

        return ResponseEntity.noContent().build();
    }
}
