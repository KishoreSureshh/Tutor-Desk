package com.tutordesk.api.repository;

import com.tutordesk.api.entity.User;
import com.tutordesk.api.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailOrPhone(String email, String phone);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    List<User> findByRoleOrderByIdDesc(Role role);
    Optional<User> findByIdAndRole(Long id, Role role);
}
