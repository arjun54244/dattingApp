package org.example.datting.repository;

import org.example.datting.entity.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference,Integer> {
    Optional<UserPreference> findByUserId(Integer userId);

    boolean existsByUserId(Long UserId);
}
