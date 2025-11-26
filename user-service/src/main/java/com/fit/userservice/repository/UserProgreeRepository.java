package com.fit.userservice.repository;

import com.fit.userservice.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserProgreeRepository extends JpaRepository<UserProgress, UUID> {

    /**
     * Tìm các UserProgress có hoạt động trong khoảng thời gian
     * @param startDate thời điểm bắt đầu (UTC)
     * @param endDate thời điểm kết thúc (UTC)
     * @return danh sách UserProgress
     */
    @Query("SELECT up FROM UserProgress up WHERE up.lastActivityTs BETWEEN :startDate AND :endDate")
    List<UserProgress> findActiveUsersBetweenDates(@Param("startDate") Instant startDate, 
                                                     @Param("endDate") Instant endDate);

    /**
     * Đếm số lượng UserProgress có hoạt động trong khoảng thời gian
     */
    @Query("SELECT COUNT(up) FROM UserProgress up WHERE up.lastActivityTs BETWEEN :startDate AND :endDate")
    Long countActiveUsersBetweenDates(@Param("startDate") Instant startDate, 
                                       @Param("endDate") Instant endDate);
}
