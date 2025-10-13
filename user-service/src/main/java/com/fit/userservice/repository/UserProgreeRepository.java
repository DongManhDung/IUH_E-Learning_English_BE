package com.fit.userservice.repository;

import com.fit.userservice.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UserProgreeRepository extends JpaRepository<UserProgress, UUID> {

}
