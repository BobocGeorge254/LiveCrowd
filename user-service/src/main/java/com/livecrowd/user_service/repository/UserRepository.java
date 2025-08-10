package com.livecrowd.user_service.repository;

import com.livecrowd.user_service.model.Role;
import com.livecrowd.user_service.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByUsername(String username);
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    List<UserEntity> findByRolesContaining(Role role);
    List<UserEntity> findByIsVerifiedAndIsActive(boolean verified, boolean active);
}
