//
//package com.example.Auth.Service.service;
//
//import com.example.Auth.Service.dto.RegisterUserRequest;
//import com.example.Auth.Service.dto.UserResponse;
//import com.example.Auth.Service.entity.User;
//import com.example.Auth.Service.exceptions.EmailAlreadyExistsException;
//import com.example.Auth.Service.mapper.UserMapper;
//import com.example.Auth.Service.repository.UserRepository;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.security.crypto.password.PasswordEncoder;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class UserServiceTest {
//
//    @Mock
//    private UserRepository userRepository;
//
//    @Mock
//    private UserMapper userMapper;
//
//    @Mock
//    private PasswordEncoder passwordEncoder;
//
//    @InjectMocks
//    private UserService userService;
//
//    @Test
//    void registerUser_shouldRegisterSuccessfully() {
//        RegisterUserRequest request = new RegisterUserRequest(
//                "Esraa Mahmoud",
//                "esraa@example.com",
//                "password123"
//        );
//
//        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
//        when(passwordEncoder.encode(request.getPassword()))
//                .thenReturn("hashedPassword");
//
//        User savedUser = new User();
//        savedUser.setId(UUID.randomUUID());
//        savedUser.setFullName(request.getFullName());
//        savedUser.setEmail(request.getEmail());
//        savedUser.setPasswordHash("hashedPassword");
//
//        when(userRepository.save(any(User.class))).thenReturn(savedUser);
//
//        UserResponse expected = new UserResponse(
//                "Esraa Mahmoud",
//                "esraa@example.com",
//                null,
//                true,
//                false,
//                LocalDateTime.now()
//        );
//
//        when(userMapper.toResponse(savedUser)).thenReturn(expected);
//
//        UserResponse result = userService.registerUser(request);
//
//        assertNotNull(result);
//        assertEquals("Esraa Mahmoud", result.fullName());
//        assertEquals("esraa@example.com", result.email());
//
//        verify(userRepository).save(any(User.class));
//        verify(passwordEncoder).encode("password123");
//        verify(userMapper).toResponse(savedUser);
//    }
//
//    @Test
//    void registerUser_shouldThrowException_whenEmailExists() {
//        RegisterUserRequest request = new RegisterUserRequest(
//                "Esraa Mahmoud",
//                "esraa@example.com",
//                "password123"
//        );
//
//        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);
//
//        assertThrows(
//                EmailAlreadyExistsException.class,
//                () -> userService.registerUser(request)
//        );
//
//        verify(userRepository, never()).save(any(User.class));
//        verify(passwordEncoder, never()).encode(anyString());
//    }
//
//    @Test
//    void registerUser_shouldSaveHashedPassword() {
//        RegisterUserRequest request = new RegisterUserRequest(
//                "Esraa Mahmoud",
//                "esraa@example.com",
//                "password123"
//        );
//
//        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
//        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
//
//        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
//            User user = invocation.getArgument(0);
//
//            assertEquals("hashedPassword", user.getPasswordHash());
//            assertNotEquals("password123", user.getPasswordHash());
//
//            return user;
//        });
//
//        when(userMapper.toResponse(any(User.class))).thenReturn(
//                new UserResponse(
//                        "Esraa Mahmoud",
//                        "esraa@example.com",
//                        null,
//                        true,
//                        false,
//                        LocalDateTime.now()
//                )
//        );
//
//        userService.registerUser(request);
//
//        verify(passwordEncoder).encode("password123");
//    }
//
//    @Test
//    void findByEmail_shouldReturnUser_whenEmailExists() {
//        User user = new User();
//        user.setEmail("esraa@example.com");
//
//        when(userRepository.findByEmail("esraa@example.com"))
//                .thenReturn(Optional.of(user));
//
//        Optional<User> result = userService.findByEmail("esraa@example.com");
//
//        assertTrue(result.isPresent());
//        assertEquals(user, result.get());
//    }
//
//    @Test
//    void findByEmail_shouldReturnEmpty_whenEmailDoesNotExist() {
//        when(userRepository.findByEmail("unknown@example.com"))
//                .thenReturn(Optional.empty());
//
//        Optional<User> result = userService.findByEmail("unknown@example.com");
//
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    void findById_shouldReturnUser_whenIdExists() {
//        UUID id = UUID.randomUUID();
//
//        User user = new User();
//        user.setId(id);
//
//        when(userRepository.findById(id)).thenReturn(Optional.of(user));
//
//        Optional<User> result = userService.findById(id);
//
//        assertTrue(result.isPresent());
//        assertEquals(id, result.get().getId());
//    }
//}
