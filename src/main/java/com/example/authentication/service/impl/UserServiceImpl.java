package com.example.authentication.service.impl;

import com.example.authentication.model.Role;
import com.example.authentication.model.User;
import com.example.authentication.repository.RoleRepository;
import com.example.authentication.repository.UserRepository;
import com.example.authentication.service.EmailService;
import com.example.authentication.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.Set;


@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;
    private final RoleRepository roleRepository;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.roleRepository = roleRepository;
    }

    @Override
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(false);
        String otp = generateOTP();
        user.setVerificationCode(passwordEncoder.encode(otp));
        Role role;
        if ("kiresokolov@protonmail.com".equalsIgnoreCase(user.getEmail())) {
            role = roleRepository.findByName("ORG_ADMIN");
        } else {
            role = roleRepository.findByName("ORG_USER");
        }

        user.setRoles(Set.of(role));
        User savedUser = userRepository.save(user);
        emailService.sendVerificationCode(user.getEmail(), otp);
        return savedUser;
    }


    @Override
    public boolean checkLogin(String email, String password) {
        User user= userRepository.findByEmail(email);
        if(user==null)
            return false;
        return passwordEncoder.matches(password, user.getPassword());
    }
    @Override
    public boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email != null && email.matches(emailRegex);
    }
    public boolean isValidPassword(String password) {
        if (password == null) return false;

        if (password.length() < 8) return false;

        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    @Override
    public User findByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }

    public String generateOTP() {
        SecureRandom random = new SecureRandom();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }
    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void login(User user) {
        String otp = generateOTP();
        user.setVerificationCode(passwordEncoder.encode(otp));
        User savedUser = userRepository.save(user);
        emailService.sendVerificationCode(user.getEmail(), otp);;
    }
}
