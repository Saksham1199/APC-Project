package com.example.group_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.group_service.dao.GroupDAO;
import com.example.group_service.model.Group;
import com.example.group_service.model.User;

@Service
public class GroupService {

    @Autowired
    private GroupDAO groupDAO;

    public Group createGroup(Group group) {
        if (group == null || group.getName() == null || group.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Group name is required");
        }
        return groupDAO.createGroup(group);
    }

    public List<Group> getAllGroups() {
        return groupDAO.getAllGroups();
    }

    public Group getGroupById(int groupId) {
        return groupDAO.getGroupById(groupId);
    }

    public List<User> getGroupMembers(int groupId) {
        Group group = groupDAO.getGroupById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        return groupDAO.getGroupMembers(groupId);
    }

    public boolean addUserToGroup(int groupId, int userId) {
        Group group = groupDAO.getGroupById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }

        if (groupDAO.isUserInGroup(groupId, userId)) {
            throw new IllegalArgumentException("User is already a member of this group");
        }

        return groupDAO.addUserToGroup(groupId, userId);
    }

    public boolean removeUserFromGroup(int groupId, int userId) {
        Group group = groupDAO.getGroupById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }

        if (!groupDAO.isUserInGroup(groupId, userId)) {
            throw new IllegalArgumentException("User is not a member of this group");
        }

        return groupDAO.removeUserFromGroup(groupId, userId);
    }

    public boolean deleteGroup(int groupId) {
        Group group = groupDAO.getGroupById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        return groupDAO.deleteGroup(groupId);
    }

    public List<Group> getGroupsWithMembers() {
        return groupDAO.getGroupsWithMembers();
    }

    public boolean isUserInGroup(int groupId, int userId) {
        return groupDAO.isUserInGroup(groupId, userId);
    }

    public int getGroupMemberCount(int groupId) {
        Group group = groupDAO.getGroupById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found with ID: " + groupId);
        }
        return groupDAO.getGroupMemberCount(groupId);
    }
}