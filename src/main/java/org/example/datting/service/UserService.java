package org.example.datting.service;

import lombok.RequiredArgsConstructor;
import org.example.datting.dto.request.UserRegistrationRequest;
import org.example.datting.dto.response.UserRegistrationResponse;
import org.example.datting.entity.User;
import org.example.datting.enums.AccountStatus;
import org.example.datting.enums.Role;
import org.example.datting.exception.DuplicateResourceException;
import org.example.datting.exception.ResourceNotFoundException;
import org.example.datting.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserRegistrationResponse createUser(UserRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        User user = modelMapper.map(request, User.class);
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(Role.USER);
        user.setStatus(AccountStatus.ACTIVE);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserRegistrationResponse.class);
    }

    @Transactional(readOnly = true)
    public UserRegistrationResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist with id: " + userId));
        return modelMapper.map(user, UserRegistrationResponse.class);
    }
}
