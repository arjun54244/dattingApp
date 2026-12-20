package org.example.datting.service;

import org.example.datting.dto.request.UserRegistrationRequest;
import org.example.datting.dto.response.UserRegistrationResponse;
import org.example.datting.entity.User;
import org.example.datting.enums.AccountStatus;
import org.example.datting.enums.Role;
import org.example.datting.exception.DuplicateResourceException;
import org.example.datting.exception.ResourceNotFoundException;
import org.example.datting.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, new ModelMapper(), passwordEncoder);
    }

    @Test
    void createUser_success() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setEmail("alex@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        UserRegistrationResponse response = userService.createUser(request);

        assertEquals(1L, response.getId());
        assertEquals("alex@example.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());
        assertEquals(AccountStatus.ACTIVE, response.getStatus());
        assertNotNull(response.getCreatedAt());
    }

    @Test
    void createUser_duplicateEmail_throwsException() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setEmail("alex@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmail("alex@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userService.createUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void getUserById_success() {
        User user = User.builder()
                .id(1L)
                .email("alex@example.com")
                .password("encoded")
                .role(Role.USER)
                .status(AccountStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserRegistrationResponse response = userService.getUserById(1L);

        assertEquals(1L, response.getId());
        assertEquals("alex@example.com", response.getEmail());
    }
}
