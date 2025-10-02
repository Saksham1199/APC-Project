package com.example.group_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GroupServiceApplication {
    public static void main(String[] args) {
        System.out.println("👥 Starting Group Service...");
        SpringApplication.run(GroupServiceApplication.class, args);
        System.out.println("✅ Group Service started on port 8082");
    }
}