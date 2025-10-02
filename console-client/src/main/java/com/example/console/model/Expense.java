package com.example.console.model;

import java.math.BigDecimal;

public class Expense {
    private int expenseId;
    private int groupId;
    private int paidBy;
    private BigDecimal amount;
    private String description;
    private String date;
    private String paidByName;
    private String groupName;

    public Expense() {}

    public Expense(int groupId, int paidBy, BigDecimal amount, String description) {
        this.groupId = groupId;
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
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
    
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    
    public String getPaidByName() { return paidByName; }
    public void setPaidByName(String paidByName) { this.paidByName = paidByName; }
    
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    @Override
    public String toString() {
        return String.format("ID: %d, Amount: $%.2f, Description: %s, Paid by: %s, Date: %s", 
                expenseId, amount, description, 
                paidByName != null ? paidByName : "ID " + paidBy, date);
    }
}