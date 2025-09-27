package com.feedback.feedback_system.repository;

import com.feedback.feedback_system.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VendorRepository extends JpaRepository<Vendor, Long> {
    Optional<Vendor> findByContactEmail(String contactEmail);
    boolean existsByContactEmail(String contactEmail);
}