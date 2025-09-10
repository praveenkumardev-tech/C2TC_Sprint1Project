package com.tnsif.sprint1ptoject.repository;

import com.tnsif.sprint1ptoject.entity.CustomerEntity;
import com.tnsif.sprint1ptoject.entity.CustomerEntity.MembershipTier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    
    // Find by email
    Optional<CustomerEntity> findByEmail(String email);
    
    // Find by phone number
    Optional<CustomerEntity> findByPhoneNumber(String phoneNumber);
    
    // Find active customers
    List<CustomerEntity> findByIsActiveTrue();
    
    // Find inactive customers
    List<CustomerEntity> findByIsActiveFalse();
    
    // Find by membership tier
    List<CustomerEntity> findByMembershipTier(MembershipTier membershipTier);
    
    // Find by membership tier with pagination
    Page<CustomerEntity> findByMembershipTier(MembershipTier membershipTier, Pageable pageable);
    
    // Find customers by city
    List<CustomerEntity> findByCity(String city);
    
    // Find customers by state
    List<CustomerEntity> findByState(String state);
    
    // Find customers by country
    List<CustomerEntity> findByCountry(String country);
    
    // Find customers by name (first name or last name containing the search term)
    @Query("SELECT c FROM CustomerEntity c WHERE " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<CustomerEntity> findByNameContaining(@Param("name") String name);
    
    // Find customers by loyalty points range
    @Query("SELECT c FROM CustomerEntity c WHERE c.loyaltyPoints >= :minPoints AND c.loyaltyPoints <= :maxPoints")
    List<CustomerEntity> findByLoyaltyPointsRange(@Param("minPoints") Integer minPoints, 
                                                   @Param("maxPoints") Integer maxPoints);
    
    // Find customers with minimum loyalty points
    List<CustomerEntity> findByLoyaltyPointsGreaterThanEqual(Integer minPoints);
    
    // Find customers created between dates
    @Query("SELECT c FROM CustomerEntity c WHERE c.createdAt >= :startDate AND c.createdAt <= :endDate")
    List<CustomerEntity> findByCreatedAtBetween(@Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate);
    
    // Find customers by age range (calculated from date of birth)
    @Query("SELECT c FROM CustomerEntity c WHERE " +
           "YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) >= :minAge AND " +
           "YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) <= :maxAge")
    List<CustomerEntity> findByAgeRange(@Param("minAge") Integer minAge, 
                                        @Param("maxAge") Integer maxAge);
    
    // Count customers by membership tier
    @Query("SELECT COUNT(c) FROM CustomerEntity c WHERE c.membershipTier = :tier")
    Long countByMembershipTier(@Param("tier") MembershipTier tier);
    
    // Count active customers
    Long countByIsActiveTrue();
    
    // Count inactive customers
    Long countByIsActiveFalse();
    
    // Find top customers by loyalty points
    @Query("SELECT c FROM CustomerEntity c WHERE c.isActive = true ORDER BY c.loyaltyPoints DESC")
    Page<CustomerEntity> findTopCustomersByLoyaltyPoints(Pageable pageable);
    
    // Check if email exists
    boolean existsByEmail(String email);
    
    // Check if phone number exists
    boolean existsByPhoneNumber(String phoneNumber);
    
    // Update customer status
    @Query("UPDATE CustomerEntity c SET c.isActive = :status, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    void updateCustomerStatus(@Param("customerId") Long customerId, @Param("status") Boolean status);
    
    // Update loyalty points
    @Query("UPDATE CustomerEntity c SET c.loyaltyPoints = c.loyaltyPoints + :points, c.updatedAt = CURRENT_TIMESTAMP WHERE c.customerId = :customerId")
    void updateLoyaltyPoints(@Param("customerId") Long customerId, @Param("points") Integer points);
    
    // Advanced search with multiple criteria
    @Query("SELECT c FROM CustomerEntity c WHERE " +
           "(:firstName IS NULL OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :firstName, '%'))) AND " +
           "(:lastName IS NULL OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))) AND " +
           "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:city IS NULL OR LOWER(c.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:state IS NULL OR LOWER(c.state) LIKE LOWER(CONCAT('%', :state, '%'))) AND " +
           "(:membershipTier IS NULL OR c.membershipTier = :membershipTier) AND " +
           "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<CustomerEntity> searchCustomers(@Param("firstName") String firstName,
                                        @Param("lastName") String lastName,
                                        @Param("email") String email,
                                        @Param("city") String city,
                                        @Param("state") String state,
                                        @Param("membershipTier") MembershipTier membershipTier,
                                        @Param("isActive") Boolean isActive,
                                        Pageable pageable);
    
    // Get customer statistics
    @Query("SELECT " +
           "COUNT(c) as totalCustomers, " +
           "COUNT(CASE WHEN c.isActive = true THEN 1 END) as activeCustomers, " +
           "COUNT(CASE WHEN c.isActive = false THEN 1 END) as inactiveCustomers, " +
           "AVG(c.loyaltyPoints) as avgLoyaltyPoints, " +
           "MAX(c.loyaltyPoints) as maxLoyaltyPoints " +
           "FROM CustomerEntity c")
    Object[] getCustomerStatistics();
}
