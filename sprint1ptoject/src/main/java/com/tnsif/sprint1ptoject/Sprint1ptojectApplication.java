package com.tnsif.sprint1ptoject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Shopping Mall Customer Service Application
 * 
 * This Spring Boot application provides a comprehensive customer management system
 * for shopping malls with features including:
 * - Customer registration and management
 * - Loyalty points tracking
 * - Membership tier management
 * - Customer search and analytics
 * - PostgreSQL database integration
 * 
 * @author TNS Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.tnsif.sprint1ptoject.repository")
@EnableTransactionManagement
public class Sprint1ptojectApplication {

	public static void main(String[] args) {
		System.out.println("Starting Shopping Mall Customer Service...");
		SpringApplication.run(Sprint1ptojectApplication.class, args);
		System.out.println("Shopping Mall Customer Service started successfully!");
		System.out.println("API Documentation available at: http://localhost:8080/api/v1/customers/health");
	}
}
