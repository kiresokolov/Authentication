package com.example.authentication.service;

import com.example.authentication.model.User;

public interface UserService {
    User register(User user);
    boolean checkLogin(String email, String password);
    User findByEmail(String email);
    boolean isValidEmail(String email);
    boolean isValidPassword(String pass);
    String generateOTP();
    User save(User user);
    void login(User user);
}
