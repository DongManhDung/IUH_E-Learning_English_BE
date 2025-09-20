package com.fit.postservice.repository;

import com.fit.postservice.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {
    // Tìm kiếm bài viết theo từ khóa gồm (title, keyword và category)
    @Query("SELECT p FROM Post p " +
            "WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(p.metaDescription) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(p.excerpt) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(p.seoTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR :keyword IN (SELECT k FROM p.keywords k) " +
            "   OR LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Post> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
}
