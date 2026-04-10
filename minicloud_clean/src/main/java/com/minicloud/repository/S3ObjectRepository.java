package com.minicloud.repository;
import com.minicloud.model.S3Object;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface S3ObjectRepository extends JpaRepository<S3Object, Long> {
    List<S3Object> findByBucketName(String bucketName);
    Optional<S3Object> findByBucketNameAndObjectKey(String bucketName, String objectKey);
    void deleteByBucketNameAndObjectKey(String bucketName, String objectKey);
    long countByBucketName(String bucketName);
}
