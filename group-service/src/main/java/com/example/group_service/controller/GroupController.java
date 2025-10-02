package com.example.group_service.controller;

import com.example.group_service.model.Group;
import com.example.group_service.model.User;
import com.example.group_service.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createGroup(@RequestBody Group group) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Group createdGroup = groupService.createGroup(group);
            if (createdGroup != null) {
                response.put("success", true);
                response.put("message", "Group created successfully");
                response.put("group", createdGroup);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to create group");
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

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllGroups() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Group> groups = groupService.getAllGroups();
            response.put("success", true);
            response.put("message", "Groups retrieved successfully");
            response.put("groups", groups);
            response.put("count", groups.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<Map<String, Object>> getGroupById(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Group group = groupService.getGroupById(groupId);
            if (group != null) {
                response.put("success", true);
                response.put("message", "Group retrieved successfully");
                response.put("group", group);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Group not found with ID: " + groupId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/with-members")
    public ResponseEntity<Map<String, Object>> getGroupsWithMembers() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Group> groups = groupService.getGroupsWithMembers();
            response.put("success", true);
            response.put("message", "Groups with members retrieved successfully");
            response.put("groups", groups);
            response.put("count", groups.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<Map<String, Object>> getGroupMembers(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<User> members = groupService.getGroupMembers(groupId);
            response.put("success", true);
            response.put("message", "Group members retrieved successfully");
            response.put("members", members);
            response.put("count", members.size());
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

    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Map<String, Object>> addUserToGroup(@PathVariable int groupId, 
                                                             @PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean added = groupService.addUserToGroup(groupId, userId);
            if (added) {
                response.put("success", true);
                response.put("message", "User added to group successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to add user to group");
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

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Map<String, Object>> removeUserFromGroup(@PathVariable int groupId, 
                                                                  @PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean removed = groupService.removeUserFromGroup(groupId, userId);
            if (removed) {
                response.put("success", true);
                response.put("message", "User removed from group successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to remove user from group");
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

    @DeleteMapping("/{groupId}")
    public ResponseEntity<Map<String, Object>> deleteGroup(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean deleted = groupService.deleteGroup(groupId);
            if (deleted) {
                response.put("success", true);
                response.put("message", "Group deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to delete group");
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

    @GetMapping("/{groupId}/members/{userId}/check")
    public ResponseEntity<Map<String, Object>> isUserInGroup(@PathVariable int groupId, 
                                                            @PathVariable int userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isMember = groupService.isUserInGroup(groupId, userId);
            response.put("success", true);
            response.put("message", "Membership status checked successfully");
            response.put("isMember", isMember);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{groupId}/members/count")
    public ResponseEntity<Map<String, Object>> getGroupMemberCount(@PathVariable int groupId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int memberCount = groupService.getGroupMemberCount(groupId);
            response.put("success", true);
            response.put("message", "Member count retrieved successfully");
            response.put("memberCount", memberCount);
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
}