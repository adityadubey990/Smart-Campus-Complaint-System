package com.lnct.campus.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String name,
        @NotBlank(message = "Email is required") @Email(message = "Invalid email") String email,
        @NotBlank(message = "Roll number is required") @Size(max = 40) String rollNumber,
        @Pattern(regexp = "^$|^[0-9]{10}$", message = "Phone must be 10 digits") String phone,
        String department,
        @NotBlank(message = "Password is required") @Size(min = 6, max = 60, message = "Password must be 6-60 characters") String password) {
}
