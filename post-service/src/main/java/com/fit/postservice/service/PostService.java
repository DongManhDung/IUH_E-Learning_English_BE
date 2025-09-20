package com.fit.postservice.service;

import com.fit.postservice.entity.Post;
import com.fit.postservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Post getPostById(UUID id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found with id " + id));
    }

    public Post createPost(Post post) {
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());
        post.setViewCount(0);
        post.setLikeCount(0);
        return postRepository.save(post);
    }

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

    public void deletePost(UUID id) {
        postRepository.deleteById(id);
    }
}
