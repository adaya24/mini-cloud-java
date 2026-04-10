package com.minicloud.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "security_groups")
@Data
@NoArgsConstructor
public class SecurityGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String groupId;
    private String groupName;
    private String description;
    private String vpcId;

    @Column(length = 4000)
    private String inboundRulesJson;

    @Column(length = 4000)
    private String outboundRulesJson;

    private String owner;
    private LocalDateTime createdAt = LocalDateTime.now();
}
