package com.minicloud.service;

import com.minicloud.model.RdsInstance;
import com.minicloud.repository.RdsInstanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RdsService {

    private final RdsInstanceRepository rdsRepository;

    private static final Map<String, int[]> DB_CLASSES = new LinkedHashMap<>() {{
        put("db.t3.micro",   new int[]{2, 1});
        put("db.t3.small",   new int[]{2, 2});
        put("db.t3.medium",  new int[]{2, 4});
        put("db.t3.large",   new int[]{2, 8});
        put("db.m5.large",   new int[]{2, 8});
        put("db.m5.xlarge",  new int[]{4, 16});
        put("db.r5.large",   new int[]{2, 16});
        put("db.r5.xlarge",  new int[]{4, 32});
    }};

    private static final Map<String, String[]> ENGINE_VERSIONS = new LinkedHashMap<>() {{
        put("mysql",    new String[]{"8.0.35", "8.0.32", "5.7.44"});
        put("postgres", new String[]{"15.4", "14.9", "13.12"});
        put("mariadb",  new String[]{"10.11.5", "10.6.14", "10.5.22"});
        put("oracle-se2", new String[]{"19.0.0.0.ru-2023-07"});
        put("sqlserver-ex", new String[]{"15.00.4316.3.v1"});
    }};

    public List<String> getDbClasses() { return new ArrayList<>(DB_CLASSES.keySet()); }
    public Map<String, String[]> getEngineVersions() { return ENGINE_VERSIONS; }

    public RdsInstance createInstance(RdsInstance req) {
        RdsInstance inst = new RdsInstance();
        inst.setDbInstanceId(req.getDbInstanceId() != null ? req.getDbInstanceId() : "db-" + UUID.randomUUID().toString().substring(0,8).toUpperCase());
        inst.setDbInstanceClass(req.getDbInstanceClass() != null ? req.getDbInstanceClass() : "db.t3.micro");
        inst.setEngine(req.getEngine() != null ? req.getEngine() : "mysql");
        String[] versions = ENGINE_VERSIONS.getOrDefault(inst.getEngine(), new String[]{"8.0.35"});
        inst.setEngineVersion(req.getEngineVersion() != null ? req.getEngineVersion() : versions[0]);
        inst.setDbName(req.getDbName() != null ? req.getDbName() : "mydb");
        inst.setMasterUsername(req.getMasterUsername() != null ? req.getMasterUsername() : "admin");
        inst.setStatus("creating");
        inst.setAllocatedStorage(req.getAllocatedStorage() > 0 ? req.getAllocatedStorage() : 20);
        inst.setMultiAz(req.isMultiAz());
        inst.setPubliclyAccessible(req.isPubliclyAccessible());
        inst.setVpcId(req.getVpcId() != null ? req.getVpcId() : "vpc-default");
        inst.setAvailabilityZone(req.getAvailabilityZone() != null ? req.getAvailabilityZone() : "us-east-1a");
        inst.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        inst.setCreatedAt(LocalDateTime.now());
        inst.setLastModified(LocalDateTime.now());

        int port = switch (inst.getEngine()) {
            case "postgres" -> 5432;
            case "oracle-se2" -> 1521;
            case "sqlserver-ex" -> 1433;
            default -> 3306;
        };
        inst.setPort(port);
        inst.setEndpoint(inst.getDbInstanceId().toLowerCase() + ".crxxxxxxxxxx.us-east-1.rds.minicloud.local");

        RdsInstance saved = rdsRepository.save(inst);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
                saved.setStatus("available");
                saved.setLastModified(LocalDateTime.now());
                rdsRepository.save(saved);
                log.info("RDS instance {} is now available", saved.getDbInstanceId());
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }).start();

        return saved;
    }

    public List<RdsInstance> listInstances() { return rdsRepository.findAll(); }

    public Optional<RdsInstance> getInstance(String dbInstanceId) {
        return rdsRepository.findByDbInstanceId(dbInstanceId);
    }

    public RdsInstance stopInstance(String dbInstanceId) {
        return rdsRepository.findByDbInstanceId(dbInstanceId).map(inst -> {
            inst.setStatus("stopping");
            RdsInstance saved = rdsRepository.save(inst);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    saved.setStatus("stopped");
                    rdsRepository.save(saved);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
            return saved;
        }).orElseThrow(() -> new RuntimeException("DB instance not found"));
    }

    public RdsInstance startInstance(String dbInstanceId) {
        return rdsRepository.findByDbInstanceId(dbInstanceId).map(inst -> {
            inst.setStatus("starting");
            RdsInstance saved = rdsRepository.save(inst);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    saved.setStatus("available");
                    rdsRepository.save(saved);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
            return saved;
        }).orElseThrow(() -> new RuntimeException("DB instance not found"));
    }

    public void deleteInstance(String dbInstanceId) {
        rdsRepository.findByDbInstanceId(dbInstanceId).ifPresent(inst -> {
            inst.setStatus("deleting");
            rdsRepository.save(inst);
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    rdsRepository.delete(inst);
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
        });
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> s = new HashMap<>();
        s.put("total", rdsRepository.count());
        s.put("available", rdsRepository.countByStatus("available"));
        s.put("stopped", rdsRepository.countByStatus("stopped"));
        s.put("creating", rdsRepository.countByStatus("creating"));
        return s;
    }

    public Map<String, Object> getMetrics(String dbInstanceId) {
        RdsInstance inst = rdsRepository.findByDbInstanceId(dbInstanceId)
                .orElseThrow(() -> new RuntimeException("Not found"));
        boolean running = "available".equals(inst.getStatus());
        Map<String, Object> m = new HashMap<>();
        m.put("connections", running ? (int)(Math.random() * 50) : 0);
        m.put("cpuPercent", running ? Math.round(Math.random() * 40 * 10) / 10.0 : 0.0);
        m.put("freeStorageGb", running ? Math.round((inst.getAllocatedStorage() * 0.6 + Math.random() * inst.getAllocatedStorage() * 0.3) * 10) / 10.0 : inst.getAllocatedStorage());
        m.put("readOps", running ? (long)(Math.random() * 500) : 0L);
        m.put("writeOps", running ? (long)(Math.random() * 300) : 0L);
        m.put("networkThroughput", running ? (long)(Math.random() * 10000) : 0L);
        return m;
    }
}
