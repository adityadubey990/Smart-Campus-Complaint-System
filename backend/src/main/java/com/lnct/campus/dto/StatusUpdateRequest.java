package com.lnct.campus.dto;

import com.lnct.campus.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull(message = "Status is required (PENDING, IN_PROGRESS, RESOLVED)") ComplaintStatus status,
        @Size(max = 1000) String remarks) {
}
