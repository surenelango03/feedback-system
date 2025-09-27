package com.feedback.feedback_system.service;

import com.feedback.feedback_system.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
//import java.io.InputStream;
import java.util.Iterator;
import java.util.List;

@Service
public class ExcelService {
    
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
    
    public void importFromExcel(MultipartFile file) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        
        // Import Users
        importUsers(workbook.getSheet("Users"));
        
        // Import Vendors
        importVendors(workbook.getSheet("Vendors"));
        
        // Import Products
        importProducts(workbook.getSheet("Products"));
        
        // Import Feedback
        importFeedback(workbook.getSheet("Feedback"));
        
        // Import Review Replies
        importReviewReplies(workbook.getSheet("ReviewReplies"));
        
        workbook.close();
    }
    
    private void importUsers(Sheet sheet) {
        if (sheet == null) return;
        
        Iterator<Row> rows = sheet.iterator();
        // Skip header row
        if (rows.hasNext()) rows.next();
        
        while (rows.hasNext()) {
            Row row = rows.next();
            User user = new User();
            user.setName(getStringValue(row.getCell(0)));
            user.setEmail(getStringValue(row.getCell(1)));
            user.setRole(getStringValue(row.getCell(2)));
            
            try {
                userService.createUser(user);
            } catch (Exception e) {
                System.err.println("Error importing user: " + e.getMessage());
            }
        }
    }
    
    private void importVendors(Sheet sheet) {
        if (sheet == null) return;
        
        Iterator<Row> rows = sheet.iterator();
        if (rows.hasNext()) rows.next();
        
        while (rows.hasNext()) {
            Row row = rows.next();
            Vendor vendor = new Vendor();
            vendor.setName(getStringValue(row.getCell(0)));
            vendor.setContactEmail(getStringValue(row.getCell(1)));
            
            try {
                vendorService.createVendor(vendor);
            } catch (Exception e) {
                System.err.println("Error importing vendor: " + e.getMessage());
            }
        }
    }
    
    private void importProducts(Sheet sheet) {
        if (sheet == null) return;
        
        Iterator<Row> rows = sheet.iterator();
        if (rows.hasNext()) rows.next();
        
        while (rows.hasNext()) {
            Row row = rows.next();
            Product product = new Product();
            product.setName(getStringValue(row.getCell(0)));
            product.setDescription(getStringValue(row.getCell(1)));
            
            // Get vendor by ID
            Long vendorId = getLongValue(row.getCell(2));
            if (vendorId != null) {
                vendorService.getVendorById(vendorId).ifPresent(product::setVendor);
            }
            
            try {
                productService.createProduct(product);
            } catch (Exception e) {
                System.err.println("Error importing product: " + e.getMessage());
            }
        }
    }
    
    private void importFeedback(Sheet sheet) {
        if (sheet == null) return;
        
        Iterator<Row> rows = sheet.iterator();
        if (rows.hasNext()) rows.next();
        
        while (rows.hasNext()) {
            Row row = rows.next();
            Feedback feedback = new Feedback();
            feedback.setRating(getIntegerValue(row.getCell(0)));
            feedback.setComment(getStringValue(row.getCell(1)));
            
            Long userId = getLongValue(row.getCell(2));
            Long productId = getLongValue(row.getCell(3));
            
            if (userId != null) {
                userService.getUserById(userId).ifPresent(feedback::setUser);
            }
            if (productId != null) {
                productService.getProductById(productId).ifPresent(feedback::setProduct);
            }
            
            try {
                feedbackService.createFeedback(feedback);
            } catch (Exception e) {
                System.err.println("Error importing feedback: " + e.getMessage());
            }
        }
    }
    
    private void importReviewReplies(Sheet sheet) {
        if (sheet == null) return;
        
        Iterator<Row> rows = sheet.iterator();
        if (rows.hasNext()) rows.next();
        
        while (rows.hasNext()) {
            Row row = rows.next();
            ReviewReply reply = new ReviewReply();
            reply.setReplyText(getStringValue(row.getCell(0)));
            
            Long feedbackId = getLongValue(row.getCell(1));
            Long vendorId = getLongValue(row.getCell(2));
            
            if (feedbackId != null) {
                feedbackService.getFeedbackById(feedbackId).ifPresent(reply::setFeedback);
            }
            if (vendorId != null) {
                vendorService.getVendorById(vendorId).ifPresent(reply::setVendor);
            }
            
            try {
                reviewReplyService.createReply(reply);
            } catch (Exception e) {
                System.err.println("Error importing review reply: " + e.getMessage());
            }
        }
    }
    
    public ByteArrayInputStream exportToExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        
        // Create sheets and export data
        exportUsers(workbook);
        exportVendors(workbook);
        exportProducts(workbook);
        exportFeedback(workbook);
        exportReviewReplies(workbook);
        
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        
        return new ByteArrayInputStream(out.toByteArray());
    }
    
    private void exportUsers(Workbook workbook) {
        Sheet sheet = workbook.createSheet("Users");
        createUserHeader(sheet);
        
        List<User> users = userService.getAllUsers();
        int rowNum = 1;
        for (User user : users) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(user.getName());
            row.createCell(1).setCellValue(user.getEmail());
            row.createCell(2).setCellValue(user.getRole());
        }
    }
    
    private void createUserHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Name");
        header.createCell(1).setCellValue("Email");
        header.createCell(2).setCellValue("Role");
    }
    
    private void exportVendors(Workbook workbook) {
        Sheet sheet = workbook.createSheet("Vendors");
        createVendorHeader(sheet);
        
        List<Vendor> vendors = vendorService.getAllVendors();
        int rowNum = 1;
        for (Vendor vendor : vendors) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(vendor.getName());
            row.createCell(1).setCellValue(vendor.getContactEmail());
        }
    }
    
    private void createVendorHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Name");
        header.createCell(1).setCellValue("Contact Email");
    }
    
    private void exportProducts(Workbook workbook) {
        Sheet sheet = workbook.createSheet("Products");
        createProductHeader(sheet);
        
        List<Product> products = productService.getAllProducts();
        int rowNum = 1;
        for (Product product : products) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(product.getName());
            row.createCell(1).setCellValue(product.getDescription());
            row.createCell(2).setCellValue(product.getVendor().getId());
        }
    }
    
    private void createProductHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Name");
        header.createCell(1).setCellValue("Description");
        header.createCell(2).setCellValue("Vendor ID");
    }
    
    private void exportFeedback(Workbook workbook) {
        Sheet sheet = workbook.createSheet("Feedback");
        createFeedbackHeader(sheet);
        
        List<Feedback> feedbacks = feedbackService.getAllFeedback();
        int rowNum = 1;
        for (Feedback feedback : feedbacks) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(feedback.getRating());
            row.createCell(1).setCellValue(feedback.getComment());
            row.createCell(2).setCellValue(feedback.getUser().getId());
            row.createCell(3).setCellValue(feedback.getProduct().getId());
        }
    }
    
    private void createFeedbackHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Rating");
        header.createCell(1).setCellValue("Comment");
        header.createCell(2).setCellValue("User ID");
        header.createCell(3).setCellValue("Product ID");
    }
    
    private void exportReviewReplies(Workbook workbook) {
        Sheet sheet = workbook.createSheet("ReviewReplies");
        createReviewReplyHeader(sheet);
        
        List<ReviewReply> replies = reviewReplyService.getAllReplies();
        int rowNum = 1;
        for (ReviewReply reply : replies) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(reply.getReplyText());
            row.createCell(1).setCellValue(reply.getFeedback().getId());
            row.createCell(2).setCellValue(reply.getVendor().getId());
        }
    }
    
    private void createReviewReplyHeader(Sheet sheet) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Reply Text");
        header.createCell(1).setCellValue("Feedback ID");
        header.createCell(2).setCellValue("Vendor ID");
    }
    
    // Helper methods
    private String getStringValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((int) cell.getNumericCellValue());
            default: return "";
        }
    }
    
    private Integer getIntegerValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC: return (int) cell.getNumericCellValue();
            case STRING: 
                try {
                    return Integer.parseInt(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            default: return null;
        }
    }
    
    private Long getLongValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case NUMERIC: return (long) cell.getNumericCellValue();
            case STRING: 
                try {
                    return Long.parseLong(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            default: return null;
        }
    }
}