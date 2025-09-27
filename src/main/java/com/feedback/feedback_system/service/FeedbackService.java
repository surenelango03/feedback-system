package com.feedback.feedback_system.service;

import com.feedback.feedback_system.model.Feedback;
import com.feedback.feedback_system.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ProductService productService;
    
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }
    
    public Optional<Feedback> getFeedbackById(Long id) {
        return feedbackRepository.findById(id);
    }
    
    public Feedback createFeedback(Feedback feedback) {
        // Verify user exists
        userService.getUserById(feedback.getUser().getId())
            .orElseThrow(() -> new RuntimeException("User not found with id: " + feedback.getUser().getId()));
        
        // Verify product exists
        productService.getProductById(feedback.getProduct().getId())
            .orElseThrow(() -> new RuntimeException("Product not found with id: " + feedback.getProduct().getId()));
        
        // Check if user has already given feedback for this product
        if (feedbackRepository.existsByUserIdAndProductId(
            feedback.getUser().getId(), feedback.getProduct().getId())) {
            throw new RuntimeException("User has already given feedback for this product");
        }
        
        // Validate rating
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }
        
        return feedbackRepository.save(feedback);
    }
    
    public Feedback updateFeedback(Long id, Feedback feedbackDetails) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));
        
        feedback.setRating(feedbackDetails.getRating());
        feedback.setComment(feedbackDetails.getComment());
        
        return feedbackRepository.save(feedback);
    }
    
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback not found with id: " + id));
        feedbackRepository.delete(feedback);
    }
    
    public List<Feedback> getFeedbackByProduct(Long productId) {
        return feedbackRepository.findByProductId(productId);
    }
    
    public List<Feedback> getFeedbackByUser(Long userId) {
        return feedbackRepository.findByUserId(userId);
    }
    
    public List<Feedback> getFeedbackByRating(Integer rating) {
        return feedbackRepository.findByRating(rating);
    }
}