package com.example.group_service.dao;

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

import com.example.group_service.model.Group;
import com.example.group_service.model.User;

@Repository
public class GroupDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Group> groupRowMapper = (rs, rowNum) -> {
        Group group = new Group();
        group.setGroupId(rs.getInt("group_id"));
        group.setName(rs.getString("name"));
        return group;
    };

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        return user;
    };

    public Group createGroup(Group group) {
        String sql = "INSERT INTO `groups` (name) VALUES (?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        int result = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, group.getName());
            return ps;
        }, keyHolder);
        
        if (result > 0) {
            group.setGroupId(keyHolder.getKey().intValue());
            return group;
        }
        return null;
    }

    public List<Group> getAllGroups() {
        String sql = "SELECT group_id, name FROM `groups` ORDER BY name";
        return jdbcTemplate.query(sql, groupRowMapper);
    }

    public Group getGroupById(int groupId) {
        String sql = "SELECT group_id, name FROM `groups` WHERE group_id = ?";
        try {
            Group group = jdbcTemplate.queryForObject(sql, groupRowMapper, groupId);
            if (group != null) {
                List<User> members = getGroupMembers(groupId);
                group.setMembers(members);
            }
            return group;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // THIS QUERY NOW WORKS! 
    // Both 'users' and 'group_members' tables are in the same database
    public List<User> getGroupMembers(int groupId) {
        String sql = "SELECT u.user_id, u.name, u.email, u.password " +
                    "FROM users u " +
                    "JOIN group_members gm ON u.user_id = gm.user_id " +
                    "WHERE gm.group_id = ? " +
                    "ORDER BY u.name";
        return jdbcTemplate.query(sql, userRowMapper, groupId);
    }

    public boolean addUserToGroup(int groupId, int userId) {
        if (isUserInGroup(groupId, userId)) {
            return false;
        }
        
        String sql = "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)";
        int result = jdbcTemplate.update(sql, groupId, userId);
        return result > 0;
    }

    public boolean removeUserFromGroup(int groupId, int userId) {
        String sql = "DELETE FROM group_members WHERE group_id = ? AND user_id = ?";
        int result = jdbcTemplate.update(sql, groupId, userId);
        return result > 0;
    }

    public boolean deleteGroup(int groupId) {
        String sql = "DELETE FROM `groups` WHERE group_id = ?";
        int result = jdbcTemplate.update(sql, groupId);
        return result > 0;
    }

    public boolean isUserInGroup(int groupId, int userId) {
        String sql = "SELECT COUNT(*) FROM group_members WHERE group_id = ? AND user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, groupId, userId);
        return count != null && count > 0;
    }

    public int getGroupMemberCount(int groupId) {
        String sql = "SELECT COUNT(*) FROM group_members WHERE group_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, groupId);
        return count != null ? count : 0;
    }

    public List<Group> getGroupsWithMembers() {
        List<Group> groups = getAllGroups();
        for (Group group : groups) {
            List<User> members = getGroupMembers(group.getGroupId());
            group.setMembers(members);
        }
        return groups;
    }
}