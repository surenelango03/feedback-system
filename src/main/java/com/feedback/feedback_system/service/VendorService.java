package com.feedback.feedback_system.service;

import com.feedback.feedback_system.model.Vendor;
import com.feedback.feedback_system.repository.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VendorService {
    
    @Autowired
    private VendorRepository vendorRepository;
    
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }
    
    public Optional<Vendor> getVendorById(Long id) {
        return vendorRepository.findById(id);
    }
    
    public Vendor createVendor(Vendor vendor) {
        if (vendorRepository.existsByContactEmail(vendor.getContactEmail())) {
            throw new RuntimeException("Vendor with email " + vendor.getContactEmail() + " already exists");
        }
        return vendorRepository.save(vendor);
    }
    
    public Vendor updateVendor(Long id, Vendor vendorDetails) {
        Vendor vendor = vendorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + id));
        
        vendor.setName(vendorDetails.getName());
        vendor.setContactEmail(vendorDetails.getContactEmail());
        
        return vendorRepository.save(vendor);
    }
    
    public void deleteVendor(Long id) {
        Vendor vendor = vendorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Vendor not found with id: " + id));
        vendorRepository.delete(vendor);
    }
}