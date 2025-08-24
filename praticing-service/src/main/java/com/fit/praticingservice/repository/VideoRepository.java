package com.fit.praticingservice.repository;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByLevel(Level level);

    // Lấy tất cả các category không trùng lặp
    @Query("SELECT DISTINCT v.category FROM Video v")
    List<String> findAllCategoriesRaw();

    @Query("SELECT v FROM Video v WHERE v.category LIKE %:category%")
    List<Video> findByCategoryContaining(@Param("category") String category);
}
