package com.fit.postservice.controller;

import com.fit.postservice.entity.Post;
import com.fit.postservice.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/post-service/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping("/all")
    public List<Post> getAllPosts() {
        return postService.getAllPosts();
    }

    @GetMapping("/{id}")
    public Post getPostById(@PathVariable("id") UUID id) {
        return postService.getPostById(id);
    }

    @PostMapping("/create")
    public Post createPost(@RequestBody Post post) {
        return postService.createPost(post);
    }

    @PutMapping("update/{id}")
    public Post updatePost(@PathVariable("id") UUID id, @RequestBody Post updated) {
        return postService.updatePost(id, updated);
    }

    @DeleteMapping("delete/{id}")
    public void deletePost(@PathVariable("id") UUID id) {
        postService.deletePost(id);
    }
}
