package com.complaintapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point. Run with `mvn spring-boot:run` or
 * `java -jar target/online-complaint-management-system-1.0.0.jar`.
 *
 * Component scanning covers this whole com.complaintapp package tree, so
 * every @RestController, @Service, and @Repository under it is picked up
 * automatically.
 */
@SpringBootApplication
public class ComplaintManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(ComplaintManagementApplication.class, args);
    }
}
