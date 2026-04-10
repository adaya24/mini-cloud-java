package com.minicloud.controller;

import com.minicloud.model.S3Bucket;
import com.minicloud.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/s3")
@RequiredArgsConstructor
public class S3Controller {

    private final S3Service s3Service;

    @GetMapping("/buckets")
    public ResponseEntity<?> listBuckets() {
        return ResponseEntity.ok(s3Service.listBuckets());
    }

    @GetMapping("/buckets/{name}")
    public ResponseEntity<?> getBucket(@PathVariable String name) {
        return s3Service.getBucket(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/buckets")
    public ResponseEntity<?> createBucket(@RequestBody S3Bucket req, Authentication auth) {
        try {
            if (auth != null) req.setOwner(auth.getName());
            return ResponseEntity.ok(s3Service.createBucket(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/buckets/{name}")
    public ResponseEntity<?> updateBucket(@PathVariable String name, @RequestBody S3Bucket updates) {
        try {
            return ResponseEntity.ok(s3Service.updateBucket(name, updates));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/buckets/{name}")
    public ResponseEntity<?> deleteBucket(@PathVariable String name) {
        try {
            s3Service.deleteBucket(name);
            return ResponseEntity.ok(Map.of("message", "Bucket deleted: " + name));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/buckets/{name}/objects")
    public ResponseEntity<?> listObjects(@PathVariable String name) {
        try {
            return ResponseEntity.ok(s3Service.listObjects(name));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/buckets/{name}/objects")
    public ResponseEntity<?> uploadObject(
            @PathVariable String name,
            @RequestParam(value = "key", required = false) String key,
            @RequestParam("file") MultipartFile file,
            Authentication auth) {
        try {
            String owner = auth != null ? auth.getName() : "admin";
            return ResponseEntity.ok(s3Service.uploadObject(name, key, file, owner));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/buckets/{name}/objects/{key}")
    public ResponseEntity<byte[]> downloadObject(@PathVariable String name, @PathVariable String key) {
        try {
            byte[] data = s3Service.downloadObject(name, key);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + key + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/buckets/{name}/objects/{key}")
    public ResponseEntity<?> deleteObject(@PathVariable String name, @PathVariable String key) {
        try {
            s3Service.deleteObject(name, key);
            return ResponseEntity.ok(Map.of("message", "Object deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        return ResponseEntity.ok(s3Service.getSummary());
    }
}
