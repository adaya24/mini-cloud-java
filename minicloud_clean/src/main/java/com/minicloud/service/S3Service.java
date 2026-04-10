package com.minicloud.service;

import com.minicloud.model.S3Bucket;
import com.minicloud.model.S3Object;
import com.minicloud.repository.S3BucketRepository;
import com.minicloud.repository.S3ObjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3Service {

    private final S3BucketRepository bucketRepository;
    private final S3ObjectRepository objectRepository;

    @Value("${minicloud.s3.storage-path:./minicloud-storage}")
    private String storagePath;

    // ===== BUCKET OPERATIONS =====

    public S3Bucket createBucket(S3Bucket req) {
        if (bucketRepository.existsByBucketName(req.getBucketName())) {
            throw new RuntimeException("Bucket already exists: " + req.getBucketName());
        }
        validateBucketName(req.getBucketName());

        S3Bucket bucket = new S3Bucket();
        bucket.setBucketName(req.getBucketName());
        bucket.setRegion(req.getRegion() != null ? req.getRegion() : "us-east-1");
        bucket.setAccessControl(req.getAccessControl() != null ? req.getAccessControl() : "PRIVATE");
        bucket.setVersioningEnabled(req.isVersioningEnabled());
        bucket.setEncryptionEnabled(req.isEncryptionEnabled());
        bucket.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        bucket.setCreatedAt(LocalDateTime.now());

        // Create physical directory
        try {
            Path dir = Paths.get(storagePath, bucket.getBucketName());
            Files.createDirectories(dir);
        } catch (IOException e) {
            log.warn("Could not create storage directory: {}", e.getMessage());
        }

        return bucketRepository.save(bucket);
    }

    public List<S3Bucket> listBuckets() {
        return bucketRepository.findAll();
    }

    public Optional<S3Bucket> getBucket(String name) {
        return bucketRepository.findByBucketName(name);
    }

    public S3Bucket updateBucket(String name, S3Bucket updates) {
        return bucketRepository.findByBucketName(name).map(b -> {
            if (updates.getAccessControl() != null) b.setAccessControl(updates.getAccessControl());
            b.setVersioningEnabled(updates.isVersioningEnabled());
            b.setEncryptionEnabled(updates.isEncryptionEnabled());
            b.setWebsiteEnabled(updates.isWebsiteEnabled());
            return bucketRepository.save(b);
        }).orElseThrow(() -> new RuntimeException("Bucket not found: " + name));
    }

    public void deleteBucket(String name) {
        S3Bucket bucket = bucketRepository.findByBucketName(name)
                .orElseThrow(() -> new RuntimeException("Bucket not found: " + name));

        long count = objectRepository.countByBucketName(name);
        if (count > 0) {
            throw new RuntimeException("Bucket is not empty. Delete all objects first.");
        }

        bucketRepository.delete(bucket);

        try {
            Path dir = Paths.get(storagePath, name);
            if (Files.exists(dir)) {
                Files.walk(dir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        } catch (IOException e) {
            log.warn("Could not delete storage directory: {}", e.getMessage());
        }
    }

    // ===== OBJECT OPERATIONS =====

    public S3Object uploadObject(String bucketName, String key, MultipartFile file, String owner) throws IOException {
        bucketRepository.findByBucketName(bucketName)
                .orElseThrow(() -> new RuntimeException("Bucket not found: " + bucketName));

        String sanitizedKey = key != null ? key : file.getOriginalFilename();

        Path bucketDir = Paths.get(storagePath, bucketName);
        Files.createDirectories(bucketDir);

        String storedName = UUID.randomUUID() + "_" + sanitizedKey.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path filePath = bucketDir.resolve(storedName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Delete existing object with same key
        objectRepository.findByBucketNameAndObjectKey(bucketName, sanitizedKey)
                .ifPresent(old -> {
                    try { Files.deleteIfExists(Paths.get(old.getStoragePath())); } catch (IOException ignored) {}
                    objectRepository.delete(old);
                });

        S3Object obj = new S3Object();
        obj.setBucketName(bucketName);
        obj.setObjectKey(sanitizedKey);
        obj.setOriginalFileName(file.getOriginalFilename());
        obj.setContentType(file.getContentType());
        obj.setSizeBytes(file.getSize());
        obj.setStoragePath(filePath.toString());
        obj.setEtag(UUID.randomUUID().toString().replace("-", ""));
        obj.setOwner(owner != null ? owner : "admin");
        obj.setLastModified(LocalDateTime.now());

        S3Object saved = objectRepository.save(obj);

        // Update bucket stats
        bucketRepository.findByBucketName(bucketName).ifPresent(b -> {
            b.setSizeBytes(b.getSizeBytes() + file.getSize());
            b.setObjectCount((int) objectRepository.countByBucketName(bucketName));
            bucketRepository.save(b);
        });

        return saved;
    }

    public List<S3Object> listObjects(String bucketName) {
        bucketRepository.findByBucketName(bucketName)
                .orElseThrow(() -> new RuntimeException("Bucket not found: " + bucketName));
        return objectRepository.findByBucketName(bucketName);
    }

    public byte[] downloadObject(String bucketName, String key) throws IOException {
        S3Object obj = objectRepository.findByBucketNameAndObjectKey(bucketName, key)
                .orElseThrow(() -> new RuntimeException("Object not found: " + key));
        return Files.readAllBytes(Paths.get(obj.getStoragePath()));
    }

    public void deleteObject(String bucketName, String key) {
        objectRepository.findByBucketNameAndObjectKey(bucketName, key).ifPresent(obj -> {
            try { Files.deleteIfExists(Paths.get(obj.getStoragePath())); } catch (IOException ignored) {}
            objectRepository.delete(obj);

            bucketRepository.findByBucketName(bucketName).ifPresent(b -> {
                b.setSizeBytes(Math.max(0, b.getSizeBytes() - obj.getSizeBytes()));
                b.setObjectCount(Math.max(0, b.getObjectCount() - 1));
                bucketRepository.save(b);
            });
        });
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> s = new HashMap<>();
        List<S3Bucket> buckets = bucketRepository.findAll();
        long totalSize = buckets.stream().mapToLong(S3Bucket::getSizeBytes).sum();
        long totalObjects = buckets.stream().mapToLong(S3Bucket::getObjectCount).sum();
        s.put("bucketCount", buckets.size());
        s.put("totalObjects", totalObjects);
        s.put("totalSizeBytes", totalSize);
        s.put("totalSizeMb", Math.round(totalSize / 1024.0 / 1024.0 * 100) / 100.0);
        return s;
    }

    public String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    private void validateBucketName(String name) {
        if (name == null || name.length() < 3 || name.length() > 63) {
            throw new RuntimeException("Bucket name must be 3-63 characters");
        }
        if (!name.matches("[a-z0-9][a-z0-9\\-]*[a-z0-9]") && name.length() > 1) {
            throw new RuntimeException("Bucket name must be lowercase alphanumeric and hyphens only");
        }
    }
}
