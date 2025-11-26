package com.fit.praticingservice.repository;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByLevel(Level level);
    Page<Video> findByLevel(Level level, Pageable pageable);

    // Lấy tất cả các category không trùng lặp
    @Query("SELECT DISTINCT v.category FROM Video v")
    List<String> findAllCategoriesRaw();

    @Query("SELECT v FROM Video v WHERE v.category LIKE %:category%")
    List<Video> findByCategoryContaining(@Param("category") String category);
    
    @Query("SELECT v FROM Video v WHERE v.category LIKE %:category%")
    Page<Video> findByCategoryContaining(@Param("category") String category, Pageable pageable);
    
    @Query("SELECT v FROM Video v WHERE LOWER(v.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(v.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(v.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Video> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
