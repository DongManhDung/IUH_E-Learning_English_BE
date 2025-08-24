package com.fit.praticingservice.controller;

import com.fit.praticingservice.dto.request.VideoRequest;
import com.fit.praticingservice.entity.Video;
import com.fit.praticingservice.service.video.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/praticing-service/api/video")
public class VideoController {
    private final VideoService videoService;

    // Lấy tất cả video
    @GetMapping("/all")
    public Object getAllVideos() {
        return videoService.getAllVideos();
    }

    // Lấy video theo ID
    @GetMapping("/{id}")
    public Object getVideoById(@PathVariable("id") Long id) {
        return videoService.getVideoById(id);
    }

    // Thêm video mới
    @PostMapping("/add")
    public Video addVideo(@RequestBody VideoRequest videoRequest){
        return videoService.addVideo(videoRequest);
    }

    // Cập nhật video
    @PutMapping("/update/{id}")
    public Video updateVideo(@PathVariable("id") Long id, @RequestBody VideoRequest videoRequest){
        return videoService.updateVideo(id, videoRequest);
    }

    // Xóa video
    @DeleteMapping("/delete/{id}")
    public boolean deleteVideo(@PathVariable("id") Long id){
        return videoService.deleteVideo(id);
    }

    // Lấy video theo level name
    @GetMapping("/get-video-by-level")
    public Object getVideosByLevel(@RequestParam("levelName") String levelName) {
        return videoService.getVideosByLevel(levelName);
    }

}
