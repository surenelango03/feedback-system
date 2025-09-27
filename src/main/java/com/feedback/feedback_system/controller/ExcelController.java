package com.feedback.feedback_system.controller;

import com.feedback.feedback_system.service.ExcelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;

@Controller
public class ExcelController {
    
    @Autowired
    private ExcelService excelService;
    
    @GetMapping("/export")
    public ResponseEntity<InputStreamResource> exportToExcel() {
        try {
            ByteArrayInputStream in = excelService.exportToExcel();
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=feedback_data.xlsx");
            
            return ResponseEntity
                    .ok()
                    .headers(headers)
                    .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                    .body(new InputStreamResource(in));
        } catch (Exception e) {
            throw new RuntimeException("Error exporting data to Excel: " + e.getMessage());
        }
    }
    
    @PostMapping("/import")
    public String importFromExcel(@RequestParam("file") MultipartFile file, 
                                 RedirectAttributes redirectAttributes) {
        try {
            excelService.importFromExcel(file);
            redirectAttributes.addFlashAttribute("message", "Excel file imported successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error importing Excel file: " + e.getMessage());
        }
        return "redirect:/";
    }
}