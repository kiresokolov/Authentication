package com.example.authentication.service;

import com.example.authentication.model.User;

public interface SessionService {
    void save(String token, String email);
    String getEmailFromToken(String token);
    void delete(String token);
    User getUserFromToken(String token);
}
