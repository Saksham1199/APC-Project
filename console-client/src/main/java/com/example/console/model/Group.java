package com.example.console.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Group {
    private int groupId;
    private String name;
    private List<User> members;

    public Group() {}

    public Group(String name) {
        this.name = name;
    }

    // Getters and Setters
    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<User> getMembers() { return members; }
    public void setMembers(List<User> members) { this.members = members; }

    @Override
    public String toString() {
        int memberCount = members != null ? members.size() : 0;
        return String.format("ID: %d, Name: %s, Members: %d", groupId, name, memberCount);
    }
}
