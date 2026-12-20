package org.example.datting.repository;

import org.example.datting.entity.Interest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterestRepository extends JpaRepository<Interest, Long> {
    boolean existsByNameIgnoreCase(String name);
}
