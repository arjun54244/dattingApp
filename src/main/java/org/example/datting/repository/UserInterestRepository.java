package org.example.datting.repository;

import org.example.datting.entity.UserInterest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserInterestRepository extends JpaRepository<UserInterest, Long> {
    List<UserInterest> findByUserId(Long userId);

    boolean existsByUserIdAndInterestId(Long userId, Long interestId);

    Optional<UserInterest> findByUserIdAndInterestId(Long userId, Long interestId);
}
