package com.fit.writingservice.repository;

import com.fit.writingservice.constant.Level;
import com.fit.writingservice.entity.Writing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WritingRepository extends JpaRepository<Writing, Long> {
    List<Writing> findByLevel(Level level);

    // Tìm các bài viết theo cả title và requirement chứa keyword
    List<Writing> findByTitleContainingIgnoreCaseOrRequirementContainingIgnoreCase(String titleKeyword, String requirementKeyword);
}
