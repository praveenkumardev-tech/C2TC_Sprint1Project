package com.tnsif.sprint1ptoject.controllers;

import com.tnsif.sprint1ptoject.dto.CustomerRequestDTO;
import com.tnsif.sprint1ptoject.dto.CustomerResponseDTO;
import com.tnsif.sprint1ptoject.entity.CustomerEntity.MembershipTier;
import com.tnsif.sprint1ptoject.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    // CREATE Operations
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(@Valid @RequestBody CustomerRequestDTO requestDTO) {
        CustomerResponseDTO responseDTO = customerService.createCustomer(requestDTO);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }
    
    // READ Operations
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long customerId) {
        CustomerResponseDTO responseDTO = customerService.getCustomerById(customerId);
        return ResponseEntity.ok(responseDTO);
    }
    
    @GetMapping("/email/{email}")
    public ResponseEntity<CustomerResponseDTO> getCustomerByEmail(@PathVariable String email) {
        CustomerResponseDTO responseDTO = customerService.getCustomerByEmail(email);
        return ResponseEntity.ok(responseDTO);
    }
    
    @GetMapping("/phone/{phoneNumber}")
    public ResponseEntity<CustomerResponseDTO> getCustomerByPhoneNumber(@PathVariable String phoneNumber) {
        CustomerResponseDTO responseDTO = customerService.getCustomerByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(responseDTO);
    }
    
    @GetMapping
    public ResponseEntity<?> getAllCustomers(
            @RequestParam(defaultValue = "false") boolean paginated,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "customerId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        if (paginated) {
            Page<CustomerResponseDTO> customerPage = customerService.getAllCustomers(page, size, sortBy, sortDirection);
            return ResponseEntity.ok(customerPage);
        } else {
            List<CustomerResponseDTO> customers = customerService.getAllCustomers();
            return ResponseEntity.ok(customers);
        }
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<CustomerResponseDTO>> getActiveCustomers() {
        List<CustomerResponseDTO> customers = customerService.getActiveCustomers();
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/inactive")
    public ResponseEntity<List<CustomerResponseDTO>> getInactiveCustomers() {
        List<CustomerResponseDTO> customers = customerService.getInactiveCustomers();
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/membership-tier/{tier}")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomersByMembershipTier(@PathVariable MembershipTier tier) {
        List<CustomerResponseDTO> customers = customerService.getCustomersByMembershipTier(tier);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/city/{city}")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomersByCity(@PathVariable String city) {
        List<CustomerResponseDTO> customers = customerService.getCustomersByCity(city);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/search/name/{name}")
    public ResponseEntity<List<CustomerResponseDTO>> searchCustomersByName(@PathVariable String name) {
        List<CustomerResponseDTO> customers = customerService.searchCustomersByName(name);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<CustomerResponseDTO>> searchCustomers(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) MembershipTier membershipTier,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<CustomerResponseDTO> customers = customerService.searchCustomers(
                firstName, lastName, email, city, state, membershipTier, isActive, page, size);
        return ResponseEntity.ok(customers);
    }
    
    @GetMapping("/top-customers")
    public ResponseEntity<Page<CustomerResponseDTO>> getTopCustomersByLoyaltyPoints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<CustomerResponseDTO> topCustomers = customerService.getTopCustomersByLoyaltyPoints(page, size);
        return ResponseEntity.ok(topCustomers);
    }
    
    // UPDATE Operations
    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerRequestDTO requestDTO) {
        
        CustomerResponseDTO responseDTO = customerService.updateCustomer(customerId, requestDTO);
        return ResponseEntity.ok(responseDTO);
    }
    
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<CustomerResponseDTO> updateCustomerStatus(
            @PathVariable Long customerId,
            @RequestParam Boolean isActive) {
        
        CustomerResponseDTO responseDTO = customerService.updateCustomerStatus(customerId, isActive);
        return ResponseEntity.ok(responseDTO);
    }
    
    @PatchMapping("/{customerId}/loyalty-points")
    public ResponseEntity<CustomerResponseDTO> updateLoyaltyPoints(
            @PathVariable Long customerId,
            @RequestParam Integer points) {
        
        CustomerResponseDTO responseDTO = customerService.updateLoyaltyPoints(customerId, points);
        return ResponseEntity.ok(responseDTO);
    }
    
    @PatchMapping("/{customerId}/membership-tier")
    public ResponseEntity<CustomerResponseDTO> updateMembershipTier(
            @PathVariable Long customerId,
            @RequestParam MembershipTier tier) {
        
        CustomerResponseDTO responseDTO = customerService.updateMembershipTier(customerId, tier);
        return ResponseEntity.ok(responseDTO);
    }
    
    @PatchMapping("/{customerId}/activate")
    public ResponseEntity<Map<String, String>> activateCustomer(@PathVariable Long customerId) {
        customerService.activateCustomer(customerId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Customer activated successfully");
        response.put("customerId", customerId.toString());
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{customerId}/deactivate")
    public ResponseEntity<Map<String, String>> deactivateCustomer(@PathVariable Long customerId) {
        customerService.deactivateCustomer(customerId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Customer deactivated successfully");
        response.put("customerId", customerId.toString());
        return ResponseEntity.ok(response);
    }
    
    // DELETE Operations
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable Long customerId) {
        customerService.deleteCustomer(customerId);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Customer deleted successfully");
        response.put("customerId", customerId.toString());
        return ResponseEntity.ok(response);
    }
    
    // Analytics and Statistics Endpoints
    @GetMapping("/statistics/counts")
    public ResponseEntity<Map<String, Long>> getCustomerCounts() {
        Map<String, Long> counts = new HashMap<>();
        counts.put("total", customerService.getTotalCustomerCount());
        counts.put("active", customerService.getActiveCustomerCount());
        counts.put("inactive", customerService.getInactiveCustomerCount());
        return ResponseEntity.ok(counts);
    }
    
    @GetMapping("/statistics/membership-tiers")
    public ResponseEntity<Map<String, Long>> getMembershipTierCounts() {
        Map<String, Long> tierCounts = new HashMap<>();
        for (MembershipTier tier : MembershipTier.values()) {
            tierCounts.put(tier.name(), customerService.getCustomerCountByTier(tier));
        }
        return ResponseEntity.ok(tierCounts);
    }
    
    @GetMapping("/statistics/summary")
    public ResponseEntity<Map<String, Object>> getCustomerStatisticsSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // Customer counts
        Map<String, Long> counts = new HashMap<>();
        counts.put("total", customerService.getTotalCustomerCount());
        counts.put("active", customerService.getActiveCustomerCount());
        counts.put("inactive", customerService.getInactiveCustomerCount());
        summary.put("counts", counts);
        
        // Membership tier distribution
        Map<String, Long> tierCounts = new HashMap<>();
        for (MembershipTier tier : MembershipTier.values()) {
            tierCounts.put(tier.name(), customerService.getCustomerCountByTier(tier));
        }
        summary.put("membershipTierDistribution", tierCounts);
        
        return ResponseEntity.ok(summary);
    }
    
    // Health Check Endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Customer Service");
        health.put("version", "1.0.0");
        return ResponseEntity.ok(health);
    }
    
    // Utility Endpoints
    @GetMapping("/membership-tiers")
    public ResponseEntity<MembershipTier[]> getMembershipTiers() {
        return ResponseEntity.ok(MembershipTier.values());
    }
    
    @PostMapping("/bulk-create")
    public ResponseEntity<Map<String, Object>> createCustomersInBulk(@Valid @RequestBody List<CustomerRequestDTO> customers) {
        Map<String, Object> response = new HashMap<>();
        List<CustomerResponseDTO> createdCustomers = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < customers.size(); i++) {
            try {
                CustomerResponseDTO created = customerService.createCustomer(customers.get(i));
                createdCustomers.add(created);
            } catch (Exception e) {
                errors.add("Customer " + (i + 1) + ": " + e.getMessage());
            }
        }
        
        response.put("successCount", createdCustomers.size());
        response.put("errorCount", errors.size());
        response.put("createdCustomers", createdCustomers);
        response.put("errors", errors);
        
        return ResponseEntity.status(errors.isEmpty() ? HttpStatus.CREATED : HttpStatus.PARTIAL_CONTENT)
                .body(response);
    }
}
