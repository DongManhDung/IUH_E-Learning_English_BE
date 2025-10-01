package com.fit.progresstrackingservice.service;

import org.springframework.web.multipart.MultipartFile;

public interface S3Service {
    String uploadAvatar(MultipartFile file);
    String uploadImage(MultipartFile file);
    String uploadFile(MultipartFile file);
    void deleteFile(String fileUrl);
}
