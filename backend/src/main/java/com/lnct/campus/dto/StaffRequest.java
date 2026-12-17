package com.lnct.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StaffRequest(
        @NotBlank(message = "Staff name is required") String name,
        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone must be 10 digits") String phone,
        String specialization) {
}
