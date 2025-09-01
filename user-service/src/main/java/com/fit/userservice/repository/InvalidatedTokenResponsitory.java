package com.fit.userservice.repository;

import com.fit.userservice.entity.InvalidatedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvalidatedTokenResponsitory extends JpaRepository<InvalidatedToken, String> {
}
