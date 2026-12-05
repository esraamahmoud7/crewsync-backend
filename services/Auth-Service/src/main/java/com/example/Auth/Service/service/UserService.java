package com.example.Auth.Service.service;

import com.example.Auth.Service.dto.RegisterUserRequest;
import com.example.Auth.Service.dto.UserResponse;
import com.example.Auth.Service.entity.User;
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
//    private UserResponse toUserResponse(User user) {
//        return new UserResponse(
//                user.getId(),
//                user.getFullName(),
//                user.getEmail(),
//                user.getAvatarUrl(),
//                user.getActive(),
//                user.getEmailVerified(),
//                user.getCreatedAt()
//        );
//    }

    public UserResponse registerUser(RegisterUserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);

    }





}
