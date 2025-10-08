package com.example.expense_service.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.example.expense_service.model.Expense;
import com.example.expense_service.model.User;

@Repository
public class ExpenseDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Expense> expenseRowMapper = (rs, rowNum) -> {
        Expense expense = new Expense();
        expense.setExpenseId(rs.getInt("expense_id"));
        expense.setGroupId(rs.getInt("group_id"));
        expense.setPaidBy(rs.getInt("paid_by"));
        expense.setAmount(rs.getBigDecimal("amount"));
        expense.setDescription(rs.getString("description"));
        expense.setDate(rs.getTimestamp("date"));
        
        // Optional fields for joined queries
        try {
            expense.setPaidByName(rs.getString("paid_by_name"));
        } catch (Exception ignored) {
            // Column may not exist in all queries
        }
        try {
            expense.setGroupName(rs.getString("group_name"));
        } catch (Exception ignored) {
            // Column may not exist in all queries
        }
        
        return expense;
    };

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        return user;
    };

    public Expense addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (group_id, paid_by, amount, description) VALUES (?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, expense.getGroupId());
            ps.setInt(2, expense.getPaidBy());
            ps.setBigDecimal(3, expense.getAmount());
            ps.setString(4, expense.getDescription());
            return ps;
        }, keyHolder);
        
        if (result > 0) {
            Number key = keyHolder.getKey();
            if (key != null) {
                expense.setExpenseId(key.intValue());
            }
            return expense;
        }
        return null;
    }

    public List<Expense> getExpensesByGroup(int groupId) {
        String sql = "SELECT e.expense_id, e.group_id, e.paid_by, e.amount, e.description, e.date, " +
                    "u.name as paid_by_name, g.name as group_name " +
                    "FROM expenses e " +
                    "LEFT JOIN users u ON e.paid_by = u.user_id " +
                    "LEFT JOIN `groups` g ON e.group_id = g.group_id " +
                    "WHERE e.group_id = ? " +
                    "ORDER BY e.date DESC";
        return jdbcTemplate.query(sql, expenseRowMapper, groupId);
    }

    public Expense getExpenseById(int expenseId) {
        String sql = "SELECT e.expense_id, e.group_id, e.paid_by, e.amount, e.description, e.date, " +
                    "u.name as paid_by_name, g.name as group_name " +
                    "FROM expenses e " +
                    "LEFT JOIN users u ON e.paid_by = u.user_id " +
                    "LEFT JOIN `groups` g ON e.group_id = g.group_id " +
                    "WHERE e.expense_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, expenseRowMapper, expenseId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Expense updateExpense(Expense expense) {
        String sql = "UPDATE expenses SET group_id = ?, paid_by = ?, amount = ?, description = ? WHERE expense_id = ?";
        
        int result = jdbcTemplate.update(sql, expense.getGroupId(), expense.getPaidBy(), 
                                       expense.getAmount(), expense.getDescription(), expense.getExpenseId());
        
        return result > 0 ? expense : null;
    }

    public boolean deleteExpense(int expenseId) {
        String sql = "DELETE FROM expenses WHERE expense_id = ?";
        int result = jdbcTemplate.update(sql, expenseId);
        return result > 0;
    }

    public BigDecimal getTotalExpenseByGroup(int groupId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as total FROM expenses WHERE group_id = ?";
        BigDecimal total = jdbcTemplate.queryForObject(sql, BigDecimal.class, groupId);
        return total != null ? total : BigDecimal.ZERO;
    }

    // Helper method to get group members (cross-service call would be better in real microservices)
    public List<User> getGroupMembers(int groupId) {
        String sql = "SELECT u.user_id, u.name, u.email, u.password " +
                    "FROM users u " +
                    "JOIN group_members gm ON u.user_id = gm.user_id " +
                    "WHERE gm.group_id = ? " +
                    "ORDER BY u.name";
        return jdbcTemplate.query(sql, userRowMapper, groupId);
    }

    // Helper method to check if group exists
    public boolean groupExists(int groupId) {
        String sql = "SELECT COUNT(*) FROM `groups` WHERE group_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, groupId);
        return count != null && count > 0;
    }

    // Helper method to check if user exists
    public boolean userExists(int userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        return count != null && count > 0;
    }

    // Helper method to check if user is in group
    public boolean isUserInGroup(int groupId, int userId) {
        String sql = "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, groupId, userId);
        return count != null && count > 0;
    }

    public String getGroupName(int groupId) {
        String sql = "SELECT name FROM `groups` WHERE group_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, String.class, groupId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}