package com.fit.writingservice.service;

import com.fit.writingservice.dto.WritingDTO;
import com.fit.writingservice.entity.Writing;
import com.fit.writingservice.repository.WritingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WritingService {
    private final WritingRepository writingRepository;

    // Hiển thị tất cả các bài viết
    public List<Writing> getAllWritings() {
        return writingRepository.findAll();
    }

    // Tìm kiếm bài viết theo ID
    public Optional<Writing> getWritingById(Long id) {
        return writingRepository.findById(id);
    }

    // Tạo mới một bài viết dùng WritingDTO
    public Writing createWriting(WritingDTO writingDTO) {
        Writing writing = new Writing();
        writing.setTitle(writingDTO.getTitle());
        writing.setRequirement(writingDTO.getRequirement());
        writing.setLevel(writingDTO.getLevel());
        writing.setUrlImage(writingDTO.getUrlImage());
        return writingRepository.save(writing);
    }

    // Cập nhật một bài viết dùng WritingDTO
    public Optional<Writing> updateWriting(Long id, WritingDTO writingDTO) {
        return writingRepository.findById(id).map(existingWriting -> {
            existingWriting.setTitle(writingDTO.getTitle());
            existingWriting.setRequirement(writingDTO.getRequirement());
            existingWriting.setLevel(writingDTO.getLevel());
            existingWriting.setUrlImage(writingDTO.getUrlImage());
            return writingRepository.save(existingWriting);
        });
    }

    // Xóa một bài viết theo ID
    public boolean deleteWriting(Long id) {
        if (writingRepository.existsById(id)) {
            writingRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
