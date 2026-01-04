package com.example.authentication.service;

import com.example.authentication.model.Role;
import com.example.authentication.model.User;

import java.util.Set;

public interface AuthorizationService {
    void grantTemporaryRole(User user, Role role, int minutes);
    Set<String> getActiveRoles(User user);
    boolean userHasRole(User user, String roleName);
}
