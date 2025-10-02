package com.example.expense_service.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.expense_service.model.Expense;
import com.example.expense_service.service.ExpenseService;
import com.example.expense_service.service.ExpenseService.BalanceCalculationResult;

@RestController
@RequestMapping("/api/expenses")
@CrossOrigin(origins = "*")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createExpense(@RequestBody Expense expense) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Expense createdExpense = expenseService.addExpense(expense);
            response.put("success", true);
            response.put("message", "Expense created successfully");
            response.put("expense", createdExpense);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<Map<String, Object>> getExpense(@PathVariable int expenseId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Expense expense = expenseService.getExpenseById(expenseId);
            if (expense != null) {
                response.put("success", true);
                response.put("message", "Expense retrieved successfully");
                response.put("expense", expense);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Expense not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<Map<String, Object>> getExpensesByGroup(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Expense> expenses = expenseService.getExpensesByGroup(groupId);
            response.put("success", true);
            response.put("message", "Expenses retrieved successfully");
            response.put("expenses", expenses);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<Map<String, Object>> updateExpense(@PathVariable int expenseId, @RequestBody Expense expense) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Expense updatedExpense = expenseService.updateExpense(expenseId, expense);
            if (updatedExpense != null) {
                response.put("success", true);
                response.put("message", "Expense updated successfully");
                response.put("expense", updatedExpense);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to update expense");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Map<String, Object>> deleteExpense(@PathVariable int expenseId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean deleted = expenseService.deleteExpense(expenseId);
            if (deleted) {
                response.put("success", true);
                response.put("message", "Expense deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete expense");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/group/{groupId}/total")
    public ResponseEntity<Map<String, Object>> getTotalExpenseByGroup(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            BigDecimal totalExpense = expenseService.getTotalExpenseByGroup(groupId);
            response.put("success", true);
            response.put("message", "Total expense retrieved successfully");
            response.put("totalExpense", totalExpense);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

   @GetMapping("/group/{groupId}/balances")
public ResponseEntity<Map<String, Object>> calculateBalances(@PathVariable int groupId) {
    Map<String, Object> response = new HashMap<>();
    
    try {
        BalanceCalculationResult balanceResult = expenseService.calculateBalances(groupId);
        response.put("success", true);
        response.put("message", "Balances calculated successfully");
        response.put("balances", balanceResult);
        return ResponseEntity.ok(response);
    } catch (IllegalArgumentException e) {
        response.put("success", false);
        response.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    } catch (Exception e) {
        response.put("success", false);
        response.put("message", "Internal server error: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
}