package org.example.datting.service;

import lombok.RequiredArgsConstructor;
import org.example.datting.dto.request.UserProfileRequest;
import org.example.datting.dto.response.UserProfileResponse;
import org.example.datting.entity.UserPhoto;
import org.example.datting.entity.UserProfile;
import org.example.datting.enums.ProfileVisibility;
import org.example.datting.exception.BadRequestException;
import org.example.datting.exception.DuplicateResourceException;
import org.example.datting.exception.ResourceNotFoundException;
import org.example.datting.repository.UserPhotoRepository;
import org.example.datting.repository.UserProfileRepository;
import org.example.datting.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserPhotoRepository userPhotoRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public UserProfileResponse createUserProfile(Long userId, UserProfileRequest request) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Create your account first. User not found with id: " + userId);
        }
        if (userProfileRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Profile already exists for user id: " + userId);
        }
        validateMinimumAge(request.getDateOfBirth());

        UserProfile profile = modelMapper.map(request, UserProfile.class);
        profile.setId(null);
        profile.setUserId(userId);
        profile.setVisibility(request.getVisibility() != null ? request.getVisibility() : ProfileVisibility.PUBLIC);
        profile.setCreatedAt(LocalDateTime.now());

        UserProfile savedProfile = userProfileRepository.save(profile);
        return modelMapper.map(savedProfile, UserProfileResponse.class);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        UserProfile profile = findProfileByUserId(userId);
        return modelMapper.map(profile, UserProfileResponse.class);
    }

    @Transactional
    public UserProfileResponse updateUserProfile(Long userId, UserProfileRequest request) {
        UserProfile profile = findProfileByUserId(userId);
        validateMinimumAge(request.getDateOfBirth());

        profile.setFullName(request.getFullName());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());
        profile.setBio(request.getBio());
        profile.setCity(request.getCity());
        profile.setLatitude(request.getLatitude());
        profile.setLongitude(request.getLongitude());
        if (request.getVisibility() != null) {
            profile.setVisibility(request.getVisibility());
        }

        UserProfile updatedProfile = userProfileRepository.save(profile);
        return modelMapper.map(updatedProfile, UserProfileResponse.class);
    }

    @Transactional
    public void deleteUserProfile(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        UserProfile profile = findProfileByUserId(userId);
        userPhotoRepository.deleteByUserId(userId);
        userProfileRepository.delete(profile);
    }

    @Transactional
    public UserProfileResponse toggleVisibility(Long userId, ProfileVisibility visibility) {
        UserProfile userProfile = findProfileByUserId(userId);
        userProfile.setVisibility(visibility);
        UserProfile updatedProfile = userProfileRepository.save(userProfile);
        return modelMapper.map(updatedProfile, UserProfileResponse.class);
    }

    @Transactional
    public void deletePhoto(Long userId, Long photoId) {
        UserPhoto photo = userPhotoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo not found with id: " + photoId));
        boolean wasPrimary = Boolean.TRUE.equals(photo.getIsPrimary());

        userPhotoRepository.delete(photo);

        if (wasPrimary) {
            List<UserPhoto> remainingPhotos = userPhotoRepository.findByUserIdOrderByIdAsc(userId);
            if (!remainingPhotos.isEmpty()) {
                UserPhoto nextPrimary = remainingPhotos.get(0);
                nextPrimary.setIsPrimary(true);
                userPhotoRepository.save(nextPrimary);
            }
        }
    }

    @Transactional
    public void setPrimaryPhoto(Long userId, Long photoId) {
        userPhotoRepository.findByIdAndUserId(photoId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Photo not found with id: " + photoId));

        List<UserPhoto> userPhotos = userPhotoRepository.findByUserIdOrderByIdAsc(userId);
        for (UserPhoto photo : userPhotos) {
            photo.setIsPrimary(photo.getId().equals(photoId));
        }
        userPhotoRepository.saveAll(userPhotos);
    }

    private UserProfile findProfileByUserId(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found for user id: " + userId));
    }

    private void validateMinimumAge(LocalDate dateOfBirth) {
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < 18) {
            throw new BadRequestException("Age below 18 years is not allowed");
        }
    }
}
