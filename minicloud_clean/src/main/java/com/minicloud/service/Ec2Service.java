package com.minicloud.service;

import com.minicloud.model.Ec2Instance;
import com.minicloud.repository.Ec2InstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class Ec2Service {

    private final Ec2InstanceRepository instanceRepository;

    // Simulated CPU metrics per instance
    private final Map<String, Double> cpuMetrics = new ConcurrentHashMap<>();

    private static final Map<String, int[]> INSTANCE_TYPES = new LinkedHashMap<>() {{
        put("t2.micro",   new int[]{1, 1,   8});
        put("t2.small",   new int[]{1, 2,   20});
        put("t2.medium",  new int[]{2, 4,   40});
        put("t3.micro",   new int[]{2, 1,   8});
        put("t3.small",   new int[]{2, 2,   20});
        put("t3.medium",  new int[]{2, 4,   40});
        put("t3.large",   new int[]{2, 8,   80});
        put("m5.large",   new int[]{2, 8,   80});
        put("m5.xlarge",  new int[]{4, 16,  160});
        put("c5.large",   new int[]{2, 4,   50});
        put("c5.xlarge",  new int[]{4, 8,   100});
        put("r5.large",   new int[]{2, 16,  80});
    }};

    public List<String> getInstanceTypes() {
        return new ArrayList<>(INSTANCE_TYPES.keySet());
    }

    public Ec2Instance launchInstance(Ec2Instance req) {
        Ec2Instance instance = new Ec2Instance();
        instance.setInstanceId(generateInstanceId());
        instance.setInstanceName(req.getInstanceName() != null ? req.getInstanceName() : "instance-" + System.currentTimeMillis());
        instance.setInstanceType(req.getInstanceType() != null ? req.getInstanceType() : "t2.micro");
        instance.setAmi(req.getAmi() != null ? req.getAmi() : generateAmiId());
        instance.setState("pending");
        instance.setPublicIp(generatePublicIp());
        instance.setPrivateIp(generatePrivateIp());
        instance.setAvailabilityZone(req.getAvailabilityZone() != null ? req.getAvailabilityZone() : "us-east-1a");
        instance.setKeyPairName(req.getKeyPairName());
        instance.setSecurityGroup(req.getSecurityGroup() != null ? req.getSecurityGroup() : "sg-default");
        instance.setVpcId(req.getVpcId() != null ? req.getVpcId() : "vpc-default");
        instance.setPlatform(req.getPlatform() != null ? req.getPlatform() : "Linux");
        instance.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        instance.setLaunchTime(LocalDateTime.now());

        // Set specs from instance type
        int[] specs = INSTANCE_TYPES.getOrDefault(instance.getInstanceType(), new int[]{1, 1, 8});
        instance.setVcpus(specs[0]);
        instance.setMemoryGb(specs[1]);
        instance.setStorageGb(specs[2]);

        Ec2Instance saved = instanceRepository.save(instance);

        // Simulate async state transition to running
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                saved.setState("running");
                instanceRepository.save(saved);
                cpuMetrics.put(saved.getInstanceId(), 5.0 + Math.random() * 30);
                log.info("Instance {} is now running", saved.getInstanceId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

        return saved;
    }

    public List<Ec2Instance> getAllInstances() {
        // Update CPU metrics with random fluctuation
        instanceRepository.findByState("running").forEach(inst -> {
            double current = cpuMetrics.getOrDefault(inst.getInstanceId(), 10.0);
            double next = Math.max(1.0, Math.min(95.0, current + (Math.random() - 0.5) * 10));
            cpuMetrics.put(inst.getInstanceId(), next);
        });
        return instanceRepository.findAll();
    }

    public Optional<Ec2Instance> getInstance(String instanceId) {
        return instanceRepository.findByInstanceId(instanceId);
    }

    public Ec2Instance startInstance(String instanceId) {
        return instanceRepository.findByInstanceId(instanceId).map(inst -> {
            if ("stopped".equals(inst.getState())) {
                inst.setState("pending");
                Ec2Instance saved = instanceRepository.save(inst);
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        saved.setState("running");
                        instanceRepository.save(saved);
                        cpuMetrics.put(instanceId, 5.0 + Math.random() * 20);
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }).start();
                return saved;
            }
            return inst;
        }).orElseThrow(() -> new RuntimeException("Instance not found: " + instanceId));
    }

    public Ec2Instance stopInstance(String instanceId) {
        return instanceRepository.findByInstanceId(instanceId).map(inst -> {
            if ("running".equals(inst.getState())) {
                inst.setState("stopping");
                Ec2Instance saved = instanceRepository.save(inst);
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        saved.setState("stopped");
                        instanceRepository.save(saved);
                        cpuMetrics.remove(instanceId);
                    } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }).start();
                return saved;
            }
            return inst;
        }).orElseThrow(() -> new RuntimeException("Instance not found: " + instanceId));
    }

    public Ec2Instance rebootInstance(String instanceId) {
        return instanceRepository.findByInstanceId(instanceId).map(inst -> {
            inst.setState("rebooting");
            Ec2Instance saved = instanceRepository.save(inst);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    saved.setState("running");
                    instanceRepository.save(saved);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
            return saved;
        }).orElseThrow(() -> new RuntimeException("Instance not found: " + instanceId));
    }

    public void terminateInstance(String instanceId) {
        instanceRepository.findByInstanceId(instanceId).ifPresent(inst -> {
            inst.setState("terminated");
            instanceRepository.save(inst);
            cpuMetrics.remove(instanceId);
        });
    }

    public Map<String, Object> getInstanceMetrics(String instanceId) {
        Map<String, Object> metrics = new HashMap<>();
        Ec2Instance inst = instanceRepository.findByInstanceId(instanceId)
                .orElseThrow(() -> new RuntimeException("Instance not found"));

        boolean running = "running".equals(inst.getState());
        double cpu = running ? cpuMetrics.getOrDefault(instanceId, 5.0) : 0.0;
        metrics.put("instanceId", instanceId);
        metrics.put("cpuPercent", Math.round(cpu * 10.0) / 10.0);
        metrics.put("networkIn", running ? (long)(Math.random() * 50000) : 0L);
        metrics.put("networkOut", running ? (long)(Math.random() * 30000) : 0L);
        metrics.put("diskReadOps", running ? (long)(Math.random() * 1000) : 0L);
        metrics.put("diskWriteOps", running ? (long)(Math.random() * 800) : 0L);
        metrics.put("memoryPercent", running ? Math.round((Math.random() * 60 + 20) * 10) / 10.0 : 0.0);
        metrics.put("state", inst.getState());
        return metrics;
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> s = new HashMap<>();
        s.put("total", instanceRepository.count());
        s.put("running", instanceRepository.countByState("running"));
        s.put("stopped", instanceRepository.countByState("stopped"));
        s.put("terminated", instanceRepository.countByState("terminated"));
        s.put("pending", instanceRepository.countByState("pending"));
        return s;
    }

    public List<String> getAvailabilityZones() {
        return Arrays.asList("us-east-1a", "us-east-1b", "us-east-1c",
                "us-west-2a", "us-west-2b", "eu-west-1a", "ap-south-1a");
    }

    public List<Map<String, String>> getAmiList() {
        List<Map<String, String>> amis = new ArrayList<>();
        String[][] amiData = {
            {"ami-0abcdef1234567890", "Amazon Linux 2 Kernel 5.10", "Linux", "Free tier eligible"},
            {"ami-0xyz9876543210abc", "Ubuntu Server 22.04 LTS", "Linux", "Free tier eligible"},
            {"ami-0def1234567890abc", "Ubuntu Server 20.04 LTS", "Linux", "Free tier eligible"},
            {"ami-0123456789abcdef0", "Red Hat Enterprise Linux 9", "Linux", ""},
            {"ami-0abcdef0123456789", "Debian 11 (Bullseye)", "Linux", ""},
            {"ami-0987654321abcdef0", "Windows Server 2022 Base", "Windows", ""},
            {"ami-0fedcba9876543210", "CentOS Stream 9", "Linux", ""},
        };
        for (String[] a : amiData) {
            Map<String, String> ami = new LinkedHashMap<>();
            ami.put("id", a[0]);
            ami.put("name", a[1]);
            ami.put("platform", a[2]);
            ami.put("note", a[3]);
            amis.add(ami);
        }
        return amis;
    }

    private String generateInstanceId() {
        return "i-" + UUID.randomUUID().toString().replace("-", "").substring(0, 17);
    }

    private String generateAmiId() {
        return "ami-" + UUID.randomUUID().toString().replace("-", "").substring(0, 17);
    }

    private String generatePublicIp() {
        return String.format("%d.%d.%d.%d",
                54 + (int)(Math.random() * 10),
                (int)(Math.random() * 255),
                (int)(Math.random() * 255),
                1 + (int)(Math.random() * 253));
    }

    private String generatePrivateIp() {
        return String.format("10.0.%d.%d",
                (int)(Math.random() * 255),
                1 + (int)(Math.random() * 253));
    }
}
