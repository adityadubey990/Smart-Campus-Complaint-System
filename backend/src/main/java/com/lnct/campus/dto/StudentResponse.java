package com.lnct.campus.dto;

import com.lnct.campus.entity.Student;

public record StudentResponse(Long id, String name, String email, String rollNumber,
                              String phone, String department, String role) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(s.getId(), s.getName(), s.getEmail(), s.getRollNumber(),
                s.getPhone(), s.getDepartment(), s.getRole().name());
    }
}
