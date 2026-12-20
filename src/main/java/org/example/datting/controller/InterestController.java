package org.example.datting.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.datting.dto.request.InterestRequest;
import org.example.datting.dto.response.InterestResponse;
import org.example.datting.dto.response.UserInterestResponse;
import org.example.datting.service.InterestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InterestController {

    private final InterestService interestService;

    @GetMapping("/interests")
    public ResponseEntity<List<InterestResponse>> getAllInterests() {
        return ResponseEntity.ok(interestService.getAllInterests());
    }

    @PostMapping("/interests")
    public ResponseEntity<InterestResponse> createInterest(@Valid @RequestBody InterestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interestService.createInterest(request));
    }

    @PostMapping("/users/{userId}/interests/{interestId}")
    public ResponseEntity<UserInterestResponse> addInterestToUser(
            @PathVariable Long userId,
            @PathVariable Long interestId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(interestService.addInterest(userId, interestId));
    }

    @GetMapping("/users/{userId}/interests")
    public ResponseEntity<List<UserInterestResponse>> getUserInterests(@PathVariable Long userId) {
        return ResponseEntity.ok(interestService.getUserInterests(userId));
    }

    @DeleteMapping("/users/{userId}/interests/{interestId}")
    public ResponseEntity<Void> removeInterestFromUser(
            @PathVariable Long userId,
            @PathVariable Long interestId
    ) {
        interestService.removeInterestFromUser(userId, interestId);
        return ResponseEntity.noContent().build();
    }
}
