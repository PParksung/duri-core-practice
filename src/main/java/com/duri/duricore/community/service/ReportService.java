package com.duri.duricore.community.service;

import com.duri.duricore.community.dto.ReportCreateRequest;
import com.duri.duricore.community.dto.ReportResponse;
import com.duri.duricore.community.entity.*;
import com.duri.duricore.community.exception.CommunityErrorCode;
import com.duri.duricore.community.exception.CommunityException;
import com.duri.duricore.community.repository.CommentRepository;
import com.duri.duricore.community.repository.PostRepository;
import com.duri.duricore.community.repository.ReportRepository;
import com.duri.duricore.entity.User;
import com.duri.duricore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public ReportResponse create(ReportCreateRequest request) {
        User reporter = userRepository.findById(request.getReporterUserId())
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.USER_NOT_FOUND));
        validateTargetExists(request.getTargetType(), request.getTargetId());
        Long targetUserId = resolveTargetUserId(request.getTargetType(), request.getTargetId());
        if (reportRepository.existsByReporterUserIdAndTargetTypeAndTargetId(
                request.getReporterUserId(), request.getTargetType(), request.getTargetId())) {
            throw new CommunityException(CommunityErrorCode.REPORT_ALREADY_EXISTS);
        }
        Report report = Report.builder()
                .reporter(reporter)
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .targetUserId(targetUserId)
                .reason(request.getReason())
                .status(ReportStatus.PENDING)
                .build();
        report = reportRepository.save(report);
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public ReportResponse getById(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.REPORT_NOT_FOUND));
        return toResponse(report);
    }

    private Long resolveTargetUserId(ReportTargetType targetType, Long targetId) {
        if (targetType == ReportTargetType.POST) {
            return postRepository.findById(targetId).map(p -> p.getUser().getUserId()).orElse(null);
        } else {
            return commentRepository.findById(targetId).map(c -> c.getUser().getUserId()).orElse(null);
        }
    }

    private void validateTargetExists(ReportTargetType targetType, Long targetId) {
        if (targetType == ReportTargetType.POST) {
            if (!postRepository.existsById(targetId)) throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        } else {
            if (!commentRepository.existsById(targetId)) throw new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND);
        }
    }

    ReportResponse toResponse(Report report) {
        return ReportResponse.builder()
                .reportId(report.getReportId())
                .reporterUserId(report.getReporter().getUserId())
                .reporterUsername(report.getReporter().getUsername())
                .targetType(report.getTargetType())
                .targetId(report.getTargetId())
                .reason(report.getReason())
                .status(report.getStatus())
                .createdAt(report.getCreatedAt())
                .processedAt(report.getProcessedAt())
                .build();
    }
}
