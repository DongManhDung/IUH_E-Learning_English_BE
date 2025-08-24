package com.fit.praticingservice.repository;

import com.fit.praticingservice.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {

    // Tìm kiếm từ theo keyword (không phân biệt hoa thường)
    List<Word> findByNameContainingIgnoreCase(String keyword);
}
