package com.example.authentication.model;

import jakarta.persistence.Entity;

import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
public class Session {

    @Id
    private String token;
    private String email;
    private LocalDateTime expiresAt;
}
