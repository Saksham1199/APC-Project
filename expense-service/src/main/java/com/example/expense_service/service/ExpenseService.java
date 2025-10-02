package com.example.expense_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.expense_service.dao.ExpenseDAO;
import com.example.expense_service.model.Expense;
import com.example.expense_service.model.User;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseDAO expenseDAO;

    public Expense addExpense(Expense expense) {
        // Validate input
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        
        // Check if group exists
        if (!expenseDAO.groupExists(expense.getGroupId())) {
            throw new IllegalArgumentException("Group not found with ID: " + expense.getGroupId());
        }
        
        // Check if user exists
        if (!expenseDAO.userExists(expense.getPaidBy())) {
            throw new IllegalArgumentException("User not found with ID: " + expense.getPaidBy());
        }
        
        // Check if user is a member of the group
        if (!expenseDAO.isUserInGroup(expense.getGroupId(), expense.getPaidBy())) {
            throw new IllegalArgumentException("User is not a member of this group");
        }
        
        return expenseDAO.addExpense(expense);
    }

    public List<Expense> getExpensesByGroup(int groupId) {
        if (!expenseDAO.groupExists(groupId)) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        return expenseDAO.getExpensesByGroup(groupId);
    }

    public Expense getExpenseById(int expenseId) {
        return expenseDAO.getExpenseById(expenseId);
    }

    public Expense updateExpense(int expenseId, Expense expense) {
        // Validate input
        if (expense == null) {
            throw new IllegalArgumentException("Expense cannot be null");
        }
        
        if (expense.getAmount() == null || expense.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        
        if (expense.getDescription() == null || expense.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }
        
        // Check if expense exists
        Expense existingExpense = expenseDAO.getExpenseById(expenseId);
        if (existingExpense == null) {
            throw new IllegalArgumentException("Expense not found with ID: " + expenseId);
        }
        
        // Check if group exists
        if (!expenseDAO.groupExists(expense.getGroupId())) {
            throw new IllegalArgumentException("Group not found with ID: " + expense.getGroupId());
        }
        
        // Check if user exists
        if (!expenseDAO.userExists(expense.getPaidBy())) {
            throw new IllegalArgumentException("User not found with ID: " + expense.getPaidBy());
        }
        
        // Check if user is a member of the group
        if (!expenseDAO.isUserInGroup(expense.getGroupId(), expense.getPaidBy())) {
            throw new IllegalArgumentException("User is not a member of this group");
        }
        
        // Set the ID and update
        expense.setExpenseId(expenseId);
        return expenseDAO.updateExpense(expense);
    }

    public boolean deleteExpense(int expenseId) {
        Expense expense = expenseDAO.getExpenseById(expenseId);
        if (expense == null) {
            throw new IllegalArgumentException("Expense not found with ID: " + expenseId);
        }
        return expenseDAO.deleteExpense(expenseId);
    }

    public BigDecimal getTotalExpenseByGroup(int groupId) {
        if (!expenseDAO.groupExists(groupId)) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        return expenseDAO.getTotalExpenseByGroup(groupId);
    }

    public BalanceCalculationResult calculateBalances(int groupId) {
        // Check if group exists
        if (!expenseDAO.groupExists(groupId)) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        
        // Get all members of the group
        List<User> members = expenseDAO.getGroupMembers(groupId);
        if (members.isEmpty()) {
            throw new IllegalArgumentException("Group has no members. Add members to calculate balances.");
        }
        
        // Get all expenses for the group
        List<Expense> expenses = expenseDAO.getExpensesByGroup(groupId);
        if (expenses.isEmpty()) {
            throw new IllegalArgumentException("No expenses found for this group.");
        }
        
        // Calculate total group expense
        BigDecimal totalExpense = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            totalExpense = totalExpense.add(expense.getAmount());
        }
        
        // Calculate fair share per person
        BigDecimal fairShare = totalExpense.divide(new BigDecimal(members.size()), 2, RoundingMode.HALF_UP);
        
        // Calculate balance for each member
        Map<User, BigDecimal> balances = new HashMap<>();
        Map<User, BigDecimal> totalPaid = new HashMap<>();
        
        // Initialize maps
        for (User member : members) {
            balances.put(member, BigDecimal.ZERO);
            totalPaid.put(member, BigDecimal.ZERO);
        }
        
        // Calculate total paid by each member
        for (Expense expense : expenses) {
            User payer = members.stream()
                    .filter(u -> u.getUserId() == expense.getPaidBy())
                    .findFirst()
                    .orElse(null);
            
            if (payer != null) {
                totalPaid.put(payer, totalPaid.get(payer).add(expense.getAmount()));
            }
        }
        
        // Calculate balances (totalPaid - fairShare)
        List<User> creditors = new ArrayList<>();
        List<User> debtors = new ArrayList<>();
        
        for (User member : members) {
            BigDecimal balance = totalPaid.get(member).subtract(fairShare);
            balances.put(member, balance);
            
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(member);
            } else if (balance.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(member);
            }
        }
        
        // Calculate optimized settlements
        List<Settlement> settlements = calculateOptimizedSettlements(creditors, debtors, balances);
        
        String groupName = expenseDAO.getGroupName(groupId);
        return new BalanceCalculationResult(
            groupName,
            totalExpense,
            fairShare,
            members.size(),
            balances,
            totalPaid,
            settlements
        );
    }

    private List<Settlement> calculateOptimizedSettlements(List<User> creditors, List<User> debtors, 
                                                         Map<User, BigDecimal> balances) {
        List<Settlement> settlements = new ArrayList<>();
        
        if (creditors.isEmpty() || debtors.isEmpty()) {
            return settlements; // No settlements needed
        }
        
        // Create working copies of balances
        Map<User, BigDecimal> workingBalances = new HashMap<>();
        for (Map.Entry<User, BigDecimal> entry : balances.entrySet()) {
            workingBalances.put(entry.getKey(), entry.getValue());
        }
        
        // Sort creditors by balance (descending - largest credit first)
        creditors.sort((u1, u2) -> workingBalances.get(u2).compareTo(workingBalances.get(u1)));
        
        // Sort debtors by balance (ascending - largest debt first)
        debtors.sort((u1, u2) -> workingBalances.get(u1).compareTo(workingBalances.get(u2)));
        
        for (User debtor : debtors) {
            BigDecimal debtAmount = workingBalances.get(debtor).abs();
            
            while (debtAmount.compareTo(new BigDecimal("0.01")) > 0) {
                // Find a creditor who can receive payment
                User creditor = null;
                for (User c : creditors) {
                    if (workingBalances.get(c).compareTo(new BigDecimal("0.01")) > 0) {
                        creditor = c;
                        break;
                    }
                }
                
                if (creditor == null) break;
                
                BigDecimal creditAmount = workingBalances.get(creditor);
                BigDecimal paymentAmount = debtAmount.min(creditAmount);
                
                // Create settlement
                settlements.add(new Settlement(debtor, creditor, paymentAmount));
                
                // Update working balances
                workingBalances.put(debtor, workingBalances.get(debtor).add(paymentAmount));
                workingBalances.put(creditor, workingBalances.get(creditor).subtract(paymentAmount));
                
                debtAmount = debtAmount.subtract(paymentAmount);
            }
        }
        
        return settlements;
    }

    // Inner classes for balance calculation results
    public static class Settlement {
        private User from;
        private User to;
        private BigDecimal amount;
        
        public Settlement(User from, User to, BigDecimal amount) {
            this.from = from;
            this.to = to;
            this.amount = amount;
        }
        
        // Getters
        public User getFrom() { return from; }
        public User getTo() { return to; }
        public BigDecimal getAmount() { return amount; }
        
        // Setters
        public void setFrom(User from) { this.from = from; }
        public void setTo(User to) { this.to = to; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }
    
    public static class BalanceCalculationResult {
        private String groupName;
        private BigDecimal totalExpense;
        private BigDecimal fairSharePerPerson;
        private int memberCount;
        private Map<User, BigDecimal> balances;
        private Map<User, BigDecimal> totalPaid;
        private List<Settlement> settlements;
        
        public BalanceCalculationResult(String groupName, BigDecimal totalExpense, 
                                      BigDecimal fairSharePerPerson, int memberCount,
                                      Map<User, BigDecimal> balances, 
                                      Map<User, BigDecimal> totalPaid,
                                      List<Settlement> settlements) {
            this.groupName = groupName;
            this.totalExpense = totalExpense;
            this.fairSharePerPerson = fairSharePerPerson;
            this.memberCount = memberCount;
            this.balances = balances;
            this.totalPaid = totalPaid;
            this.settlements = settlements;
        }
        
        // Getters
        public String getGroupName() { return groupName; }
        public BigDecimal getTotalExpense() { return totalExpense; }
        public BigDecimal getFairSharePerPerson() { return fairSharePerPerson; }
        public int getMemberCount() { return memberCount; }
        public Map<User, BigDecimal> getBalances() { return balances; }
        public Map<User, BigDecimal> getTotalPaid() { return totalPaid; }
        public List<Settlement> getSettlements() { return settlements; }
    }
}