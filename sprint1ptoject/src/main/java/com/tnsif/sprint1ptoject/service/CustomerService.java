package com.tnsif.sprint1ptoject.service;

import com.tnsif.sprint1ptoject.dto.CustomerRequestDTO;
import com.tnsif.sprint1ptoject.dto.CustomerResponseDTO;
import com.tnsif.sprint1ptoject.entity.CustomerEntity;
import com.tnsif.sprint1ptoject.entity.CustomerEntity.MembershipTier;
import com.tnsif.sprint1ptoject.exception.CustomerAlreadyExistsException;
import com.tnsif.sprint1ptoject.exception.CustomerNotFoundException;
import com.tnsif.sprint1ptoject.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    // CREATE Operations
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {
        // Check if customer already exists with email
        if (customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new CustomerAlreadyExistsException("email", requestDTO.getEmail());
        }
        
        // Check if phone number already exists (if provided)
        if (requestDTO.getPhoneNumber() != null && 
            customerRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw new CustomerAlreadyExistsException("phone number", requestDTO.getPhoneNumber());
        }
        
        CustomerEntity entity = mapToEntity(requestDTO);
        
        // Set default values if not provided
        if (entity.getMembershipTier() == null) {
            entity.setMembershipTier(MembershipTier.BRONZE);
        }
        if (entity.getLoyaltyPoints() == null) {
            entity.setLoyaltyPoints(0);
        }
        if (entity.getIsActive() == null) {
            entity.setIsActive(true);
        }
        
        CustomerEntity savedEntity = customerRepository.save(entity);
        return mapToResponseDTO(savedEntity);
    }
    
    // READ Operations
    public CustomerResponseDTO getCustomerById(Long customerId) {
        CustomerEntity entity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        return mapToResponseDTO(entity);
    }
    
    public CustomerResponseDTO getCustomerByEmail(String email) {
        CustomerEntity entity = customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFoundException("email", email));
        return mapToResponseDTO(entity);
    }
    
    public CustomerResponseDTO getCustomerByPhoneNumber(String phoneNumber) {
        CustomerEntity entity = customerRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new CustomerNotFoundException("phone number", phoneNumber));
        return mapToResponseDTO(entity);
    }
    
    public List<CustomerResponseDTO> getAllCustomers() {
        List<CustomerEntity> entities = customerRepository.findAll();
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CustomerEntity> entityPage = customerRepository.findAll(pageable);
        
        return entityPage.map(this::mapToResponseDTO);
    }
    
    public List<CustomerResponseDTO> getActiveCustomers() {
        List<CustomerEntity> entities = customerRepository.findByIsActiveTrue();
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<CustomerResponseDTO> getInactiveCustomers() {
        List<CustomerEntity> entities = customerRepository.findByIsActiveFalse();
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<CustomerResponseDTO> getCustomersByMembershipTier(MembershipTier tier) {
        List<CustomerEntity> entities = customerRepository.findByMembershipTier(tier);
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<CustomerResponseDTO> getCustomersByCity(String city) {
        List<CustomerEntity> entities = customerRepository.findByCity(city);
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public List<CustomerResponseDTO> searchCustomersByName(String name) {
        List<CustomerEntity> entities = customerRepository.findByNameContaining(name);
        return entities.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }
    
    public Page<CustomerResponseDTO> searchCustomers(String firstName, String lastName, String email,
                                                   String city, String state, MembershipTier membershipTier,
                                                   Boolean isActive, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerEntity> entityPage = customerRepository.searchCustomers(
                firstName, lastName, email, city, state, membershipTier, isActive, pageable);
        
        return entityPage.map(this::mapToResponseDTO);
    }
    
    // UPDATE Operations
    public CustomerResponseDTO updateCustomer(Long customerId, CustomerRequestDTO requestDTO) {
        CustomerEntity existingEntity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        
        // Check if email is being changed and already exists
        if (!existingEntity.getEmail().equals(requestDTO.getEmail()) && 
            customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new CustomerAlreadyExistsException("email", requestDTO.getEmail());
        }
        
        // Check if phone number is being changed and already exists
        if (requestDTO.getPhoneNumber() != null && 
            !requestDTO.getPhoneNumber().equals(existingEntity.getPhoneNumber()) &&
            customerRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw new CustomerAlreadyExistsException("phone number", requestDTO.getPhoneNumber());
        }
        
        // Update entity fields
        updateEntityFromDTO(existingEntity, requestDTO);
        
        CustomerEntity savedEntity = customerRepository.save(existingEntity);
        return mapToResponseDTO(savedEntity);
    }
    
    public CustomerResponseDTO updateCustomerStatus(Long customerId, Boolean isActive) {
        CustomerEntity entity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        
        entity.setIsActive(isActive);
        CustomerEntity savedEntity = customerRepository.save(entity);
        return mapToResponseDTO(savedEntity);
    }
    
    public CustomerResponseDTO updateLoyaltyPoints(Long customerId, Integer points) {
        CustomerEntity entity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        
        int newPoints = entity.getLoyaltyPoints() + points;
        if (newPoints < 0) {
            throw new IllegalArgumentException("Loyalty points cannot be negative");
        }
        
        entity.setLoyaltyPoints(newPoints);
        
        // Auto-upgrade membership tier based on points
        updateMembershipTier(entity);
        
        CustomerEntity savedEntity = customerRepository.save(entity);
        return mapToResponseDTO(savedEntity);
    }
    
    public CustomerResponseDTO updateMembershipTier(Long customerId, MembershipTier tier) {
        CustomerEntity entity = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        
        entity.setMembershipTier(tier);
        CustomerEntity savedEntity = customerRepository.save(entity);
        return mapToResponseDTO(savedEntity);
    }
    
    // DELETE Operations
    public void deleteCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        customerRepository.deleteById(customerId);
    }
    
    public void deactivateCustomer(Long customerId) {
        updateCustomerStatus(customerId, false);
    }
    
    public void activateCustomer(Long customerId) {
        updateCustomerStatus(customerId, true);
    }
    
    // Analytics and Statistics
    public Long getTotalCustomerCount() {
        return customerRepository.count();
    }
    
    public Long getActiveCustomerCount() {
        return customerRepository.countByIsActiveTrue();
    }
    
    public Long getInactiveCustomerCount() {
        return customerRepository.countByIsActiveFalse();
    }
    
    public Long getCustomerCountByTier(MembershipTier tier) {
        return customerRepository.countByMembershipTier(tier);
    }
    
    public Page<CustomerResponseDTO> getTopCustomersByLoyaltyPoints(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<CustomerEntity> entityPage = customerRepository.findTopCustomersByLoyaltyPoints(pageable);
        return entityPage.map(this::mapToResponseDTO);
    }
    
    // Business Logic Helper Methods
    private void updateMembershipTier(CustomerEntity entity) {
        int points = entity.getLoyaltyPoints();
        MembershipTier newTier;
        
        if (points >= 10000) {
            newTier = MembershipTier.DIAMOND;
        } else if (points >= 5000) {
            newTier = MembershipTier.PLATINUM;
        } else if (points >= 2000) {
            newTier = MembershipTier.GOLD;
        } else if (points >= 500) {
            newTier = MembershipTier.SILVER;
        } else {
            newTier = MembershipTier.BRONZE;
        }
        
        entity.setMembershipTier(newTier);
    }
    
    // Mapping Methods
    private CustomerEntity mapToEntity(CustomerRequestDTO dto) {
        CustomerEntity entity = new CustomerEntity();
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setDateOfBirth(dto.getDateOfBirth());
        entity.setGender(dto.getGender());
        entity.setAddressLine1(dto.getAddressLine1());
        entity.setAddressLine2(dto.getAddressLine2());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setPostalCode(dto.getPostalCode());
        entity.setCountry(dto.getCountry());
        entity.setMembershipTier(dto.getMembershipTier());
        entity.setLoyaltyPoints(dto.getLoyaltyPoints());
        entity.setIsActive(dto.getIsActive());
        return entity;
    }
    
    private void updateEntityFromDTO(CustomerEntity entity, CustomerRequestDTO dto) {
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setDateOfBirth(dto.getDateOfBirth());
        entity.setGender(dto.getGender());
        entity.setAddressLine1(dto.getAddressLine1());
        entity.setAddressLine2(dto.getAddressLine2());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setPostalCode(dto.getPostalCode());
        entity.setCountry(dto.getCountry());
        
        if (dto.getMembershipTier() != null) {
            entity.setMembershipTier(dto.getMembershipTier());
        }
        if (dto.getLoyaltyPoints() != null) {
            entity.setLoyaltyPoints(dto.getLoyaltyPoints());
        }
        if (dto.getIsActive() != null) {
            entity.setIsActive(dto.getIsActive());
        }
    }
    
    private CustomerResponseDTO mapToResponseDTO(CustomerEntity entity) {
        CustomerResponseDTO dto = new CustomerResponseDTO();
        dto.setCustomerId(entity.getCustomerId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setDateOfBirth(entity.getDateOfBirth());
        dto.setGender(entity.getGender());
        dto.setAddressLine1(entity.getAddressLine1());
        dto.setAddressLine2(entity.getAddressLine2());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setPostalCode(entity.getPostalCode());
        dto.setCountry(entity.getCountry());
        dto.setMembershipTier(entity.getMembershipTier());
        dto.setLoyaltyPoints(entity.getLoyaltyPoints());
        dto.setIsActive(entity.getIsActive());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setFullName(entity.getFullName());
        dto.setFullAddress(entity.getFullAddress());
        return dto;
    }
}
