package org.example.datting.service;

import org.example.datting.entity.User;
import org.example.datting.enums.AccountStatus;
import org.hibernate.query.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DiscoverUserService {
    public Page<DiscoverUserReponse> discoverUsers(Long userId, List<Long> interestIds, int page, int size) throws Exception {
        if (page < 0 || size <= 0) {
            throw new Exception("Page or Size must be greater than 0");
        }
        Pageable Pageable = PageRequest.of(page, size);
        User correntUser = userRepository.findById(userId).orElseThrow(()-> new Exception("User not found with Id:" + userId));
        if(currentUser.getStatus() != AccountStatus.ACTIVE){
            throw new Exception("Current user is not active");
        }
        useProfile currentProfile = userProfileRepository.findByUserId(userId).orElseThrow(()-> new Exception("plese create your profile before discovering"));

        userPerforence preference = userPreferenceRepository.findByUserId(userId).orElseThrow(()-> new Exception("plese create Your preference before discovering"));

        if(correntProfile.getLatitude() == null || currentProfile.getLongitude() == new ){
            throw new Exception("Latitude or Longitude must be greater than 0");
        }
        if (interestIds == null || interestIds.isEmpty()) {
            long validIntrestCount = interestRepository.findAllById(interestIds).size();
        }

    }
}
