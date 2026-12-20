package org.example.datting.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.datting.dto.request.UserProfileRequest;
import org.example.datting.dto.request.VisibilityUpdateRequest;
import org.example.datting.dto.response.UserProfileResponse;
import org.example.datting.service.UserProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @PostMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> createUserProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userProfileService.createUserProfile(userId, request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userProfileService.getUserProfile(userId));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserProfileResponse> updateUserProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileRequest request
    ) {
        return ResponseEntity.ok(userProfileService.updateUserProfile(userId, request));
    }

    @PatchMapping("/{userId}/visibility")
    public ResponseEntity<UserProfileResponse> toggleVisibility(
            @PathVariable Long userId,
            @Valid @RequestBody VisibilityUpdateRequest request
    ) {
        return ResponseEntity.ok(userProfileService.toggleVisibility(userId, request.getVisibility()));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUserProfile(@PathVariable Long userId) {
        userProfileService.deleteUserProfile(userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/photos/{photoId}")
    public ResponseEntity<Void> deletePhoto(
            @PathVariable Long userId,
            @PathVariable Long photoId
    ) {
        userProfileService.deletePhoto(userId, photoId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/photos/{photoId}/primary")
    public ResponseEntity<Void> setPrimaryPhoto(
            @PathVariable Long userId,
            @PathVariable Long photoId
    ) {
        userProfileService.setPrimaryPhoto(userId, photoId);
        return ResponseEntity.noContent().build();
    }
}
