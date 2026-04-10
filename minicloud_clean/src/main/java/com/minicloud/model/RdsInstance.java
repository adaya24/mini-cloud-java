package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "rds_instances")
@Data
@NoArgsConstructor
public class RdsInstance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String dbInstanceId;
    private String dbInstanceClass; // db.t3.micro etc.
    private String engine; // mysql, postgres, mariadb
    private String engineVersion;
    private String dbName;
    private String masterUsername;
    private String status; // available, creating, stopped
    private String endpoint;
    private int port;
    private int allocatedStorage;
    private boolean multiAz = false;
    private boolean publiclyAccessible = false;
    private String vpcId;
    private String availabilityZone;
    private String owner;
    private String dockerContainerId;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime lastModified = LocalDateTime.now();
}
