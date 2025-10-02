package com.example.console;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.example.console.menu.ConsoleMenu;

@SpringBootApplication
public class ConsoleClientApplication {
    public static void main(String[] args) {
        System.out.println("📱 Starting Console Client...");
        
        // Start Spring Boot context but don't run as web server
        System.setProperty("spring.main.web-application-type", "none");
        SpringApplication.run(ConsoleClientApplication.class, args);
        
        // Start console menu
        ConsoleMenu menu = new ConsoleMenu();
        menu.start();
    }
}