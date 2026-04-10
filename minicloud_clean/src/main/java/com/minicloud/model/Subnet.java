package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "subnets")
@Data
@NoArgsConstructor
public class Subnet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String subnetId;
    private String subnetName;
    private String vpcId;
    private String cidrBlock;
    private String availabilityZone;
    private String state = "available";
    private int availableIps = 251;
    private boolean isPublic = false;
    private String owner;
    private LocalDateTime createdAt = LocalDateTime.now();
}
