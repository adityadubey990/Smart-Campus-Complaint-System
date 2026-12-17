package com.lnct.campus.dto;

import java.util.Map;

public record DashboardResponse(
        long totalComplaints,
        long pending,
        long inProgress,
        long resolved,
        double resolutionRatePercent,
        double averageResolutionHours,
        Map<String, Long> byCategory,
        Map<String, Long> byStaff) {
}
