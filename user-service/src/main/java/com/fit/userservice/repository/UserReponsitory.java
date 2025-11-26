package com.fit.userservice.repository;

import com.fit.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserReponsitory extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User> {
    boolean existsByUsername(String username) ;
    boolean existsByEmail(String email) ;

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    
    /**
     * Tìm tất cả user được tạo trong khoảng thời gian
     */
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findUsersCreatedBetweenDates(@Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate);
    
    /**
     * Đếm số lượng user được tạo trước một thời điểm
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt < :beforeDate")
    Long countUsersCreatedBefore(@Param("beforeDate") LocalDateTime beforeDate);
    
    /**
     * Tìm user theo danh sách ID
     */
    @Query("SELECT u FROM User u WHERE u.id IN :userIds")
    List<User> findByUserIds(@Param("userIds") List<UUID> userIds);
}
