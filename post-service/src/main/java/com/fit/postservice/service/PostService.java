package com.fit.postservice.service;

import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
import com.fit.postservice.dto.EnumDTO;
import com.fit.postservice.dto.PostDTO;
import com.fit.postservice.dto.SectionDTO;
import com.fit.postservice.dto.response.PostDetailResponseDTO;
import com.fit.postservice.dto.response.SearchResponseDTO;
import com.fit.postservice.entity.Post;
import com.fit.postservice.entity.PostLike;
import com.fit.postservice.repository.PostLikeRepository;
import com.fit.postservice.repository.PostRepository;
import com.fit.postservice.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final SectionRepository sectionRepository;
    private final PostLikeRepository postLikeRepository;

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

    // Tìm kiếm bài viết theo từ khóa gồm (title, keyword và category)
    public SearchResponseDTO<PostDTO> searchByKeyword(String keyword, Pageable pageable) {
        Page<Post> pageResult = postRepository.searchByKeyword(keyword, pageable);

        List<PostDTO> content = pageResult.getContent().stream()
                .map(post -> PostDTO.builder()
                        .id(post.getId())
                        .title(post.getTitle())
                        .slug(post.getSlug())
                        .thumbnailUrl(post.getThumbnailUrl())
                        .metaDescription(post.getMetaDescription())
                        .excerpt(post.getExcerpt())
                        .authorId(post.getAuthorId())
                        .youtubeUrl(post.getYoutubeUrl())
                        .category(post.getCategory())
                        .level(post.getLevel())
                        .createdAt(post.getCreatedAt())
                        .updatedAt(post.getUpdatedAt())
                        .viewCount(post.getViewCount())
                        .likeCount(post.getLikeCount())
                        .seoTitle(post.getSeoTitle())
                        .keywords(post.getKeywords())
                        .readingTime(post.getReadingTime())
                        .build()
                )
                .toList();

        return new SearchResponseDTO<>(
                content,
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isLast()
        );
    }

    // Hiển thị chi tiết 1 bài viết
    public PostDetailResponseDTO getPostDetail(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // Tự động tăng view count khi user mở bài viết để xem
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);

        List<SectionDTO> sections = sectionRepository.findByPost_Id(postId)
                .stream()
                .map(section -> SectionDTO.builder()
                        .headingLevel(section.getHeadingLevel())
                        .title(section.getTitle())
                        .content(section.getContent())
                        .exampleSentences(section.getExampleSentences())
                        .mediaUrl(section.getMediaUrl())
                        .build())
                .collect(Collectors.toList());

        return PostDetailResponseDTO.builder()
                .title(post.getTitle())
                .slug(post.getSlug())
                .thumbnailUrl(post.getThumbnailUrl())
                .metaDescription(post.getMetaDescription())
                .excerpt(post.getExcerpt())
                .youtubeUrl(post.getYoutubeUrl())
                .category(post.getCategory())
                .level(post.getLevel())
                .seoTitle(post.getSeoTitle())
                .keywords(post.getKeywords())
                .readingTime(post.getReadingTime())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .sections(sections)
                .build();
    }

    // Hàm like cho bài viết
    @Transactional
    public int toggleLike(UUID postId, UUID userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        // Trường hợp 1 Guest chưa login
        if (userId == null) {
            post.setLikeCount(post.getLikeCount() + 1);
            postRepository.save(post);
            return post.getLikeCount();
        }

        // Trường hợp 2 User đã login vào hệ thống
        Optional<PostLike> existingLike = postLikeRepository.findByUserIdAndPost_Id(userId, postId);

        if (existingLike.isPresent()) {
            // Unlike
            postLikeRepository.delete(existingLike.get());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        } else {
            // Like
            PostLike newLike = new PostLike();
            newLike.setUserId(userId);
            newLike.setPost(post);
            postLikeRepository.save(newLike);

            post.setLikeCount(post.getLikeCount() + 1);
        }

        postRepository.save(post);
        return post.getLikeCount();
    }
}
