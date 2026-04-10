package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "ec2_instances")
@Data
@NoArgsConstructor
public class Ec2Instance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String instanceId; // i-xxxxxxxxxxxx
    private String instanceName;
    private String instanceType; // t2.micro, t3.small, etc.
    private String ami; // ami-xxxxxxxxxxxx
    private String state; // running, stopped, terminated, pending
    private String publicIp;
    private String privateIp;
    private String availabilityZone;
    private String keyPairName;
    private String securityGroup;
    private String vpcId;
    private String subnetId;
    private String dockerContainerId;
    private String platform; // Linux, Windows
    private int vcpus = 1;
    private int memoryGb = 1;
    private int storageGb = 8;
    private String owner;
    private LocalDateTime launchTime = LocalDateTime.now();
    private String userData;
}
