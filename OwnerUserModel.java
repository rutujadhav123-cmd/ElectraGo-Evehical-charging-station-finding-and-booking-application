package com.igap.electrago.Adapter;
public class OwnerUserModel {

    private String userId;
    private String name;
    private String email;
    private String mobile;

    public OwnerUserModel() {
        // Required empty constructor
    }

    public OwnerUserModel(String userId, String name, String email, String mobile) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }
}
