package com.lnct.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintRequest(
        @NotBlank(message = "Title is required") @Size(max = 150) String title,
        @NotNull(message = "Category is required") Long categoryId,
        @NotBlank(message = "Description is required") @Size(max = 2000) String description,
        @NotBlank(message = "Location is required") @Size(max = 150) String location) {
}
