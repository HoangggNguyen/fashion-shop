package com.shop.auth.domain.repository;

import com.shop.auth.domain.entity.User;
import com.shop.auth.domain.enums.Role;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByRole(Role role);
    Page<User> findByRole(Role role, Pageable pageable);
}
