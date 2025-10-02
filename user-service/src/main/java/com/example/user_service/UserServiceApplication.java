package com.example.user_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserServiceApplication {
    public static void main(String[] args) {
        System.out.println("👥 Starting User Service...");
        SpringApplication.run(UserServiceApplication.class, args);
        System.out.println("✅ User Service started on port 8081");
    }
}