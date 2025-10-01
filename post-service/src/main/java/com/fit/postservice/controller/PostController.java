package com.fit.postservice.controller;

import com.fit.postservice.dto.EnumDTO;
import com.fit.postservice.dto.PostDTO;
import com.fit.postservice.dto.response.PostDetailResponseDTO;
import com.fit.postservice.dto.response.SearchResponseDTO;
import com.fit.postservice.entity.Post;
import com.fit.postservice.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/post-service/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    // Hiển thị tất cả bài viết
    @GetMapping("/all")
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    // Hiển thị bài viết theo ID
    @GetMapping("/{id}")
    public Post getPostById(@PathVariable("id") UUID id) {
        return postService.getPostById(id);
    }

    // Tạo mới bài viết
    @PostMapping("/create")
    public Post createPost(@RequestBody Post post) {
        return postService.createPost(post);
    }

    // Cập nhật bài viết
    @PutMapping("update/{id}")
    public Post updatePost(@PathVariable("id") UUID id, @RequestBody Post updated) {
        return postService.updatePost(id, updated);
    }

    // Xoá bài viết
    @DeleteMapping("delete/{id}")
    public void deletePost(@PathVariable("id") UUID id) {
        postService.deletePost(id);
    }

    // Lấy tất cả Post Category
    @GetMapping("/get-all-post-categories")
    public ResponseEntity<List<EnumDTO>> getPostCategories() {
        return ResponseEntity.ok(postService.getAllPostCategories());
    }

    // Lấy tất cả Post Level
    @GetMapping("/get-all-post-levels")
    public ResponseEntity<List<EnumDTO>> getPostLevels() {
        return ResponseEntity.ok(postService.getAllPostLevels());
    }

    // Tìm kiếm bài viết theo từ khóa gồm (title, keyword và category)
    @GetMapping("/search-posts-by-keyword")
    public ResponseEntity<SearchResponseDTO<PostDTO>> searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                        : Sort.by(sortBy).descending()
        );

        return ResponseEntity.ok(postService.searchByKeyword(keyword, pageable));
    }

    // Hiển thị chi tiết 1 bài viết
    @GetMapping("/get-post-detail/{id}")
    public ResponseEntity<PostDetailResponseDTO> getPostDetail(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(postService.getPostDetail(id));
    }

    // Hàm like cho bài viết
    @PostMapping("/like/{postId}")
    public ResponseEntity<Map<String, Object>> toggleLike(
            @PathVariable UUID postId,
            @RequestParam(required = false) UUID userId // nếu null => Guest
    ) {
        int updatedLikeCount = postService.toggleLike(postId, userId);

        Map<String, Object> response = new HashMap<>();
        response.put("postId", postId);
        response.put("userId", userId != null ? userId : "GUEST");
        response.put("likeCount", updatedLikeCount);
        response.put("status", "success");

        return ResponseEntity.ok(response);
    }

    // Hàm tính readingTime cho postId
    @PutMapping("/update-reading-time/{postId}")
    public ResponseEntity<String> updateReadingTime(@PathVariable("postId") UUID postId) {
        int minutes = postService.updateReadingTime(postId);
        return ResponseEntity.ok("Updated reading time: " + minutes + " minutes");
    }
}
