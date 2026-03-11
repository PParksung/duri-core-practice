package com.duri.duricore.community.repository;

import com.duri.duricore.community.entity.Report;
import com.duri.duricore.community.entity.ReportStatus;
import com.duri.duricore.community.entity.ReportTargetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    Page<Report> findByStatus(ReportStatus status, Pageable pageable);

    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Optional<Report> findByReporterUserIdAndTargetTypeAndTargetId(Long reporterUserId, ReportTargetType targetType, Long targetId);

    boolean existsByReporterUserIdAndTargetTypeAndTargetId(Long reporterUserId, ReportTargetType targetType, Long targetId);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT r.targetUserId FROM Report r WHERE r.targetUserId IS NOT NULL")
    java.util.List<Long> findDistinctTargetUserIds();

    long countByTargetUserId(Long targetUserId);
}