package com.feedback.feedback_system.service;

import com.feedback.feedback_system.model.ReviewReply;
import com.feedback.feedback_system.repository.ReviewReplyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewReplyService {
    
    @Autowired
    private ReviewReplyRepository reviewReplyRepository;
    
    @Autowired
    private FeedbackService feedbackService;
    
    @Autowired
    private VendorService vendorService;
    
    public List<ReviewReply> getAllReplies() {
        return reviewReplyRepository.findAll();
    }
    
    public Optional<ReviewReply> getReplyById(Long id) {
        return reviewReplyRepository.findById(id);
    }
    
    public ReviewReply createReply(ReviewReply reply) {
        // Verify feedback exists
        feedbackService.getFeedbackById(reply.getFeedback().getId())
            .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + reply.getFeedback().getId()));
        
        // Verify vendor exists
        vendorService.getVendorById(reply.getVendor().getId())
            .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + reply.getVendor().getId()));
        
        // Check if feedback already has a reply
        if (reviewReplyRepository.existsByFeedbackId(reply.getFeedback().getId())) {
            throw new RuntimeException("Feedback already has a reply");
        }
        
        return reviewReplyRepository.save(reply);
    }
    
    public ReviewReply updateReply(Long id, ReviewReply replyDetails) {
        ReviewReply reply = reviewReplyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Review reply not found with id: " + id));
        
        reply.setReplyText(replyDetails.getReplyText());
        
        return reviewReplyRepository.save(reply);
    }
    
    public void deleteReply(Long id) {
        ReviewReply reply = reviewReplyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Review reply not found with id: " + id));
        reviewReplyRepository.delete(reply);
    }
    
    public List<ReviewReply> getRepliesByFeedback(Long feedbackId) {
        return reviewReplyRepository.findByFeedbackId(feedbackId);
    }
    
    public List<ReviewReply> getRepliesByVendor(Long vendorId) {
        return reviewReplyRepository.findByVendorId(vendorId);
    }
}