package com.example.finance.repository;

import com.example.finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for User entity.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Used for authentication and duplicate checks
    Optional<User> findByEmail(String email);

    // Used during registration to prevent duplicate accounts
    Boolean existsByEmail(String email);
}
