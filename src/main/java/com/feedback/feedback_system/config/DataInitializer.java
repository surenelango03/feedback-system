package com.feedback.feedback_system.config;

import com.feedback.feedback_system.model.*;
import com.feedback.feedback_system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;
    
    @Autowired
    private VendorService vendorService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private FeedbackService feedbackService;
    
    @Autowired
    private ReviewReplyService reviewReplyService;

    @Override
    public void run(String... args) throws Exception {
        // Initialize some demo data if the database is empty
        initializeDemoData();
    }
    
    private void initializeDemoData() {
        // Check if data already exists
        if (userService.getAllUsers().isEmpty()) {
            createDemoData();
        }
    }
    
    private void createDemoData() {
        try {
            // Create Users
            User user1 = new User("John Doe", "john@example.com", "Customer");
            User user2 = new User("Jane Smith", "jane@example.com", "Customer");
            User user3 = new User("Admin User", "admin@example.com", "Admin");
            
            userService.createUser(user1);
            userService.createUser(user2);
            userService.createUser(user3);
            
            // Create Vendors
            Vendor vendor1 = new Vendor("TechCorp", "contact@techcorp.com");
            Vendor vendor2 = new Vendor("GadgetWorld", "info@gadgetworld.com");
            
            vendorService.createVendor(vendor1);
            vendorService.createVendor(vendor2);
            
            // Create Products
            Product product1 = new Product("Smartphone X", "Latest smartphone with advanced features", vendor1);
            Product product2 = new Product("Laptop Pro", "High-performance laptop for professionals", vendor1);
            Product product3 = new Product("Wireless Earbuds", "Noise-cancelling wireless earbuds", vendor2);
            
            productService.createProduct(product1);
            productService.createProduct(product2);
            productService.createProduct(product3);
            
            // Create Feedback
            Feedback feedback1 = new Feedback(5, "Excellent product! Fast delivery.", user1, product1);
            Feedback feedback2 = new Feedback(4, "Good quality but a bit expensive", user2, product1);
            Feedback feedback3 = new Feedback(3, "Average performance, could be better", user1, product2);
            
            feedbackService.createFeedback(feedback1);
            feedbackService.createFeedback(feedback2);
            feedbackService.createFeedback(feedback3);
            
            // Create Review Replies
            ReviewReply reply1 = new ReviewReply("Thank you for your positive feedback!", feedback1, vendor1);
            ReviewReply reply2 = new ReviewReply("We appreciate your feedback. We'll work on pricing.", feedback2, vendor1);
            
            reviewReplyService.createReply(reply1);
            reviewReplyService.createReply(reply2);
            
            System.out.println("Demo data initialized successfully!");
            
        } catch (Exception e) {
            System.out.println("Error initializing demo data: " + e.getMessage());
        }
    }
}