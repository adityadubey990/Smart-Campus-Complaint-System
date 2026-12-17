package com.lnct.campus.dto;

import com.lnct.campus.entity.Complaint;

import java.time.LocalDateTime;

public record ComplaintResponse(
        Long id,
        String complaintId,
        String title,
        String description,
        String location,
        String category,
        Long categoryId,
        String status,
        String remarks,
        Long studentId,
        String studentName,
        String studentEmail,
        String studentRollNumber,
        Long staffId,
        String staffName,
        String staffPhone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt) {

    public static ComplaintResponse from(Complaint c) {
        var staff = c.getAssignedStaff();
        return new ComplaintResponse(
                c.getId(), c.getComplaintId(), c.getTitle(), c.getDescription(), c.getLocation(),
                c.getCategory().getName(), c.getCategory().getId(),
                c.getStatus().name(), c.getRemarks(),
                c.getStudent().getId(), c.getStudent().getName(), c.getStudent().getEmail(),
                c.getStudent().getRollNumber(),
                staff == null ? null : staff.getId(),
                staff == null ? null : staff.getName(),
                staff == null ? null : staff.getPhone(),
                c.getCreatedAt(), c.getUpdatedAt(), c.getResolvedAt());
    }
}
