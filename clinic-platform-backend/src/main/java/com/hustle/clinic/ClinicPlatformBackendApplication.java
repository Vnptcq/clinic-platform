package com.hustle.clinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clinic Platform Backend Application
 * 
 * Main features:
 * - JWT Authentication & Authorization
 * - RBAC (Role-Based Access Control)
 * - Multi-clinic support
 * - Virtual threads enabled (Java 21)
 * - PostgreSQL as primary database
 * - Elasticsearch for search
 * - Flyway for database migration
 */
@SpringBootApplication
public class ClinicPlatformBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicPlatformBackendApplication.class, args);
	}

}
