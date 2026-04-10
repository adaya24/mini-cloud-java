package com.minicloud.controller;

import com.minicloud.model.IamPolicy;
import com.minicloud.model.IamUser;
import com.minicloud.service.IamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/iam")
@RequiredArgsConstructor
public class IamController {

    private final IamService iamService;

    // === USERS ===

    @GetMapping("/users")
    public ResponseEntity<?> listUsers() {
        return ResponseEntity.ok(iamService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return iamService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody IamUser user) {
        try {
            if (iamService.userExists(user.getUsername())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Username already exists"));
            }
            return ResponseEntity.ok(iamService.createUser(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody IamUser user) {
        try {
            return ResponseEntity.ok(iamService.updateUser(id, user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            iamService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "User deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/users/stats")
    public ResponseEntity<?> userStats() {
        return ResponseEntity.ok(iamService.getUserStats());
    }

    // === POLICIES ===

    @GetMapping("/policies")
    public ResponseEntity<?> listPolicies() {
        return ResponseEntity.ok(iamService.getAllPolicies());
    }

    @GetMapping("/policies/{id}")
    public ResponseEntity<?> getPolicy(@PathVariable Long id) {
        return iamService.getPolicyById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/policies")
    public ResponseEntity<?> createPolicy(@RequestBody IamPolicy policy) {
        try {
            return ResponseEntity.ok(iamService.createPolicy(policy));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/policies/{id}")
    public ResponseEntity<?> updatePolicy(@PathVariable Long id, @RequestBody IamPolicy policy) {
        try {
            return ResponseEntity.ok(iamService.updatePolicy(id, policy));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/policies/{id}")
    public ResponseEntity<?> deletePolicy(@PathVariable Long id) {
        try {
            iamService.deletePolicy(id);
            return ResponseEntity.ok(Map.of("message", "Policy deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
