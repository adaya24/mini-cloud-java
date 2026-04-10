package com.minicloud.service;

import com.minicloud.model.SecurityGroup;
import com.minicloud.model.Subnet;
import com.minicloud.model.Vpc;
import com.minicloud.repository.SecurityGroupRepository;
import com.minicloud.repository.SubnetRepository;
import com.minicloud.repository.VpcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class NetworkingService {

    private final VpcRepository vpcRepository;
    private final SubnetRepository subnetRepository;
    private final SecurityGroupRepository securityGroupRepository;

    // ===== VPC =====

    public Vpc createVpc(Vpc req) {
        Vpc vpc = new Vpc();
        vpc.setVpcId(generateVpcId());
        vpc.setVpcName(req.getVpcName() != null ? req.getVpcName() : "my-vpc");
        vpc.setCidrBlock(req.getCidrBlock() != null ? req.getCidrBlock() : "10.0.0.0/16");
        vpc.setState("available");
        vpc.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        vpc.setRegion(req.getRegion() != null ? req.getRegion() : "us-east-1");
        vpc.setDefault(false);
        vpc.setCreatedAt(LocalDateTime.now());
        return vpcRepository.save(vpc);
    }

    public List<Vpc> listVpcs() { return vpcRepository.findAll(); }

    public Optional<Vpc> getVpc(String vpcId) { return vpcRepository.findByVpcId(vpcId); }

    public void deleteVpc(String vpcId) {
        vpcRepository.findByVpcId(vpcId).ifPresent(vpc -> {
            if (vpc.isDefault()) throw new RuntimeException("Cannot delete default VPC");
            List<Subnet> subnets = subnetRepository.findByVpcId(vpcId);
            if (!subnets.isEmpty()) throw new RuntimeException("VPC has subnets. Delete subnets first.");
            vpcRepository.delete(vpc);
        });
    }

    public void seedDefaultVpc() {
        if (vpcRepository.count() == 0) {
            Vpc def = new Vpc();
            def.setVpcId("vpc-00000000000000001");
            def.setVpcName("default");
            def.setCidrBlock("172.31.0.0/16");
            def.setState("available");
            def.setDefault(true);
            def.setOwner("admin");
            def.setRegion("us-east-1");
            Vpc saved = vpcRepository.save(def);

            // Add default subnets
            String[] azs = {"us-east-1a", "us-east-1b", "us-east-1c"};
            String[] cidrs = {"172.31.0.0/20", "172.31.16.0/20", "172.31.32.0/20"};
            for (int i = 0; i < azs.length; i++) {
                Subnet s = new Subnet();
                s.setSubnetId(generateSubnetId());
                s.setSubnetName("default-subnet-" + azs[i]);
                s.setVpcId(saved.getVpcId());
                s.setCidrBlock(cidrs[i]);
                s.setAvailabilityZone(azs[i]);
                s.setState("available");
                s.setPublic(true);
                s.setAvailableIps(4091);
                s.setOwner("admin");
                subnetRepository.save(s);
            }

            // Default security group
            SecurityGroup sg = new SecurityGroup();
            sg.setGroupId("sg-00000000000000001");
            sg.setGroupName("default");
            sg.setDescription("Default security group");
            sg.setVpcId(saved.getVpcId());
            sg.setOwner("admin");
            sg.setInboundRulesJson("[{\"protocol\":\"All\",\"port\":\"All\",\"source\":\"sg-00000000000000001\",\"description\":\"Allow all inbound from self\"}]");
            sg.setOutboundRulesJson("[{\"protocol\":\"All\",\"port\":\"All\",\"destination\":\"0.0.0.0/0\",\"description\":\"Allow all outbound\"}]");
            securityGroupRepository.save(sg);
        }
    }

    // ===== SUBNET =====

    public Subnet createSubnet(Subnet req) {
        Subnet subnet = new Subnet();
        subnet.setSubnetId(generateSubnetId());
        subnet.setSubnetName(req.getSubnetName() != null ? req.getSubnetName() : "subnet-" + System.currentTimeMillis());
        subnet.setVpcId(req.getVpcId());
        subnet.setCidrBlock(req.getCidrBlock());
        subnet.setAvailabilityZone(req.getAvailabilityZone() != null ? req.getAvailabilityZone() : "us-east-1a");
        subnet.setState("available");
        subnet.setPublic(req.isPublic());
        subnet.setAvailableIps(251);
        subnet.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        subnet.setCreatedAt(LocalDateTime.now());
        return subnetRepository.save(subnet);
    }

    public List<Subnet> listSubnets() { return subnetRepository.findAll(); }

    public List<Subnet> listSubnetsByVpc(String vpcId) { return subnetRepository.findByVpcId(vpcId); }

    public void deleteSubnet(String subnetId) {
        subnetRepository.findBySubnetId(subnetId).ifPresent(subnetRepository::delete);
    }

    // ===== SECURITY GROUP =====

    public SecurityGroup createSecurityGroup(SecurityGroup req) {
        SecurityGroup sg = new SecurityGroup();
        sg.setGroupId(generateSgId());
        sg.setGroupName(req.getGroupName());
        sg.setDescription(req.getDescription());
        sg.setVpcId(req.getVpcId());
        sg.setOwner(req.getOwner() != null ? req.getOwner() : "admin");
        sg.setInboundRulesJson("[]");
        sg.setOutboundRulesJson("[{\"protocol\":\"All\",\"port\":\"All\",\"destination\":\"0.0.0.0/0\",\"description\":\"Allow all outbound\"}]");
        sg.setCreatedAt(LocalDateTime.now());
        return securityGroupRepository.save(sg);
    }

    public List<SecurityGroup> listSecurityGroups() { return securityGroupRepository.findAll(); }

    public SecurityGroup updateSecurityGroupRules(String groupId, String inbound, String outbound) {
        return securityGroupRepository.findByGroupId(groupId).map(sg -> {
            if (inbound != null) sg.setInboundRulesJson(inbound);
            if (outbound != null) sg.setOutboundRulesJson(outbound);
            return securityGroupRepository.save(sg);
        }).orElseThrow(() -> new RuntimeException("Security group not found: " + groupId));
    }

    public void deleteSecurityGroup(String groupId) {
        SecurityGroup sg = securityGroupRepository.findByGroupId(groupId)
                .orElseThrow(() -> new RuntimeException("Not found: " + groupId));
        if ("default".equals(sg.getGroupName())) throw new RuntimeException("Cannot delete default security group");
        securityGroupRepository.delete(sg);
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> s = new HashMap<>();
        s.put("vpcs", vpcRepository.count());
        s.put("subnets", subnetRepository.count());
        s.put("securityGroups", securityGroupRepository.count());
        s.put("publicSubnets", subnetRepository.findAll().stream().filter(Subnet::isPublic).count());
        s.put("privateSubnets", subnetRepository.findAll().stream().filter(sub -> !sub.isPublic()).count());
        return s;
    }

    // ===== HELPERS =====
    private String generateVpcId() { return "vpc-" + UUID.randomUUID().toString().replace("-","").substring(0,17); }
    private String generateSubnetId() { return "subnet-" + UUID.randomUUID().toString().replace("-","").substring(0,17); }
    private String generateSgId() { return "sg-" + UUID.randomUUID().toString().replace("-","").substring(0,17); }
}
