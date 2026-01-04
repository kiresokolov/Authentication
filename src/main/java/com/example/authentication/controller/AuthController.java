package com.example.authentication.controller;

import com.example.authentication.model.User;
import com.example.authentication.service.AuthorizationService;
import com.example.authentication.service.SessionService;
import com.example.authentication.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SessionService sessionService;
    private final AuthorizationService authorizationService;

    public AuthController(UserService userService, PasswordEncoder passwordEncoder, SessionService sessionService, AuthorizationService authorizationService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.sessionService = sessionService;
        this.authorizationService = authorizationService;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @GetMapping({"/login","/"})
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {

        if (!userService.isValidEmail(user.getEmail())) {
            model.addAttribute("error", "Invalid email format");
            return "register";
        }

        if (userService.findByEmail(user.getEmail()) != null) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }

        if (!userService.isValidPassword(user.getPassword()))
        {
            model.addAttribute("error", "Password is not valid");
            return "register";
        }

        userService.register(user);
        model.addAttribute("email",user.getEmail());
        model.addAttribute("success", "User registered successfully. Please verify your account.");
        return "verify";
    }

    @PostMapping("/auth/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model) {

        User user = userService.findByEmail(email);

        if (user == null || !user.isEnabled() || !passwordEncoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Invalid credentials or account not verified");
            return "login";
        }

        userService.login(user);
        model.addAttribute("info", "Please enter the code sent to your email");

        model.addAttribute("email", email);
        return "login-2fa";
    }


    @GetMapping("/home")
    public String home(@CookieValue(value = "session_token", defaultValue = "") String token,
                       Model model) {
        if (token.isEmpty()) {
            return "redirect:/login";
        }

        String email = sessionService.getEmailFromToken(token);
        if (email == null) { // session missing or expired
            return "redirect:/login";
        }

        User user = userService.findByEmail(email);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user.getUsername());
        return "home";
    }

    @GetMapping("/me")
    public String me(@CookieValue(value = "session_token", defaultValue = "") String token,
                     Model model) {
        if (token.isEmpty()) {
            return "redirect:/login";
        }

        String email = sessionService.getEmailFromToken(token);
        if (email == null) { // session missing or expired
            return "redirect:/login";
        }

        User user = userService.findByEmail(email);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user.getUsername());
        return "me";
    }

    @GetMapping("/admin")
    public String adminPage(@CookieValue("session_token") String token, Model model) {

        User user = sessionService.getUserFromToken(token);

        if (!authorizationService.userHasRole(user, "ORG_ADMIN")) {
            return "access-denied";
        }
        model.addAttribute("user", user.getUsername());

        return "admin";
    }



//    @GetMapping("/verify")
//    public String showVerificationPage(@RequestParam String email, Model model) {
//        model.addAttribute("email", email);
//        return "verify";
//    }

    @PostMapping("/verify")
    public String verifyAccount(@RequestParam String email,
                                @RequestParam String code,
                                Model model) {

        User user = userService.findByEmail(email);
        if (user == null) {
            model.addAttribute("error", "User not found.");
            return "verify";
        }
        if (!passwordEncoder.matches(code, user.getVerificationCode())) {
            model.addAttribute("error", "Invalid verification code.");
            model.addAttribute("email", email);
            return "verify";
        }

        user.setEnabled(true);
        user.setVerificationCode(null);
        userService.save(user);

        model.addAttribute("success", "Account successfully verified. You can now log in.");
        return "login";
    }

    @PostMapping("/login-2fa")
    public String verifyLoginOtp(@RequestParam String email,
                                 @RequestParam String code,
                                 HttpServletResponse response,
                                 Model model) {

        User user = userService.findByEmail(email);

        if (user == null || !passwordEncoder.matches(code, user.getVerificationCode())) {
            model.addAttribute("error", "Invalid OTP");
            model.addAttribute("email", email);
            return "login-2fa";
        }

        user.setVerificationCode(null);
        userService.save(user);

        String sessionToken = java.util.UUID.randomUUID().toString();
        sessionService.save(sessionToken, user.getEmail());

        Cookie cookie = new Cookie("session_token", sessionToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(3600);
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);

        model.addAttribute("username", user.getUsername());
        return "home";
    }



    @PostMapping("/logout")
    public String logout(@CookieValue(value = "session_token", defaultValue = "") String sessionToken,
                         HttpServletResponse response) {

        if (!sessionToken.isEmpty()) {
            sessionService.delete(sessionToken);
        }

        // Expire the cookie
        Cookie cookie = new Cookie("session_token", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);

        return "redirect:/login";
    }

}
