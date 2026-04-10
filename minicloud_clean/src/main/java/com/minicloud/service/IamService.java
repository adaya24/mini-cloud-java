package com.minicloud.service;

import com.minicloud.model.IamPolicy;
import com.minicloud.model.IamUser;
import com.minicloud.repository.IamUserRepository;
import com.minicloud.repository.IamPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class IamService {

    private final IamUserRepository userRepository;
    private final IamPolicyRepository policyRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ===== USER MANAGEMENT =====

    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public IamUser createUser(IamUser user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setAccountId(generateAccountId());
        user.setCreatedAt(LocalDateTime.now());

        // Default permissions based on role
        if ("ADMIN".equals(user.getRole())) {
            user.setPermissions(Arrays.asList(
                "ec2:*", "s3:*", "rds:*", "iam:*", "vpc:*"
            ));
        } else {
            user.setPermissions(Arrays.asList(
                "ec2:DescribeInstances", "s3:GetObject", "s3:ListBuckets"
            ));
        }
        return userRepository.save(user);
    }

    public Optional<IamUser> authenticate(String username, String rawPassword) {
        Optional<IamUser> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && passwordEncoder.matches(rawPassword, userOpt.get().getPassword())) {
            IamUser user = userOpt.get();
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public List<IamUser> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<IamUser> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<IamUser> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional
    public IamUser updateUser(Long id, IamUser updated) {
        return userRepository.findById(id).map(user -> {
            if (updated.getEmail() != null) user.setEmail(updated.getEmail());
            if (updated.getRole() != null) user.setRole(updated.getRole());
            if (updated.getStatus() != null) user.setStatus(updated.getStatus());
            if (updated.getPassword() != null && !updated.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(updated.getPassword()));
            }
            return userRepository.save(user);
        }).orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public Map<String, Object> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        List<IamUser> all = userRepository.findAll();
        stats.put("totalUsers", all.size());
        stats.put("activeUsers", all.stream().filter(u -> "ACTIVE".equals(u.getStatus())).count());
        stats.put("adminUsers", all.stream().filter(u -> "ADMIN".equals(u.getRole())).count());
        stats.put("developerUsers", all.stream().filter(u -> "DEVELOPER".equals(u.getRole())).count());
        return stats;
    }

    // ===== POLICY MANAGEMENT =====

    public IamPolicy createPolicy(IamPolicy policy) {
        policy.setCreatedAt(LocalDateTime.now());
        return policyRepository.save(policy);
    }

    public List<IamPolicy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Optional<IamPolicy> getPolicyById(Long id) {
        return policyRepository.findById(id);
    }

    public IamPolicy updatePolicy(Long id, IamPolicy updated) {
        return policyRepository.findById(id).map(policy -> {
            if (updated.getDescription() != null) policy.setDescription(updated.getDescription());
            if (updated.getActions() != null) policy.setActions(updated.getActions());
            if (updated.getResources() != null) policy.setResources(updated.getResources());
            if (updated.getEffect() != null) policy.setEffect(updated.getEffect());
            return policyRepository.save(policy);
        }).orElseThrow(() -> new RuntimeException("Policy not found: " + id));
    }

    public void deletePolicy(Long id) {
        policyRepository.deleteById(id);
    }

    public void seedDefaultPolicies() {
        if (policyRepository.count() == 0) {
            String[][] defaults = {
                {"AdministratorAccess", "Full access to all services", "*", "Allow", "*", "AWS_MANAGED"},
                {"EC2FullAccess", "Full EC2 access", "EC2", "Allow", "ec2:*", "AWS_MANAGED"},
                {"S3ReadOnly", "Read-only access to S3", "S3", "Allow", "s3:GetObject,s3:ListBuckets", "AWS_MANAGED"},
                {"S3FullAccess", "Full S3 access", "S3", "Allow", "s3:*", "AWS_MANAGED"},
                {"RDSFullAccess", "Full RDS access", "RDS", "Allow", "rds:*", "AWS_MANAGED"},
                {"IAMReadOnly", "Read-only IAM access", "IAM", "Allow", "iam:List*,iam:Get*", "AWS_MANAGED"},
                {"VPCFullAccess", "Full VPC access", "VPC", "Allow", "vpc:*", "AWS_MANAGED"},
            };
            for (String[] d : defaults) {
                IamPolicy p = new IamPolicy();
                p.setPolicyName(d[0]);
                p.setDescription(d[1]);
                p.setService(d[2]);
                p.setEffect(d[3]);
                p.setActions(d[4]);
                p.setResources("*");
                p.setPolicyType(d[5]);
                policyRepository.save(p);
            }
        }
    }

    // ===== HELPERS =====

    private String generateAccountId() {
        return String.format("%012d", (long)(Math.random() * 999999999999L));
    }
}
