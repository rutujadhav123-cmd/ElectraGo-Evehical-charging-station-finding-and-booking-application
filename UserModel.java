package com.igap.electrago.Adapter;

public class UserModel {

        public String name;
        public String email;
        public String mobile;
        public String uid;

        public UserModel() {
            // Firestore needs empty constructor
        }

        public UserModel(String name, String email, String mobile, String uid) {
            this.name = name;
            this.email = email;
            this.mobile = mobile;
            this.uid = uid;
        }
    }


