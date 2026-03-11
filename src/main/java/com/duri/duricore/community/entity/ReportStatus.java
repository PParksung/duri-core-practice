package com.duri.duricore.community.entity;

/**
 * 신고 처리 상태
 */
public enum ReportStatus {
    PENDING,  // 대기
    APPROVED, // 승인 (조치 완료)
    REJECTED  // 반려
}
