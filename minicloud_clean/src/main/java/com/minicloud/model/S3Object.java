package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "s3_objects")
@Data
@NoArgsConstructor
public class S3Object {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bucketName;
    private String objectKey;
    private String originalFileName;
    private String contentType;
    private long sizeBytes;
    private String storagePath;
    private String etag;
    private String storageClass = "STANDARD";
    private String owner;
    private LocalDateTime lastModified = LocalDateTime.now();
    private boolean isPublic = false;
}
