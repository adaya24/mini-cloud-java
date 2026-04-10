package com.minicloud.repository;
import com.minicloud.model.Ec2Instance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface Ec2InstanceRepository extends JpaRepository<Ec2Instance, Long> {
    Optional<Ec2Instance> findByInstanceId(String instanceId);
    List<Ec2Instance> findByOwner(String owner);
    List<Ec2Instance> findByState(String state);
    long countByState(String state);
}
