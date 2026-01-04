package com.example.authentication.service.impl;

import com.example.authentication.model.Session;
import com.example.authentication.model.User;
import com.example.authentication.repository.SessionRepository;
import com.example.authentication.repository.UserRepository;
import com.example.authentication.service.SessionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SessionServiceImpl implements SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    public SessionServiceImpl(SessionRepository sessionRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void save(String token, String email) {
        Session session = new Session();
        session.setToken(token);
        session.setEmail(email);
        session.setExpiresAt(LocalDateTime.now().plusHours(1));
        sessionRepository.save(session);
    }

    @Override
    public String getEmailFromToken(String token) {
        return sessionRepository.findById(token)
                .filter(session -> session.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(Session::getEmail)
                .orElse(null);
    }

    @Override
    public void delete(String token) {
        sessionRepository.deleteById(token);
    }
    @Override
    public User getUserFromToken(String token) {
        return sessionRepository.findById(token)
                .filter(session -> session.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(session -> userRepository.findByEmail(session.getEmail()))
                .orElse(null);
    }
}
