package com.example.group_service.model;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public class Group {
    private int groupId;
    private String name;
    private List<User> members;

    public Group() {
        this.members = new ArrayList<>();
    }

    public Group(String name) {
        this.name = name;
        this.members = new ArrayList<>();
    }

    public Group(int groupId, String name) {
        this.groupId = groupId;
        this.name = name;
        this.members = new ArrayList<>();
    }

    public Group(int groupId, String name, List<User> members) {
        this.groupId = groupId;
        this.name = name;
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>();
    }

    // Getters and Setters
    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public List<User> getMembers() { return new ArrayList<>(members); }
    public void setMembers(List<User> members) { 
        this.members = members != null ? new ArrayList<>(members) : new ArrayList<>(); 
    }

    public void addMember(User user) {
        if (user != null && !members.contains(user)) {
            members.add(user);
        }
    }

    public void removeMember(User user) {
        members.remove(user);
    }

    public int getMemberCount() {
        return members.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Group{ID=%d, name='%s', members=%d}", 
                groupId, name, members.size()));
        
        if (!members.isEmpty()) {
            sb.append("\n  Members: ");
            for (int i = 0; i < members.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(members.get(i).getName());
            }
        }
        
        return sb.toString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Group group = (Group) obj;
        return groupId == group.groupId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(groupId);
    }
}