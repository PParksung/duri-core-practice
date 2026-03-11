package com.duri.duricore.community.dto;

import com.duri.duricore.community.entity.ReportTargetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportCreateRequest {

    private Long reporterUserId;
    private ReportTargetType targetType;
    private Long targetId;
    private String reason;
}
