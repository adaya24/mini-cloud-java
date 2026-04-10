package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "iam_policies")
@Data
@NoArgsConstructor
public class IamPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String policyName;

    private String description;
    private String service; // EC2, S3, RDS, etc.
    private String effect; // Allow / Deny

    @Column(length = 2000)
    private String actions; // comma-separated

    @Column(length = 2000)
    private String resources;

    private String policyType = "CUSTOM"; // AWS_MANAGED, CUSTOM
    private LocalDateTime createdAt = LocalDateTime.now();
}
