package com.fit.userservice.repository;

import com.fit.userservice.entity.StudyDate;
import com.fit.userservice.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface StudyDateRepository extends JpaRepository<StudyDate, Long> {
    Optional<StudyDate> findByUserProgressAndStudyDate(UserProgress userProgress, LocalDate studyDate);
}
