package com.example.authentication.service.impl;

import com.example.authentication.model.Role;
import com.example.authentication.model.TemporaryRole;
import com.example.authentication.model.User;
import com.example.authentication.repository.TemporaryRoleRepository;
import com.example.authentication.service.AuthorizationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthorizationServiceImpl implements AuthorizationService {

    private final TemporaryRoleRepository temporaryRoleRepository;

    public AuthorizationServiceImpl(TemporaryRoleRepository temporaryRoleRepository) {
        this.temporaryRoleRepository = temporaryRoleRepository;
    }


    public void grantTemporaryRole(User user, Role role, int minutes) {
        TemporaryRole tr = new TemporaryRole();
        tr.setUser(user);
        tr.setRole(role);
        tr.setExpiresAt(LocalDateTime.now().plusMinutes(minutes));
        temporaryRoleRepository.save(tr);
    }

    public Set<String> getActiveRoles(User user) {
        return temporaryRoleRepository.findByUserAndExpiresAtAfter(user, LocalDateTime.now())
                .stream()
                .map(tr -> tr.getRole().getName())
                .collect(Collectors.toSet());
    }
    public boolean userHasRole(User user, String roleName) {
        if (user == null || user.getRoles() == null) {
            return false;
        }

        return user.getRoles()
                .stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }
}
