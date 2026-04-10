package com.minicloud.controller;

import com.minicloud.model.IamUser;
import com.minicloud.security.JwtUtil;
import com.minicloud.service.IamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IamService iamService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username and password required"));
        }

        return iamService.authenticate(username, password)
                .map(user -> {
                    String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
                    Map<String, Object> resp = new HashMap<>();
                    resp.put("token", token);
                    resp.put("username", user.getUsername());
                    resp.put("role", user.getRole());
                    resp.put("email", user.getEmail());
                    resp.put("accountId", user.getAccountId());
                    return ResponseEntity.ok(resp);
                })
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            String username = jwtUtil.extractUsername(token);
            return iamService.getUserByUsername(username)
                    .map(user -> {
                        Map<String, Object> resp = new HashMap<>();
                        resp.put("username", user.getUsername());
                        resp.put("email", user.getEmail());
                        resp.put("role", user.getRole());
                        resp.put("accountId", user.getAccountId());
                        resp.put("status", user.getStatus());
                        resp.put("permissions", user.getPermissions());
                        return ResponseEntity.ok(resp);
                    })
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid token"));
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validate(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        boolean valid = token != null && jwtUtil.validateToken(token);
        return ResponseEntity.ok(Map.of("valid", valid));
    }
}
