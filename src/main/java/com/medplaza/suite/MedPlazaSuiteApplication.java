package com.medplaza.suite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MedPlazaSuiteApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MedPlazaSuiteApplication.class, args);
        System.out.println("=== MedPlaza Suite Application Started ===");
        System.out.println("=== Server running on: http://localhost:8080 ===");
    }
    
}