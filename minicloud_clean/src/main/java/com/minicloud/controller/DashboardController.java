package com.minicloud.controller;

import com.minicloud.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final Ec2Service ec2Service;
    private final S3Service s3Service;
    private final RdsService rdsService;
    private final NetworkingService networkingService;
    private final IamService iamService;

    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        Map<String, Object> data = new HashMap<>();
        data.put("ec2", ec2Service.getSummary());
        data.put("s3", s3Service.getSummary());
        data.put("rds", rdsService.getSummary());
        data.put("networking", networkingService.getSummary());
        data.put("iam", iamService.getUserStats());
        data.put("region", "us-east-1");
        data.put("accountId", "123456789012");
        return ResponseEntity.ok(data);
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "MiniCloud",
            "version", "1.0.0",
            "timestamp", System.currentTimeMillis()
        ));
    }
}
