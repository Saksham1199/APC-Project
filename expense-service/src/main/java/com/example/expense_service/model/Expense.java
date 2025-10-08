package com.example.expense_service.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Expense {
    private int expenseId;
    private int groupId;
    private int paidBy;
    private BigDecimal amount;
    private String description;
    private Timestamp date;
    
    // Additional fields for display purposes
    private String paidByName;
    private String groupName;

    public Expense() {}

    public Expense(int groupId, int paidBy, BigDecimal amount, String description) {
        this.groupId = groupId;
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
    }

    public Expense(int expenseId, int groupId, int paidBy, BigDecimal amount, 
                   String description, Timestamp date) {
        this.expenseId = expenseId;
        this.groupId = groupId;
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    // Getters and Setters
    public int getExpenseId() { return expenseId; }
    public void setExpenseId(int expenseId) { this.expenseId = expenseId; }
    
    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }
    
    public int getPaidBy() { return paidBy; }
    public void setPaidBy(int paidBy) { this.paidBy = paidBy; }
    
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Timestamp getDate() { return date; }
    public void setDate(Timestamp date) { this.date = date; }
    
    public String getPaidByName() { return paidByName; }
    public void setPaidByName(String paidByName) { this.paidByName = paidByName; }
    
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    // Ignore this method during JSON serialization/deserialization
    @JsonIgnore
    public String getFormattedDate() {
        if (date != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return formatter.format(date);
        }
        return "N/A";
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Expense{ID=%d, amount=%.2f, description='%s'", 
                expenseId, amount, description));
        
        if (paidByName != null) {
            sb.append(String.format(", paidBy='%s'", paidByName));
        } else {
            sb.append(String.format(", paidBy=%d", paidBy));
        }
        
        if (date != null) {
            sb.append(String.format(", date='%s'", getFormattedDate()));
        }
        
        sb.append("}");
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Expense expense = (Expense) obj;
        return expenseId == expense.expenseId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(expenseId);
    }
}
