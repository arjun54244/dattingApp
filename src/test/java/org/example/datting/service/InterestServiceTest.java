package org.example.datting.service;

import org.example.datting.dto.request.InterestRequest;
import org.example.datting.dto.response.InterestResponse;
import org.example.datting.dto.response.UserInterestResponse;
import org.example.datting.entity.Interest;
import org.example.datting.entity.UserInterest;
import org.example.datting.exception.DuplicateResourceException;
import org.example.datting.exception.ResourceNotFoundException;
import org.example.datting.repository.InterestRepository;
import org.example.datting.repository.UserInterestRepository;
import org.example.datting.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterestServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private InterestRepository interestRepository;

    @Mock
    private UserInterestRepository userInterestRepository;

    private InterestService interestService;

    @BeforeEach
    void setUp() {
        interestService = new InterestService(
                userRepository,
                interestRepository,
                userInterestRepository,
                new ModelMapper()
        );
    }

    @Test
    void createInterest_success() {
        InterestRequest request = new InterestRequest();
        request.setName("Hiking");
        request.setDescription("Outdoor mountain trails");

        when(interestRepository.existsByNameIgnoreCase("Hiking")).thenReturn(false);
        when(interestRepository.save(any(Interest.class))).thenAnswer(invocation -> {
            Interest saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        InterestResponse response = interestService.createInterest(request);

        assertEquals(1L, response.getId());
        assertEquals("Hiking", response.getName());
    }

    @Test
    void addInterest_success() {
        Interest interest = Interest.builder().id(5L).name("Music").description("Live concerts").build();

        when(userRepository.existsById(1L)).thenReturn(true);
        when(interestRepository.findById(5L)).thenReturn(Optional.of(interest));
        when(userInterestRepository.existsByUserIdAndInterestId(1L, 5L)).thenReturn(false);
        when(userInterestRepository.save(any(UserInterest.class))).thenAnswer(invocation -> {
            UserInterest saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserInterestResponse response = interestService.addInterest(1L, 5L);

        assertEquals(10L, response.getId());
        assertEquals(1L, response.getUserId());
        assertEquals(5L, response.getInterestId());
        assertEquals("Music", response.getInterestName());
    }

    @Test
    void addInterest_userNotFound_throwsException() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> interestService.addInterest(99L, 5L));
    }

    @Test
    void addInterest_duplicate_throwsException() {
        Interest interest = Interest.builder().id(5L).name("Music").description("Live concerts").build();

        when(userRepository.existsById(1L)).thenReturn(true);
        when(interestRepository.findById(5L)).thenReturn(Optional.of(interest));
        when(userInterestRepository.existsByUserIdAndInterestId(1L, 5L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> interestService.addInterest(1L, 5L));
    }

    @Test
    void getUserInterests_returnsMappedNames() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userInterestRepository.findByUserId(1L)).thenReturn(List.of(
                UserInterest.builder().id(10L).userId(1L).interestId(5L).build()
        ));
        when(interestRepository.findAllById(any())).thenReturn(List.of(
                Interest.builder().id(5L).name("Music").description("Live concerts").build()
        ));

        List<UserInterestResponse> responses = interestService.getUserInterests(1L);

        assertEquals(1, responses.size());
        assertEquals("Music", responses.get(0).getInterestName());
    }
}
