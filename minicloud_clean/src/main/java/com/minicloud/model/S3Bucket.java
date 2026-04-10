package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "s3_buckets")
@Data
@NoArgsConstructor
public class S3Bucket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bucketName;

    private String region = "us-east-1";
    private String accessControl = "PRIVATE"; // PRIVATE, PUBLIC_READ, PUBLIC_READ_WRITE
    private boolean versioningEnabled = false;
    private boolean encryptionEnabled = false;
    private boolean websiteEnabled = false;
    private String owner;
    private long sizeBytes = 0;
    private int objectCount = 0;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String storageClass = "STANDARD";
}
