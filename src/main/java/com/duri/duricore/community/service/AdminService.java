package com.duri.duricore.community.service;

import com.duri.duricore.community.dto.*;
import com.duri.duricore.community.entity.*;
import com.duri.duricore.community.exception.CommunityErrorCode;
import com.duri.duricore.community.exception.CommunityException;
import com.duri.duricore.community.repository.CommentRepository;
import com.duri.duricore.community.repository.PostRepository;
import com.duri.duricore.community.repository.ReportRepository;
import com.duri.duricore.entity.User;
import com.duri.duricore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ReportRepository reportRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReportService reportService;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> listUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        Page<User> userPage = userRepository.findAll(pageable);
        List<AdminUserResponse> content = userPage.getContent().stream()
                .map(u -> toAdminUserResponse(u, reportRepository.countByTargetUserId(u.getUserId())))
                .collect(Collectors.toList());
        return PageResponse.<AdminUserResponse>builder()
                .content(content)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .first(userPage.isFirst())
                .last(userPage.isLast())
                .build();
    }

    private AdminUserResponse toAdminUserResponse(User u, long reportCount) {
        return AdminUserResponse.builder()
                .userId(u.getUserId())
                .username(u.getUsername())
                .email(u.getEmail())
                .status(u.getStatus() != null ? u.getStatus() : "ACTIVE")
                .lastLoginAt(u.getLastLoginAt())
                .reportCount(reportCount)
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> listReportedUsers(int page, int size) {
        List<Long> reportedUserIds = reportRepository.findDistinctTargetUserIds();
        if (reportedUserIds.isEmpty()) {
            return PageResponse.<AdminUserResponse>builder()
                    .content(List.of())
                    .page(0)
                    .size(size)
                    .totalElements(0)
                    .totalPages(0)
                    .first(true)
                    .last(true)
                    .build();
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findByUserIdIn(reportedUserIds, pageable);
        List<AdminUserResponse> content = userPage.getContent().stream()
                .map(u -> toAdminUserResponse(u, reportRepository.countByTargetUserId(u.getUserId())))
                .collect(Collectors.toList());
        return PageResponse.<AdminUserResponse>builder()
                .content(content)
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .first(userPage.isFirst())
                .last(userPage.isLast())
                .build();
    }

    @Transactional
    public void updateUserStatus(Long targetUserId, AdminUserStatusRequest request) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.USER_NOT_FOUND));
        user.setStatus(request.getStatus());
        userRepository.save(user);
    }

    @Transactional
    public void hidePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        post.setIsHidden(true);
        postRepository.save(post);
    }

    @Transactional
    public void deletePost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        }
        postRepository.deleteById(postId);
    }

    @Transactional
    public void hideComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND));
        comment.setIsHidden(true);
        commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND);
        }
        commentRepository.deleteById(commentId);
    }

    @Transactional(readOnly = true)
    public ReportResponse getReport(Long reportId) {
        return reportService.getById(reportId);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> listReports(int page, int size, ReportStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Report> reportPage = status != null
                ? reportRepository.findByStatus(status, pageable)
                : reportRepository.findAllByOrderByCreatedAtDesc(pageable);
        List<ReportResponse> content = reportPage.getContent().stream()
                .map(reportService::toResponse)
                .collect(Collectors.toList());
        return PageResponse.<ReportResponse>builder()
                .content(content)
                .page(reportPage.getNumber())
                .size(reportPage.getSize())
                .totalElements(reportPage.getTotalElements())
                .totalPages(reportPage.getTotalPages())
                .first(reportPage.isFirst())
                .last(reportPage.isLast())
                .build();
    }

    @Transactional
    public ReportResponse processReport(Long reportId, ReportProcessRequest request) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.REPORT_NOT_FOUND));
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new CommunityException(CommunityErrorCode.REPORT_ALREADY_PROCESSED);
        }
        User admin = request.getAdminUserId() != null
                ? userRepository.findById(request.getAdminUserId()).orElse(null)
                : null;
        report.setStatus(request.getStatus());
        report.setProcessedAt(LocalDateTime.now());
        report.setProcessedBy(admin);
        report = reportRepository.save(report);
        return reportService.toResponse(report);
    }
}
