package com.example.Auth.Service.service;

import com.example.Auth.Service.dto.RegisterUserRequest;
import com.example.Auth.Service.dto.UpdateUserRequest;
import com.example.Auth.Service.dto.UserResponse;
import com.example.Auth.Service.entity.User;
import com.example.Auth.Service.exceptions.EmailAlreadyExistsException;
import com.example.Auth.Service.exceptions.UserNotFoundException;
import com.example.Auth.Service.mapper.UserMapper;
import com.example.Auth.Service.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@AllArgsConstructor
public class UserService {
    @Autowired
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;



    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public Optional<User> findById(UUID id) {
        return userRepository.findById(id);
    }

    public UserResponse registerUser(RegisterUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "An account with this email already exists"
            );
        }

        System.out.println("MAIL_USERNAME=" + System.getenv("MAIL_USERNAME"));

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        User savedUser = userRepository.save(user);

        emailVerificationService.sendVerificationEmail(savedUser);


        return userMapper.toResponse(savedUser);

    }

    public UserResponse updateUser(UUID id, UpdateUserRequest request)
    {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        user.setFullName(request.fullName());
        user.setAvatarUrl(request.avatarUrl());

        User updatedUser  = userRepository.save(user);

        return userMapper.toResponse(updatedUser );
    }

    public void deactivateAccount(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        user.setActive(false);

        userRepository.save(user);
    }





}
