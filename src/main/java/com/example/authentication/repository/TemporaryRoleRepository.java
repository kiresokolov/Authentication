package com.example.authentication.repository;

import com.example.authentication.model.TemporaryRole;
import com.example.authentication.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TemporaryRoleRepository extends JpaRepository<TemporaryRole, Long> {

    List<TemporaryRole> findByUserAndExpiresAtAfter(
            User user, LocalDateTime now
    );
}