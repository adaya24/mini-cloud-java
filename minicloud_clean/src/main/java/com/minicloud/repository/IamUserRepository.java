package com.minicloud.repository;
import com.minicloud.model.IamUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface IamUserRepository extends JpaRepository<IamUser, Long> {
    Optional<IamUser> findByUsername(String username);
    Optional<IamUser> findByEmail(String email);
    boolean existsByUsername(String username);
    List<IamUser> findByRole(String role);
}
