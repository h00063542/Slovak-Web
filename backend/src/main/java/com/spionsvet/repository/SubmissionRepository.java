package com.spionsvet.repository;

import com.spionsvet.entity.SubmissionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 提交记录数据访问接口
 *
 * @author SpionSvet Team
 * @version 1.0.0
 */
@Repository
public interface SubmissionRepository extends JpaRepository<SubmissionRecord, Long> {

    /**
     * 根据用户 ID 查找所有提交记录
     */
    List<SubmissionRecord> findByUserIdOrderBySubmittedAtDesc(Long userId);

    /**
     * 根据用户 ID 分页查找提交记录
     */
    Page<SubmissionRecord> findByUserIdOrderBySubmittedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据用户 ID 和 ID 查找提交记录
     */
    Optional<SubmissionRecord> findByIdAndUserId(Long id, Long userId);

    /**
     * 根据参考编号查找
     */
    Optional<SubmissionRecord> findByReferenceId(String referenceId);

    /**
     * 检查参考编号是否存在
     */
    boolean existsByReferenceId(String referenceId);

    /**
     * 搜索提交记录（管理员）
     */
    @Query("SELECT sr FROM SubmissionRecord sr WHERE " +
           "(:referenceId IS NULL OR sr.referenceId LIKE %:referenceId%) AND " +
           "(:startDate IS NULL OR sr.submittedAt >= :startDate) AND " +
           "(:endDate IS NULL OR sr.submittedAt <= :endDate)")
    Page<SubmissionRecord> searchRecords(
            @Param("referenceId") String referenceId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    /**
     * 搜索提交记录（管理员，不分页）
     */
    @Query("SELECT sr FROM SubmissionRecord sr WHERE " +
           "(:referenceId IS NULL OR sr.referenceId LIKE %:referenceId%) AND " +
           "(:startDate IS NULL OR sr.submittedAt >= :startDate) AND " +
           "(:endDate IS NULL OR sr.submittedAt <= :endDate)")
    List<SubmissionRecord> searchRecords(
            @Param("referenceId") String referenceId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * 查找所有提交记录（按时间倒序）
     */
    List<SubmissionRecord> findAllByOrderBySubmittedAtDesc();

    /**
     * 统计用户的提交记录数量
     */
    long countByUserId(Long userId);
}
