package com.minicloud.controller;

import com.minicloud.model.RdsInstance;
import com.minicloud.service.RdsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/rds")
@RequiredArgsConstructor
public class RdsController {
    private final RdsService rdsService;

    @GetMapping("/instances") public ResponseEntity<?> list() { return ResponseEntity.ok(rdsService.listInstances()); }
    @GetMapping("/instances/{dbInstanceId}") public ResponseEntity<?> get(@PathVariable String dbInstanceId) {
        return rdsService.getInstance(dbInstanceId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    @PostMapping("/instances") public ResponseEntity<?> create(@RequestBody RdsInstance req, Authentication auth) {
        try { if (auth != null) req.setOwner(auth.getName()); return ResponseEntity.ok(rdsService.createInstance(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/instances/{dbInstanceId}/start") public ResponseEntity<?> start(@PathVariable String dbInstanceId) {
        try { return ResponseEntity.ok(rdsService.startInstance(dbInstanceId)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/instances/{dbInstanceId}/stop") public ResponseEntity<?> stop(@PathVariable String dbInstanceId) {
        try { return ResponseEntity.ok(rdsService.stopInstance(dbInstanceId)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/instances/{dbInstanceId}") public ResponseEntity<?> delete(@PathVariable String dbInstanceId) {
        try { rdsService.deleteInstance(dbInstanceId); return ResponseEntity.ok(Map.of("message","Instance deleting: "+dbInstanceId)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/instances/{dbInstanceId}/metrics") public ResponseEntity<?> metrics(@PathVariable String dbInstanceId) {
        try { return ResponseEntity.ok(rdsService.getMetrics(dbInstanceId)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/summary") public ResponseEntity<?> summary() { return ResponseEntity.ok(rdsService.getSummary()); }
    @GetMapping("/db-classes") public ResponseEntity<?> dbClasses() { return ResponseEntity.ok(rdsService.getDbClasses()); }
    @GetMapping("/engine-versions") public ResponseEntity<?> engineVersions() { return ResponseEntity.ok(rdsService.getEngineVersions()); }
}
