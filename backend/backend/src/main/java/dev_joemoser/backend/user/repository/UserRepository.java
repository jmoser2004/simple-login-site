package dev_joemoser.backend.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev_joemoser.backend.user.model.User;

public interface UserRepository extends JpaRepository<User, Long>
{
    public Optional<User> findByUsername(String username);

    public boolean existsByUsername(String username);
}
