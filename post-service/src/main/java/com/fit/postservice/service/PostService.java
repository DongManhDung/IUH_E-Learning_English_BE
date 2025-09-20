package com.fit.postservice.service;

import com.fit.postservice.client.OpenAIClient;
import com.fit.postservice.constant.PostCategory;
import com.fit.postservice.constant.PostLevel;
import com.fit.postservice.dto.EnumDTO;
import com.fit.postservice.dto.PostDTO;
import com.fit.postservice.dto.SectionDTO;
import com.fit.postservice.dto.SeoResultDTO;
import com.fit.postservice.dto.response.PostDetailResponseDTO;
import com.fit.postservice.dto.response.SearchResponseDTO;
import com.fit.postservice.entity.Post;
import com.fit.postservice.entity.PostLike;
import com.fit.postservice.entity.Section;
import com.fit.postservice.repository.PostLikeRepository;
import com.fit.postservice.repository.PostRepository;
import com.fit.postservice.repository.SectionRepository;
import com.fit.postservice.util.SlugUtil;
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
    private final OpenAIClient openAIClient;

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

        // Tự động tạo SEO title và keywords nếu không có
        if (post.getSeoTitle() == null || post.getSeoTitle().isBlank()) {
            SeoResultDTO seo = openAIClient.generateSeo(post.getTitle(), post.getMetaDescription());
            post.setSeoTitle(seo.getSeoTitle());
            post.setKeywords(seo.getKeywords());
        }

        // Tự động tạo slug nếu chưa có
        if (post.getSlug() == null || post.getSlug().isBlank()) {
            post.setSlug(SlugUtil.generateSlug(post.getTitle()));
        }

        Post saved = postRepository.save(post);

        // Gọi updateReadingTime sau khi tạo Post
        updateReadingTime(saved.getId());

        return saved;
    }

    // Cập nhật bài viết
    public Post updatePost(UUID id, Post updated) {
        Post existing = getPostById(id);
        existing.setTitle(updated.getTitle());
        existing.setSlug(
                (updated.getSlug() == null || updated.getSlug().isBlank())
                        ? SlugUtil.generateSlug(updated.getTitle())
                        : updated.getSlug()
        );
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
        Post saved = postRepository.save(existing);

        // Gọi updateReadingTime sau khi cập nhật Post
        updateReadingTime(saved.getId());

        return saved;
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

    // Hàm tính thời gian đọc ước tính dựa trên số từ trong bài viết (quy ước mặc định 200 từ/phút)
    // Hàm tính số từ
    private int countWords(String text) {
        if (text == null || text.isEmpty()) return 0;
        return text.trim().split("\\s+").length;
    }
    // Hàm tính readingTime cho postId
    @Transactional
    public int updateReadingTime(UUID postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        List<Section> sections = sectionRepository.findByPost_Id(postId);

        int totalWords = 0;
        for (Section section : sections) {
            // Cộng số từ trong title, content và exampleSentences của từng section
            totalWords += countWords(section.getTitle());
            totalWords += countWords(section.getContent());
            totalWords += section.getExampleSentences().stream()
                    .mapToInt(this::countWords)
                    .sum();
        }

        // Cộng thêm số từ bởi post
        totalWords += countWords(post.getTitle());
        totalWords += countWords(post.getMetaDescription());
        totalWords += countWords(post.getExcerpt());
        totalWords += countWords(post.getSeoTitle());
        if (post.getKeywords() != null) {
            totalWords += post.getKeywords().stream()
                    .mapToInt(this::countWords)
                    .sum();
        }

        // Tính số phút đọc ước tính, làm tròn lên và cập nhật vào post
        int minutes = (int) Math.ceil((double) totalWords / 200.0);

        post.setReadingTime(minutes);
        postRepository.save(post);

        return minutes;
    }
}
