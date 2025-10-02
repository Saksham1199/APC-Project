package com.example.expense_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExpenseServiceApplication {
    public static void main(String[] args) {
        System.out.println("💰 Starting Expense Service...");
        SpringApplication.run(ExpenseServiceApplication.class, args);
        System.out.println("✅ Expense Service started on port 8083");
    }
}