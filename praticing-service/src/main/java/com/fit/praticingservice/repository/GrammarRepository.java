package com.fit.praticingservice.repository;

import com.fit.praticingservice.entity.Grammar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrammarRepository extends JpaRepository<Grammar, Long> {

    // Tìm kiếm ngữ pháp theo từ khóa trong tiêu đề và mô tả
    @Query("SELECT g FROM Grammar g " +
            "WHERE LOWER(g.titleEnglish) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "   OR LOWER(g.titleVietnamse) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Grammar> searchByKeyword(String keyword);
}
