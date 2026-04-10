package com.minicloud.repository;
import com.minicloud.model.Vpc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface VpcRepository extends JpaRepository<Vpc, Long> {
    Optional<Vpc> findByVpcId(String vpcId);
    List<Vpc> findByOwner(String owner);
}
