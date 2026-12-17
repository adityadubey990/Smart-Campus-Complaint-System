package com.lnct.campus.controller;

import com.lnct.campus.dto.LoginRequest;
import com.lnct.campus.dto.RegisterRequest;
import com.lnct.campus.dto.StudentResponse;
import com.lnct.campus.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StudentController {

    private final StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /** Public: student self-registration. */
    @PostMapping("/students/register")
    public ResponseEntity<StudentResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.register(request));
    }

    /** Public: validates credentials and returns the profile (client then uses HTTP Basic auth). */
    @PostMapping("/auth/login")
    public StudentResponse login(@Valid @RequestBody LoginRequest request) {
        return studentService.login(request);
    }
}
