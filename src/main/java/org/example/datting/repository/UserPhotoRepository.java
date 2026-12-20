package org.example.datting.repository;

import org.example.datting.entity.UserPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPhotoRepository extends JpaRepository<UserPhoto, Long> {
    List<UserPhoto> findByUserIdOrderByIdAsc(Long userId);

    Optional<UserPhoto> findByIdAndUserId(Long photoId, Long userId);

    void deleteByUserId(Long userId);
}
