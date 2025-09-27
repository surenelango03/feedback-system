package com.feedback.feedback_system.controller;

import com.feedback.feedback_system.model.*;
import com.feedback.feedback_system.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

//import java.util.List;

@Controller
@RequestMapping("/")
public class MainController {
    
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
    
    @GetMapping
    public String home(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("feedbacks", feedbackService.getAllFeedback());
        return "index";
    }
    
    // User Management
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "users/list";
    }
    
    @GetMapping("/users/new")
    public String showUserForm(Model model) {
        model.addAttribute("user", new User());
        return "users/form";
    }
    
    @PostMapping("/users")
    public String createUser(@ModelAttribute User user) {
        userService.createUser(user);
        return "redirect:/users";
    }
    
    // Vendor Management
    @GetMapping("/vendors")
    public String listVendors(Model model) {
        model.addAttribute("vendors", vendorService.getAllVendors());
        return "vendors/list";
    }
    
    @GetMapping("/vendors/new")
    public String showVendorForm(Model model) {
        model.addAttribute("vendor", new Vendor());
        return "vendors/form";
    }
    
    @PostMapping("/vendors")
    public String createVendor(@ModelAttribute Vendor vendor) {
        vendorService.createVendor(vendor);
        return "redirect:/vendors";
    }
    
    // Product Management
    @GetMapping("/products")
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "products/list";
    }
    
    @GetMapping("/products/new")
    public String showProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("vendors", vendorService.getAllVendors());
        return "products/form";
    }
    
    @PostMapping("/products")
    public String createProduct(@ModelAttribute Product product) {
        productService.createProduct(product);
        return "redirect:/products";
    }
    
    // Feedback Management
    @GetMapping("/feedback")
    public String listFeedback(Model model) {
        model.addAttribute("feedbacks", feedbackService.getAllFeedback());
        return "feedback/list";
    }
    
    @GetMapping("/feedback/new")
    public String showFeedbackForm(Model model) {
        model.addAttribute("feedback", new Feedback());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("products", productService.getAllProducts());
        return "feedback/form";
    }
    
    @PostMapping("/feedback")
    public String createFeedback(@ModelAttribute Feedback feedback) {
        feedbackService.createFeedback(feedback);
        return "redirect:/feedback";
    }
    
    // Review Reply Management
    @GetMapping("/replies")
    public String listReplies(Model model) {
        model.addAttribute("replies", reviewReplyService.getAllReplies());
        return "replies/list";
    }
    
    @GetMapping("/replies/new")
    public String showReplyForm(Model model) {
        model.addAttribute("reply", new ReviewReply());
        model.addAttribute("feedbacks", feedbackService.getAllFeedback());
        model.addAttribute("vendors", vendorService.getAllVendors());
        return "replies/form";
    }
    
    @PostMapping("/replies")
    public String createReply(@ModelAttribute ReviewReply reply) {
        reviewReplyService.createReply(reply);
        return "redirect:/replies";
    }
}