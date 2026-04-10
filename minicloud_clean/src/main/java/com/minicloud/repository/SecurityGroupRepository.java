package com.minicloud.repository;
import com.minicloud.model.SecurityGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface SecurityGroupRepository extends JpaRepository<SecurityGroup, Long> {
    Optional<SecurityGroup> findByGroupId(String groupId);
    List<SecurityGroup> findByVpcId(String vpcId);
    List<SecurityGroup> findByOwner(String owner);
}
