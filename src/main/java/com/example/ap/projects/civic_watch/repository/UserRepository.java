package com.example.ap.projects.civic_watch.repository;

import com.example.ap.projects.civic_watch.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findUserByContactNumber(String contactNumber);
    Optional<User> findUserByUsername(String username);
}
