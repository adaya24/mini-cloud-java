package com.minicloud.repository;
import com.minicloud.model.IamPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface IamPolicyRepository extends JpaRepository<IamPolicy, Long> {
    Optional<IamPolicy> findByPolicyName(String policyName);
    List<IamPolicy> findByService(String service);
}
