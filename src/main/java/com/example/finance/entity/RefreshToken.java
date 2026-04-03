package com.example.finance.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Represents a long-lived token used to generate new Access JWTs.
 * Linked to a specific User for session rotation.
 */
@Entity
@Table(name = "refresh_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The user this refresh token belongs to
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    // Actual random UUID string representing the token
    @Column(nullable = false, unique = true)
    private String token;

    // Time after which the token is invalid
    @Column(nullable = false)
    private Instant expiryDate;
}
