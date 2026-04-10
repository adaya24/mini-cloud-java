package com.minicloud.controller;

import com.minicloud.model.Ec2Instance;
import com.minicloud.service.Ec2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ec2")
@RequiredArgsConstructor
public class Ec2Controller {

    private final Ec2Service ec2Service;

    @GetMapping("/instances")
    public ResponseEntity<?> listInstances() {
        return ResponseEntity.ok(ec2Service.getAllInstances());
    }

    @GetMapping("/instances/{instanceId}")
    public ResponseEntity<?> getInstance(@PathVariable String instanceId) {
        return ec2Service.getInstance(instanceId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/instances")
    public ResponseEntity<?> launchInstance(@RequestBody Ec2Instance req, Authentication auth) {
        try {
            if (auth != null) req.setOwner(auth.getName());
            return ResponseEntity.ok(ec2Service.launchInstance(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/instances/{instanceId}/start")
    public ResponseEntity<?> startInstance(@PathVariable String instanceId) {
        try {
            return ResponseEntity.ok(ec2Service.startInstance(instanceId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/instances/{instanceId}/stop")
    public ResponseEntity<?> stopInstance(@PathVariable String instanceId) {
        try {
            return ResponseEntity.ok(ec2Service.stopInstance(instanceId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/instances/{instanceId}/reboot")
    public ResponseEntity<?> rebootInstance(@PathVariable String instanceId) {
        try {
            return ResponseEntity.ok(ec2Service.rebootInstance(instanceId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/instances/{instanceId}")
    public ResponseEntity<?> terminateInstance(@PathVariable String instanceId) {
        try {
            ec2Service.terminateInstance(instanceId);
            return ResponseEntity.ok(Map.of("message", "Instance terminated: " + instanceId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/instances/{instanceId}/metrics")
    public ResponseEntity<?> getMetrics(@PathVariable String instanceId) {
        try {
            return ResponseEntity.ok(ec2Service.getInstanceMetrics(instanceId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        return ResponseEntity.ok(ec2Service.getSummary());
    }

    @GetMapping("/instance-types")
    public ResponseEntity<?> instanceTypes() {
        return ResponseEntity.ok(ec2Service.getInstanceTypes());
    }

    @GetMapping("/amis")
    public ResponseEntity<?> amis() {
        return ResponseEntity.ok(ec2Service.getAmiList());
    }

    @GetMapping("/availability-zones")
    public ResponseEntity<?> azs() {
        return ResponseEntity.ok(ec2Service.getAvailabilityZones());
    }
}
