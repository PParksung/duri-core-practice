package com.duri.duricore.community.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponse {

    private Long userId;
    private String username;
    private String email;
    private String status;
    private LocalDateTime lastLoginAt;
    private long reportCount; // 해당 유저가 신고당한 횟수 (누적)
}
