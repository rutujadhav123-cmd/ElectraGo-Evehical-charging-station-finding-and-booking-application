package com.igap.electrago.Adapter;

public class User {
    private String uid;
    private String name;
    private String email;
    private String mobile;
    private String password;
    private String role;
    private long createdAt;

    // Empty constructor required for Firestore
    public User() {
    }

    // All fields constructor
    public User(String uid, String name, String email, String mobile, String password, String role, long createdAt) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Getter and Setter methods
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}