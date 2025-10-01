package com.fit.postservice.service;

import com.fit.postservice.dto.SectionDTO;
import com.fit.postservice.entity.Post;
import com.fit.postservice.entity.Section;
import com.fit.postservice.repository.PostRepository;
import com.fit.postservice.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SectionService {
    private final SectionRepository sectionRepository;
    private final PostRepository postRepository;
    private final PostService postService;

    // Tạo mới Section
    public SectionDTO createSection(SectionDTO dto) {
        Post post = postRepository.findById(dto.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Section section = new Section();
        section.setOrderIndex(dto.getOrderIndex());
        section.setHeadingLevel(dto.getHeadingLevel());
        section.setTitle(dto.getTitle());
        section.setContent(dto.getContent());
        section.setExampleSentences(dto.getExampleSentences());
        section.setMediaUrl(dto.getMediaUrl());
        section.setPost(post);

        Section saved = sectionRepository.save(section);
        dto.setSectionId(saved.getSectionId());

        // Gọi updateReadingTime sau khi tạo Section
        postService.updateReadingTime(post.getId());
        return dto;
    }

    // Lấy tất cả Section theo Post ID
    public List<SectionDTO> getSectionsByPostId(UUID postId) {
        return sectionRepository.findByPost_Id(postId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    // Lấy Section theo ID
    public SectionDTO getSection(UUID id) {
        return sectionRepository.findById(id).map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Section not found"));
    }

    // Cập nhật Section
    public SectionDTO updateSection(UUID id, SectionDTO dto) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        section.setOrderIndex(dto.getOrderIndex());
        section.setHeadingLevel(dto.getHeadingLevel());
        section.setTitle(dto.getTitle());
        section.setContent(dto.getContent());
        section.setExampleSentences(dto.getExampleSentences());
        section.setMediaUrl(dto.getMediaUrl());

        Section updated = sectionRepository.save(section);

        // Gọi updateReadingTime sau khi cập nhật Section
        postService.updateReadingTime(section.getPost().getId());

        return toDTO(updated);
    }

    // Xoá Section
    public void deleteSection(UUID id) {
        Section section = sectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        UUID postId = section.getPost().getId();
        sectionRepository.delete(section);

        // Gọi updateReadingTime sau khi xoá Section
        postService.updateReadingTime(postId);
    }

    // Chuyển đổi Entity sang DTO
    private SectionDTO toDTO(Section section) {
        return new SectionDTO(
                section.getSectionId(),
                section.getOrderIndex(),
                section.getHeadingLevel(),
                section.getTitle(),
                section.getContent(),
                section.getExampleSentences(),
                section.getMediaUrl(),
                section.getPost().getId()
        );
    }
}

