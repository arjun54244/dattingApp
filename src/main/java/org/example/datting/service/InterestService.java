package org.example.datting.service;

import lombok.RequiredArgsConstructor;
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
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InterestService {

    private final UserRepository userRepository;
    private final InterestRepository interestRepository;
    private final UserInterestRepository userInterestRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public InterestResponse createInterest(InterestRequest request) {
        if (interestRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new DuplicateResourceException("Interest already exists: " + request.getName());
        }

        Interest interest = Interest.builder()
                .name(request.getName().trim())
                .description(request.getDescription().trim())
                .build();

        Interest saved = interestRepository.save(interest);
        return modelMapper.map(saved, InterestResponse.class);
    }

    @Transactional(readOnly = true)
    public List<InterestResponse> getAllInterests() {
        return interestRepository.findAll().stream()
                .map(interest -> modelMapper.map(interest, InterestResponse.class))
                .toList();
    }

    @Transactional
    public UserInterestResponse addInterest(Long userId, Long interestId) {
        validateUserExists(userId);

        Interest interest = interestRepository.findById(interestId)
                .orElseThrow(() -> new ResourceNotFoundException("Interest not found with id: " + interestId));

        if (userInterestRepository.existsByUserIdAndInterestId(userId, interestId)) {
            throw new DuplicateResourceException("User already has interest with id: " + interestId);
        }

        UserInterest userInterest = UserInterest.builder()
                .userId(userId)
                .interestId(interestId)
                .createdAt(LocalDateTime.now())
                .build();

        UserInterest saved = userInterestRepository.save(userInterest);
        return UserInterestResponse.builder()
                .id(saved.getId())
                .userId(saved.getUserId())
                .interestId(saved.getInterestId())
                .interestName(interest.getName())
                .build();
    }

    @Transactional(readOnly = true)
    public List<UserInterestResponse> getUserInterests(Long userId) {
        validateUserExists(userId);

        List<UserInterest> userInterests = userInterestRepository.findByUserId(userId);
        if (userInterests.isEmpty()) {
            return List.of();
        }

        Set<Long> interestIds = userInterests.stream()
                .map(UserInterest::getInterestId)
                .collect(Collectors.toSet());

        Map<Long, String> interestNamesById = interestRepository.findAllById(interestIds).stream()
                .collect(Collectors.toMap(Interest::getId, Interest::getName));

        return userInterests.stream()
                .map(ui -> UserInterestResponse.builder()
                        .id(ui.getId())
                        .userId(ui.getUserId())
                        .interestId(ui.getInterestId())
                        .interestName(interestNamesById.get(ui.getInterestId()))
                        .build())
                .toList();
    }

    @Transactional
    public void removeInterestFromUser(Long userId, Long interestId) {
        validateUserExists(userId);

        UserInterest userInterest = userInterestRepository.findByUserIdAndInterestId(userId, interestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Interest with id " + interestId + " not found for user id: " + userId
                ));

        userInterestRepository.delete(userInterest);
    }

    private void validateUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
    }
}
