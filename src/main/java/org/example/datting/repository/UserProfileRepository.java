package org.example.datting.repository;

import org.example.datting.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    @Query("SELECT p FORM UserProfile p, User u" +
    "WHERE p.userId = u.id" + "AND p.userId <> :userId AND u.status = (:status) AND p.visibility = :visibility")
    List<UserProfile> findDiscoverableProfiles(@Param("userId") Long userId,)

    void deleteByUserId(Long userId);
}
