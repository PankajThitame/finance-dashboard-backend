package com.example.finance.repository;

import com.example.finance.entity.RefreshToken;
import com.example.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for RefreshToken entity.
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);

    // Find token by user to handle replacement/rotation
    Optional<RefreshToken> findByUser(User user);

    // Cleanup tokens for a specific user
    int deleteByUser(User user);
}
