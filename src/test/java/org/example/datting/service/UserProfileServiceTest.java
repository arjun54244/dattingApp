package org.example.datting.service;

import org.example.datting.dto.request.UserProfileRequest;
import org.example.datting.dto.response.UserProfileResponse;
import org.example.datting.entity.UserPhoto;
import org.example.datting.entity.UserProfile;
import org.example.datting.enums.Gender;
import org.example.datting.enums.ProfileVisibility;
import org.example.datting.exception.BadRequestException;
import org.example.datting.exception.DuplicateResourceException;
import org.example.datting.exception.ResourceNotFoundException;
import org.example.datting.repository.UserPhotoRepository;
import org.example.datting.repository.UserProfileRepository;
import org.example.datting.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private UserPhotoRepository userPhotoRepository;

    private UserProfileService userProfileService;

    @BeforeEach
    void setUp() {
        userProfileService = new UserProfileService(
                userRepository,
                userProfileRepository,
                userPhotoRepository,
                new ModelMapper()
        );
    }

    @Test
    void createUserProfile_success() {
        UserProfileRequest request = validProfileRequest(LocalDate.of(2000, 1, 15));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userProfileRepository.existsByUserId(1L)).thenReturn(false);
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> {
            UserProfile saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserProfileResponse response = userProfileService.createUserProfile(1L, request);

        assertEquals(10L, response.getId());
        assertEquals(1L, response.getUserId());
        assertEquals("Alex Morgan", response.getFullName());
        assertEquals(ProfileVisibility.PUBLIC, response.getVisibility());
    }

    @Test
    void createUserProfile_under18_throwsBadRequest() {
        UserProfileRequest request = validProfileRequest(LocalDate.now().minusYears(17));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userProfileRepository.existsByUserId(1L)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> userProfileService.createUserProfile(1L, request));
        verify(userProfileRepository, never()).save(any());
    }

    @Test
    void createUserProfile_alreadyExists_throwsDuplicate() {
        UserProfileRequest request = validProfileRequest(LocalDate.of(2000, 1, 15));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userProfileRepository.existsByUserId(1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> userProfileService.createUserProfile(1L, request));
    }

    @Test
    void toggleVisibility_updatesProfileByUserId() {
        UserProfile existing = UserProfile.builder()
                .id(10L)
                .userId(1L)
                .fullName("Alex Morgan")
                .dateOfBirth(LocalDate.of(2000, 1, 15))
                .gender(Gender.FEMALE)
                .bio("Hello")
                .city("NYC")
                .visibility(ProfileVisibility.PUBLIC)
                .createdAt(LocalDateTime.now())
                .build();

        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.of(existing));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response = userProfileService.toggleVisibility(1L, ProfileVisibility.PRIVATE);

        assertEquals(ProfileVisibility.PRIVATE, response.getVisibility());
    }

    @Test
    void deleteUserProfile_deletesOnlyUsersPhotosAndProfile() {
        UserProfile existing = UserProfile.builder()
                .id(10L)
                .userId(1L)
                .build();

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userProfileRepository.findByUserId(1L)).thenReturn(Optional.of(existing));

        userProfileService.deleteUserProfile(1L);

        verify(userPhotoRepository).deleteByUserId(1L);
        verify(userPhotoRepository, never()).deleteAll();
        verify(userProfileRepository).delete(existing);
    }

    @Test
    void deleteUserProfile_userMissing_throwsNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> userProfileService.deleteUserProfile(99L));
    }

    @Test
    void deletePhoto_promotesNextPrimaryPhoto() {
        UserPhoto primary = UserPhoto.builder().id(1L).userId(1L).photoUrl("p1.jpg").isPrimary(true).build();
        UserPhoto secondary = UserPhoto.builder().id(2L).userId(1L).photoUrl("p2.jpg").isPrimary(false).build();

        when(userPhotoRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(primary));
        when(userPhotoRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(secondary));

        userProfileService.deletePhoto(1L, 1L);

        verify(userPhotoRepository).delete(primary);
        assertTrue(secondary.getIsPrimary());
        verify(userPhotoRepository).save(secondary);
    }

    @Test
    void setPrimaryPhoto_updatesPrimaryFlag() {
        UserPhoto photo1 = UserPhoto.builder().id(1L).userId(1L).photoUrl("p1.jpg").isPrimary(true).build();
        UserPhoto photo2 = UserPhoto.builder().id(2L).userId(1L).photoUrl("p2.jpg").isPrimary(false).build();

        when(userPhotoRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(photo2));
        when(userPhotoRepository.findByUserIdOrderByIdAsc(1L)).thenReturn(List.of(photo1, photo2));

        userProfileService.setPrimaryPhoto(1L, 2L);

        assertFalse(photo1.getIsPrimary());
        assertTrue(photo2.getIsPrimary());
        verify(userPhotoRepository).saveAll(List.of(photo1, photo2));
    }

    private UserProfileRequest validProfileRequest(LocalDate dob) {
        UserProfileRequest request = new UserProfileRequest();
        request.setFullName("Alex Morgan");
        request.setDateOfBirth(dob);
        request.setGender(Gender.FEMALE);
        request.setBio("Love hiking and coffee");
        request.setCity("New York");
        return request;
    }
}
