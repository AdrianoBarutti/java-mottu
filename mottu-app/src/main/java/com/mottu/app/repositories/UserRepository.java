package com.mottu.app.repositories;

import com.mottu.app.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<UserDetails> findByLogin(String login);

    User findByEmail(String email);
}


