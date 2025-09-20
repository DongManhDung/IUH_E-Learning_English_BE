package com.fit.postservice.service;

import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
import com.fit.postservice.dto.EnumDTO;
import com.fit.postservice.entity.Post;
import com.fit.postservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;

    // Hiển thị tất cả bài viết
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    // Hiển thị bài viết theo ID
    public Post getPostById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + id));
    }

    // Tạo mới bài viết
    public Post createPost(Post post) {
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setViewCount(0);
        post.setLikeCount(0);
        return postRepository.save(post);
    }

    // Cập nhật bài viết
    public Post updatePost(UUID id, Post updated) {
        Post existing = getPostById(id);
        existing.setTitle(updated.getTitle());
        existing.setSlug(updated.getSlug());
        existing.setThumbnailUrl(updated.getThumbnailUrl());
        existing.setMetaDescription(updated.getMetaDescription());
        existing.setExcerpt(updated.getExcerpt());
        existing.setAuthorId(updated.getAuthorId());
        existing.setYoutubeUrl(updated.getYoutubeUrl());
        existing.setCategory(updated.getCategory());
        existing.setLevel(updated.getLevel());
        existing.setSeoTitle(updated.getSeoTitle());
        existing.setKeywords(updated.getKeywords());
        existing.setReadingTime(updated.getReadingTime());
        existing.setUpdatedAt(LocalDateTime.now());
        return postRepository.save(existing);
    }

    // Xoá bài viết
    public void deletePost(UUID id) {
        postRepository.deleteById(id);
    }

    // Định dạng label từ tên enum
    private String formatLabel(String name) {
        // Ví dụ: "BEGINNER" -> "Beginner"
        String lower = name.toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }

    // Lấy tất cả Post Category
    public List<EnumDTO> getAllPostCategories() {
        return Arrays.stream(PostCategory.values())
                .map(category -> new EnumDTO(category.name(), formatLabel(category.name())))
                .collect(Collectors.toList());
    }

    // Lấy tất cả Post Level
    public List<EnumDTO> getAllPostLevels() {
        return Arrays.stream(PostLevel.values())
                .map(level -> new EnumDTO(level.name(), formatLabel(level.name())))
                .collect(Collectors.toList());
    }
}
