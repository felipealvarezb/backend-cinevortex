package com.cinema.vortex.core.infra.driven.aws;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@Log4j2
public class S3Service {

    private final S3Client s3Client;
    private final String bucketName;

    public S3Service(
            @Value("${aws.s3.bucket-name}") String bucketName,
            @Value("${aws.s3.region}") String region,
            @Value("${aws.access-key-id}") String accessKeyId,
            @Value("${aws.secret-access-key}") String secretAccessKey) {
        
        this.bucketName = bucketName;
        
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKeyId, secretAccessKey);
        
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
        
        log.info("S3Service initialized with bucket: {}", bucketName);
    }

    public Mono<String> uploadFile(FilePart filePart, Long movieId) {
        String originalFilename = filePart.filename();
        String extension = getFileExtension(originalFilename);
        String uniqueFileName = generateUniqueFileName(movieId, extension);
        String key = "movies/" + movieId + "/" + uniqueFileName;
        
        Path tempFile = createTempFile(originalFilename);
        
        return filePart.transferTo(tempFile)
                .then(Mono.fromCallable(() -> {
                    try {
                        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                                .bucket(bucketName)
                                .key(key)
                                .contentType(getContentType(extension))
                                .build();

                        s3Client.putObject(putObjectRequest, RequestBody.fromFile(tempFile));
                        
                        Files.deleteIfExists(tempFile);
                        
                        String fileUrl = String.format("https://%s.s3.%s.amazonaws.com/%s", 
                                bucketName, "us-east-1", key);
                        
                        log.info("File uploaded successfully: {}", fileUrl);
                        return fileUrl;
                    } catch (IOException e) {
                        log.error("Error uploading file to S3", e);
                        throw new RuntimeException("Failed to upload file to S3", e);
                    }
                }));
    }

    public Mono<Void> deleteFile(String fileUrl) {
        return Mono.fromRunnable(() -> {
            try {
                String key = extractKeyFromUrl(fileUrl);
                
                DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build();
                
                s3Client.deleteObject(deleteObjectRequest);
                log.info("File deleted successfully: {}", key);
            } catch (Exception e) {
                log.error("Error deleting file from S3: {}", fileUrl, e);
            }
        });
    }

    private String generateUniqueFileName(Long movieId, String extension) {
        return System.currentTimeMillis() + "-" + UUID.randomUUID().toString() + extension;
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }

    private String getContentType(String extension) {
        return switch (extension.toLowerCase()) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }

    private String extractKeyFromUrl(String fileUrl) {
        String[] parts = fileUrl.split(".amazonaws.com/");
        return parts.length > 1 ? parts[1] : "";
    }

    private Path createTempFile(String filename) {
        try {
            String extension = getFileExtension(filename);
            return Files.createTempFile("upload-", extension);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create temp file", e);
        }
    }
}
