package com.feedback.feedback_system.repository;

import com.feedback.feedback_system.model.ReviewReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewReplyRepository extends JpaRepository<ReviewReply, Long> {
    List<ReviewReply> findByFeedbackId(Long feedbackId);
    List<ReviewReply> findByVendorId(Long vendorId);
    boolean existsByFeedbackId(Long feedbackId);
}