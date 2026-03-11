package com.duri.duricore.community.exception;

import com.duri.duricore.common.exception.BaseErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum CommunityErrorCode implements BaseErrorCode {

    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMUNITY-404-1", "게시글을 찾을 수 없습니다."),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMUNITY-404-2", "댓글을 찾을 수 없습니다."),
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMUNITY-404-3", "신고 내역을 찾을 수 없습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMUNITY-404-4", "사용자를 찾을 수 없습니다."),

    FORBIDDEN_POST(HttpStatus.FORBIDDEN, "COMMUNITY-403-1", "해당 게시글에 대한 권한이 없습니다."),
    FORBIDDEN_COMMENT(HttpStatus.FORBIDDEN, "COMMUNITY-403-2", "해당 댓글에 대한 권한이 없습니다."),
    FORBIDDEN_USER_STATUS(HttpStatus.FORBIDDEN, "COMMUNITY-403-3", "제한되거나 차단된 사용자입니다."),

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "COMMUNITY-400-1", "잘못된 요청입니다."),

    LIKE_ALREADY_EXISTS(HttpStatus.CONFLICT, "COMMUNITY-409-1", "이미 좋아요를 누른 상태입니다."),
    LIKE_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMUNITY-404-5", "좋아요 내역을 찾을 수 없습니다."),
    REPORT_ALREADY_EXISTS(HttpStatus.CONFLICT, "COMMUNITY-409-2", "이미 해당 대상에 신고하였습니다."),
    REPORT_ALREADY_PROCESSED(HttpStatus.CONFLICT, "COMMUNITY-409-3", "이미 처리된 신고입니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
