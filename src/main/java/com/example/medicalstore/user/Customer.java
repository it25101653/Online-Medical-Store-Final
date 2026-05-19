package com.example.medicalstore.user;

public class Customer extends User {

    public Customer(String userId, String name, String email, String password,
                    int age, String address, String disabilities, String chronicIllnesses) {
        super(userId, name, email, password, age, address, disabilities, chronicIllnesses);
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}