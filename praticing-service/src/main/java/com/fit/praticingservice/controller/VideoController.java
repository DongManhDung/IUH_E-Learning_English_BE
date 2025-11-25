package com.fit.praticingservice.controller;

import com.fit.praticingservice.dto.request.VideoRequest;
import com.fit.praticingservice.entity.Video;
import com.fit.praticingservice.service.video.VideoService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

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

    // Lấy tất cả video với phân trang
    @GetMapping("/all-with-pagination")
    public Page<Video> getAllVideosWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        return videoService.getAllVideosWithPagination(page, size, sortBy, sortDirection);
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

    // Lấy tất cả các category không trùng lặp
    @GetMapping("/get-all-categories")
    public List<String> getCategories() {
        return videoService.getAllCategories();
    }

    // Tìm video theo category
    @GetMapping("/get-video-by-category")
    public List<Video> getVideosByCategory(@RequestParam("category") String category) {
        return videoService.findVideosByCategory(category);
    }

    // Lấy video theo thời lượng
    @GetMapping("/get-video-by-duration")
    public List<Video> filterVideosByMaxDuration(
            @RequestParam int max
    ) {
        // min mặc định = 0
        return videoService.filterByMaxDuration(max);
    }

    // Tải excel mẫu
    @GetMapping("/download-excel-template")
    public void downloadVideoTemplate(HttpServletResponse response) throws IOException {
        videoService.generateVideoTemplate(response);
    }


    // Upload file excel để thêm nhiều video
    @PostMapping("/upload-excel")
    public ResponseEntity<?> uploadExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File không được để trống");
        }

        try {
            List<String> errors = videoService.importVideoExcel(file);
            if (errors.isEmpty()) {
                return ResponseEntity.ok("Import thành công");
            } else {
                return ResponseEntity.badRequest().body(errors);
            }
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Lỗi đọc file Excel: " + e.getMessage());
        }
    }

}
