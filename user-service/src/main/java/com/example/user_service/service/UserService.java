package com.example.user_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.user_service.dao.UserDAO;
import com.example.user_service.model.User;

@Service
public class UserService {

    @Autowired
    private UserDAO userDAO;

    public User createUser(User user) {
        // Validate input
        if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("User name is required");
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty() || !user.getEmail().contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        
        // Check if email already exists
        User existingUser = userDAO.getUserByEmail(user.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        return userDAO.createUser(user);
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }

    public User updateUser(int userId, User user) {
        // Validate input
        if (user == null || user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("User name is required");
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty() || !user.getEmail().contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        
        // Check if user exists
        User existingUser = userDAO.getUserById(userId);
        if (existingUser == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // Check if email is already taken by another user
        if (userDAO.emailExists(user.getEmail(), userId)) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Set the ID and update
        user.setUserId(userId);
        return userDAO.updateUser(user);
    }

    public boolean deleteUser(int userId) {
        // Check if user exists
        User existingUser = userDAO.getUserById(userId);
        if (existingUser == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        return userDAO.deleteUser(userId);
    }

    public User getUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        return userDAO.getUserByEmail(email);
    }
}