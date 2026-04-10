package com.minicloud.repository;
import com.minicloud.model.S3Bucket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface S3BucketRepository extends JpaRepository<S3Bucket, Long> {
    Optional<S3Bucket> findByBucketName(String bucketName);
    List<S3Bucket> findByOwner(String owner);
    boolean existsByBucketName(String bucketName);
}
