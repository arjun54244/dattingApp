package org.example.datting.controller;

import lombok.RequiredArgsConstructor;
import org.example.datting.dto.response.UserPreferenceResponse;
import org.example.datting.entity.UserPreference;
import org.example.datting.service.UserPreferenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}/preferences")
@RequiredArgsConstructor
public class UserPreferenceController {
    private  final UserPreferenceService userPreferenceService;
    @PostMapping("/create")
    public ResponseEntity<UserPreferenceResponse> createProferences(@PathVariable Integer userId, @RequestBody UserPreference userPreference) {}

    @PutMapping("/update")
    public ResponseEntity<UserPreferenceService> updateProferences(@PathVariable Integer userId, @RequestBody UserPreference userPreference) {
        return ResponseEntity.ok(userPreferenceService );
    }
}
