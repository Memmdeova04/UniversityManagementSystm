package org.example.materialservice.service;


import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.materialservice.exception.FileUploadException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    // ==================== FAYL YÜKLƏ ====================
    public String uploadFile(MultipartFile file) {
        try {
            // Bucket yoxdursa yarat
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build());

            if (!bucketExists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Bucket yaradıldı: {}", bucketName);
            }

            // Unikal fayl adı
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());

            log.info("Fayl yükləndi: {}", fileName);
            return fileName;

        } catch (Exception e) {
            log.error("Fayl yüklənə bilmədi: {}", e.getMessage());
            throw new FileUploadException("Fayl yüklənə bilmədi: " + e.getMessage());
        }
    }

    // ==================== FAYL URL AL ====================
    public String getFileUrl(String fileName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .method(Method.GET)
                            .expiry(60 * 60 * 24) // 24 saat
                            .build());
        } catch (Exception e) {
            log.error("URL alına bilmədi: {}", e.getMessage());
            throw new FileUploadException("Fayl URL-i alına bilmədi: " + e.getMessage());
        }
    }

    // ==================== FAYL SİL ====================
    public void deleteFile(String fileName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build());
            log.info("Fayl silindi: {}", fileName);
        } catch (Exception e) {
            log.error("Fayl silinə bilmədi: {}", e.getMessage());
            throw new FileUploadException("Fayl silinə bilmədi: " + e.getMessage());
        }
    }
}