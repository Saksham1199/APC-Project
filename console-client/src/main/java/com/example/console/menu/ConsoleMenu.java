package com.example.console.menu;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.example.console.client.ApiClient;
import com.example.console.model.Expense;
import com.example.console.model.Group;
import com.example.console.model.User;

public class ConsoleMenu {
    private final ApiClient apiClient;
    private final Scanner scanner;

    public ConsoleMenu() {
        this.apiClient = new ApiClient();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("\n🎯 Smart Expense Splitter Console Client");
        System.out.println("==========================================");

        while (true) {
            displayMenu();
            int choice = getUserChoice();
            
            switch (choice) {
                case 1 -> addUser();
                case 2 -> viewUsers();
                case 3 -> updateUser();
                case 4 -> deleteUser();
                case 5 -> createGroup();
                case 6 -> addUserToGroup();
                case 7 -> removeUserFromGroup();
                case 8 -> viewGroupsAndMembers();
                case 9 -> deleteGroup();
                case 10 -> addExpense();
                case 11 -> viewExpensesInGroup();
                case 12 -> updateExpense();
                case 13 -> deleteExpense();
                case 14 -> calculateBalances();
                case 15 -> {
                    System.out.println("👋 Thank you for using Smart Expense Splitter!");
                    return;
                }
                default -> System.out.println("❌ Invalid option. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }

    private void displayMenu() {
        System.out.println("\n=== Smart Expense Splitter ===");
        System.out.println("1.  Add User");
        System.out.println("2.  View Users");
        System.out.println("3.  Update User");
        System.out.println("4.  Delete User");
        System.out.println("5.  Create Group");
        System.out.println("6.  Add User to Group");
        System.out.println("7.  Remove User from Group");
        System.out.println("8.  View Groups & Members");
        System.out.println("9.  Delete Group");
        System.out.println("10. Add Expense");
        System.out.println("11. View Expenses in Group");
        System.out.println("12. Update Expense");
        System.out.println("13. Delete Expense");
        System.out.println("14. Calculate Balances");
        System.out.println("15. Exit");
        System.out.print("\nEnter your choice (1-15): ");
    }

    private int getUserChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            return choice;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void addUser() {
        System.out.println("\n--- Add User ---");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = new User(name, email, password);
        ApiClient.ApiResponse<User> response = apiClient.createUser(user);
        
        if (response.isSuccess()) {
            System.out.println("✅ User added successfully: " + response.getData());
        } else {
            System.out.println("❌ " + response.getMessage());
        }
    }

    private void viewUsers() {
        System.out.println("\n--- All Users ---");
        ApiClient.ApiResponse<List<User>> response = apiClient.getAllUsers();
        
        if (response.isSuccess()) {
            List<User> users = response.getData();
            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                for (User user : users) {
                    System.out.println("  " + user);
                }
            }
        } else {
            System.out.println("❌ " + response.getMessage());
        }
    }

    private void updateUser() {
        System.out.println("\n--- Update User ---");
        System.out.print("Enter user ID to update: ");
        try {
            int userId = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter new name: ");
            String name = scanner.nextLine();
            System.out.print("Enter new email: ");
            String email = scanner.nextLine();
            System.out.print("Enter new password: ");
            String password = scanner.nextLine();

            User user = new User(name, email, password);
            ApiClient.ApiResponse<User> response = apiClient.updateUser(userId, user);
            
            if (response.isSuccess()) {
                System.out.println("✅ User updated successfully: " + response.getData());
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid user ID format.");
        }
    }

    private void deleteUser() {
        System.out.println("\n--- Delete User ---");
        System.out.print("Enter user ID to delete: ");
        try {
            int userId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Void> response = apiClient.deleteUser(userId);
            
            if (response.isSuccess()) {
                System.out.println("✅ User deleted successfully");
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid user ID format.");
        }
    }

    private void createGroup() {
        System.out.println("\n--- Create Group ---");
        System.out.print("Enter group name: ");
        String name = scanner.nextLine();

        Group group = new Group(name);
        ApiClient.ApiResponse<Group> response = apiClient.createGroup(group);
        
        if (response.isSuccess()) {
            System.out.println("✅ Group created successfully: " + response.getData());
        } else {
            System.out.println("❌ " + response.getMessage());
        }
    }

    private void addUserToGroup() {
        System.out.println("\n--- Add User to Group ---");
        System.out.print("Enter group ID: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter user ID: ");
            int userId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Void> response = apiClient.addUserToGroup(groupId, userId);
            
            if (response.isSuccess()) {
                System.out.println("✅ User added to group successfully");
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format.");
        }
    }

    private void removeUserFromGroup() {
        System.out.println("\n--- Remove User from Group ---");
        System.out.print("Enter group ID: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter user ID: ");
            int userId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Void> response = apiClient.removeUserFromGroup(groupId, userId);
            
            if (response.isSuccess()) {
                System.out.println("✅ User removed from group successfully");
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format.");
        }
    }

    private void viewGroupsAndMembers() {
        System.out.println("\n--- Groups & Members ---");
        ApiClient.ApiResponse<List<Group>> response = apiClient.getAllGroupsWithMembers();
        
        if (response.isSuccess()) {
            List<Group> groups = response.getData();
            if (groups.isEmpty()) {
                System.out.println("No groups found.");
            } else {
                for (Group group : groups) {
                    System.out.println("📁 " + group);
                    List<User> members = group.getMembers();
                    if (members != null && !members.isEmpty()) {
                        for (User member : members) {
                            System.out.println("   👤 " + member);
                        }
                    } else {
                        System.out.println("   (No members)");
                    }
                    System.out.println();
                }
            }
        } else {
            System.out.println("❌ " + response.getMessage());
        }
    }

    private void deleteGroup() {
        System.out.println("\n--- Delete Group ---");
        System.out.print("Enter group ID to delete: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Void> response = apiClient.deleteGroup(groupId);
            
            if (response.isSuccess()) {
                System.out.println("✅ Group deleted successfully");
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid group ID format.");
        }
    }

    private void addExpense() {
        System.out.println("\n--- Add Expense ---");
        System.out.print("Enter group ID: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter user ID who paid: ");
            int paidBy = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter amount: $");
            BigDecimal amount = new BigDecimal(scanner.nextLine());
            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            Expense expense = new Expense(groupId, paidBy, amount, description);
            ApiClient.ApiResponse<Expense> response = apiClient.createExpense(expense);
            
            if (response.isSuccess()) {
                System.out.println("✅ Expense added successfully: " + response.getData());
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number format.");
        }
    }

    private void viewExpensesInGroup() {
        System.out.println("\n--- View Expenses in Group ---");
        System.out.print("Enter group ID: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<List<Expense>> response = apiClient.getExpensesByGroup(groupId);
            
            if (response.isSuccess()) {
                List<Expense> expenses = response.getData();
                if (expenses.isEmpty()) {
                    System.out.println("No expenses found for this group.");
                } else {
                    System.out.println("\nExpenses:");
                    for (Expense expense : expenses) {
                        System.out.println("  💰 " + expense);
                    }
                }
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid group ID format.");
        }
    }

    private void updateExpense() {
        System.out.println("\n--- Update Expense ---");
        System.out.print("Enter expense ID to update: ");
        try {
            int expenseId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter group ID: ");
            int groupId = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter user ID who paid: ");
            int paidBy = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter amount: $");
            BigDecimal amount = new BigDecimal(scanner.nextLine());
            System.out.print("Enter description: ");
            String description = scanner.nextLine();

            Expense expense = new Expense(groupId, paidBy, amount, description);
            ApiClient.ApiResponse<Expense> response = apiClient.updateExpense(expenseId, expense);
            
            if (response.isSuccess()) {
                System.out.println("✅ Expense updated successfully: " + response.getData());
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number format.");
        }
    }

    private void deleteExpense() {
        System.out.println("\n--- Delete Expense ---");
        System.out.print("Enter expense ID to delete: ");
        try {
            int expenseId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Void> response = apiClient.deleteExpense(expenseId);
            
            if (response.isSuccess()) {
                System.out.println("✅ Expense deleted successfully");
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid expense ID format.");
        }
    }

    private void calculateBalances() {
        System.out.println("\n--- Calculate Balances ---");
        System.out.print("Enter group ID: ");
        try {
            int groupId = Integer.parseInt(scanner.nextLine());
            
            ApiClient.ApiResponse<Map<String, Object>> response = apiClient.calculateBalances(groupId);
            
            if (response.isSuccess()) {
                Map<String, Object> data = response.getData();
                
                System.out.println("\n🧾 Balance Report for Group: " + data.get("groupName"));
                System.out.println("═══════════════════════════════════════");
                System.out.println("Total Group Expense: $" + data.get("totalExpense"));
                System.out.println("Fair Share per Person: $" + data.get("fairSharePerPerson"));
                System.out.println("Number of Members: " + data.get("memberCount"));
                
                System.out.println("\n📊 Individual Balances:");
                System.out.println("─────────────────────");
                
                @SuppressWarnings("unchecked")
                Map<String, Object> balances = (Map<String, Object>) data.get("balances");
                @SuppressWarnings("unchecked")
                Map<String, Object> totalPaid = (Map<String, Object>) data.get("totalPaid");
                
                if (balances != null) {
                    balances.forEach((userKey, balance) -> {
                        System.out.println("  " + userKey + ": $" + balance + 
                                         " (paid: $" + totalPaid.get(userKey) + ")");
                    });
                }
                
                System.out.println("\n🔄 Optimized Settlements:");
                System.out.println("─────────────────────────");
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> settlements = (List<Map<String, Object>>) data.get("settlements");
                
                if (settlements != null && !settlements.isEmpty()) {
                    for (Map<String, Object> settlement : settlements) {
                        Object from = settlement.get("from");
                        Object to = settlement.get("to");
                        Object amount = settlement.get("amount");
                        System.out.println("  💸 " + from + " owes " + to + ": $" + amount);
                    }
                } else {
                    System.out.println("  ✅ All balances are settled!");
                }
                
            } else {
                System.out.println("❌ " + response.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid group ID format.");
        }
    }
}