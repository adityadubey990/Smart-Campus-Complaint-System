package com.lnct.campus.dto;

import jakarta.validation.constraints.NotNull;

public record AssignRequest(@NotNull(message = "staffId is required") Long staffId) {
}
