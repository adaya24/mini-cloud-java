package com.minicloud.controller;

import com.minicloud.model.SecurityGroup;
import com.minicloud.model.Subnet;
import com.minicloud.model.Vpc;
import com.minicloud.service.NetworkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/networking")
@RequiredArgsConstructor
public class NetworkingController {
    private final NetworkingService networkingService;

    @GetMapping("/vpcs") public ResponseEntity<?> listVpcs() { return ResponseEntity.ok(networkingService.listVpcs()); }
    @PostMapping("/vpcs") public ResponseEntity<?> createVpc(@RequestBody Vpc req, Authentication auth) {
        try { if (auth != null) req.setOwner(auth.getName()); return ResponseEntity.ok(networkingService.createVpc(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/vpcs/{vpcId}") public ResponseEntity<?> deleteVpc(@PathVariable String vpcId) {
        try { networkingService.deleteVpc(vpcId); return ResponseEntity.ok(Map.of("message","VPC deleted")); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/subnets") public ResponseEntity<?> listSubnets(@RequestParam(required = false) String vpcId) {
        if (vpcId != null) return ResponseEntity.ok(networkingService.listSubnetsByVpc(vpcId));
        return ResponseEntity.ok(networkingService.listSubnets());
    }
    @PostMapping("/subnets") public ResponseEntity<?> createSubnet(@RequestBody Subnet req, Authentication auth) {
        try { if (auth != null) req.setOwner(auth.getName()); return ResponseEntity.ok(networkingService.createSubnet(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/subnets/{subnetId}") public ResponseEntity<?> deleteSubnet(@PathVariable String subnetId) {
        try { networkingService.deleteSubnet(subnetId); return ResponseEntity.ok(Map.of("message","Subnet deleted")); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/security-groups") public ResponseEntity<?> listSGs() { return ResponseEntity.ok(networkingService.listSecurityGroups()); }
    @PostMapping("/security-groups") public ResponseEntity<?> createSG(@RequestBody SecurityGroup req, Authentication auth) {
        try { if (auth != null) req.setOwner(auth.getName()); return ResponseEntity.ok(networkingService.createSecurityGroup(req)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/security-groups/{groupId}/rules") public ResponseEntity<?> updateRules(@PathVariable String groupId, @RequestBody Map<String, String> body) {
        try { return ResponseEntity.ok(networkingService.updateSecurityGroupRules(groupId, body.get("inbound"), body.get("outbound"))); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/security-groups/{groupId}") public ResponseEntity<?> deleteSG(@PathVariable String groupId) {
        try { networkingService.deleteSecurityGroup(groupId); return ResponseEntity.ok(Map.of("message","Security group deleted")); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/summary") public ResponseEntity<?> summary() { return ResponseEntity.ok(networkingService.getSummary()); }
}
