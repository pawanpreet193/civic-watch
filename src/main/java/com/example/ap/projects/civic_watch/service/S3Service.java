package com.example.ap.projects.civic_watch.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface S3Service {
    String uploadFile(MultipartFile file, String folder);
    List<String> uploadFiles(List<MultipartFile> files, String folder);
    void deleteFile(String s3Key);
    String generatePresignedUrl(String s3Key);
    List<String> generatePresignedUrls(List<String> s3Keys);
}

