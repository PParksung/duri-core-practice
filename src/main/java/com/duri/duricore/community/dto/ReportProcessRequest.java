package com.duri.duricore.community.dto;

import com.duri.duricore.community.entity.ReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportProcessRequest {

    private Long adminUserId;
    private ReportStatus status; // APPROVED or REJECTED
}
