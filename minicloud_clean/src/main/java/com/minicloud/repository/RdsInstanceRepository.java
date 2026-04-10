package com.minicloud.repository;
import com.minicloud.model.RdsInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface RdsInstanceRepository extends JpaRepository<RdsInstance, Long> {
    Optional<RdsInstance> findByDbInstanceId(String dbInstanceId);
    List<RdsInstance> findByOwner(String owner);
    List<RdsInstance> findByEngine(String engine);
    long countByStatus(String status);
}
