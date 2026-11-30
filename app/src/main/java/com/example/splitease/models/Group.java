package com.example.splitease.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Group implements Serializable {
    private String groupId;
    private String name;
    private String createdBy;
    private List<String> members = new ArrayList<>();
    private List<String> memberEmails = new ArrayList<>();
    @ServerTimestamp
    private Date createdAt;

    public Group() {}

    public Group(String groupId, String name, String createdBy, List<String> members, List<String> memberEmails) {
        this.groupId = groupId;
        this.name = name;
        this.createdBy = createdBy;
        this.members = members;
        this.memberEmails = memberEmails;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public List<String> getMemberEmails() {
        return memberEmails;
    }

    public void setMemberEmails(List<String> memberEmails) {
        this.memberEmails = memberEmails;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
