package com.fit.praticingservice.repository;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByLevel(Level level);
}
