package com.fit.praticingservice.service.video;

import com.fit.praticingservice.constant.Level;
import com.fit.praticingservice.dto.request.VideoRequest;
import com.fit.praticingservice.entity.Video;
import com.fit.praticingservice.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoService {
    private final VideoRepository videoRepository;

    // Lấy tất cả video
    public Object getAllVideos() {
        return videoRepository.findAll();
    }

    // Lấy video theo ID
    public Object getVideoById(Long id) {
        return videoRepository.findById(id).orElseThrow(() -> new RuntimeException("Video not found with id: " + id));
    }

    // Thêm video mới
    public Video addVideo(VideoRequest videoRequest) {
        Video video = new Video();
        video.setTitle(videoRequest.getTitle());
        video.setDescription(videoRequest.getDescription());
        video.setLink(videoRequest.getLink());
        video.setLevel(videoRequest.getLevel());
        video.setCategory(videoRequest.getCategory());
        video.setDuration(videoRequest.getDuration());
        video.setVideoUrl(videoRequest.getVideoUrl());
        video.setImageThumbnailUrl(videoRequest.getImageThumbnailUrl());
        return videoRepository.save(video);
    }

    // Cập nhật video
    public Video updateVideo(Long id, VideoRequest videoRequest) {
        Video video = videoRepository.findById(id).orElse(null);
        if (video != null) {
            video.setTitle(videoRequest.getTitle());
            video.setDescription(videoRequest.getDescription());
            video.setLink(videoRequest.getLink());
            video.setLevel(videoRequest.getLevel());
            video.setCategory(videoRequest.getCategory());
            video.setDuration(videoRequest.getDuration());
            video.setVideoUrl(videoRequest.getVideoUrl());
            video.setImageThumbnailUrl(videoRequest.getImageThumbnailUrl());
            return videoRepository.save(video);
        }
        return null;
    }

    // Xóa video
    public boolean deleteVideo(Long id) {
        if (videoRepository.existsById(id)) {
            videoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Lọc video theo level name
    public List<Video> getVideosByLevel(String levelName) {
        Level level;

        switch(levelName.toUpperCase()) {
            case "BEGINNER":
                level = Level.BEGINNER;
                break;
            case "INTERMEDIATE":
                level = Level.INTERMEDIATE;
                break;
            case "ADVANCED":
                level = Level.ADVANCED;
                break;
            default:
                throw new IllegalArgumentException("Unknown level: " + levelName);
        }
        return videoRepository.findByLevel(level);
    }

    // Lấy tất cả các category không trùng lặp
    public List<String> getAllCategories() {
        List<String> rawCategories = videoRepository.findAllCategoriesRaw();
        Set<String> categorySet = new TreeSet<>(); // loại trùng + sắp xếp alphabetically

        for (String raw : rawCategories) {
            // Tách theo ',' và '|'
            String[] parts = raw.split("[,|/]");
            for (String part : parts) {
                String cleaned = part.trim();
                if (!cleaned.isEmpty()) {
                    categorySet.add(cleaned);
                }
            }
        }

        return new ArrayList<>(categorySet);
    }

    // Tìm video theo category
    public List<Video> findVideosByCategory(String category) {
        return videoRepository.findByCategoryContaining(category);
    }

    // Tìm video theo thời lượng
    // Chuyển duration "mm:ss" hoặc "hh:mm:ss" -> giây
    private int durationToSeconds(String duration) {
        if (duration == null || duration.isEmpty()) return 0;
        String[] parts = duration.split(":");
        int seconds = 0;
        try {
            if (parts.length == 2) { // mm:ss
                seconds = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            } else if (parts.length == 3) { // hh:mm:ss
                seconds = Integer.parseInt(parts[0]) * 3600
                        + Integer.parseInt(parts[1]) * 60
                        + Integer.parseInt(parts[2]);
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return seconds;
    }

    // Lọc video theo khoảng thời lượng (giây) và sắp xếp tăng dần theo độ chênh lệch với max
    public List<Video> filterByMaxDuration(int maxSeconds) {
        return videoRepository.findAll().stream()
                .filter(v -> durationToSeconds(v.getDuration()) <= maxSeconds)
                .sorted((v1, v2) -> {
                    int diff1 = maxSeconds - durationToSeconds(v1.getDuration());
                    int diff2 = maxSeconds - durationToSeconds(v2.getDuration());
                    return Integer.compare(diff1, diff2);
                })
                .collect(Collectors.toList());
    }
}
