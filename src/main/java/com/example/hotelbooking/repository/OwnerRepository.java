package com.example.hotelbooking.repository;

import com.example.hotelbooking.entity.Owner;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    boolean existsByEmail(String email);
}
