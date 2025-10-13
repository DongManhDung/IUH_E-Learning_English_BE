package com.fit.userservice.repository;

import com.fit.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserReponsitory extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    boolean existsByUsername(String username) ;
    boolean existsByEmail(String email) ;

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
