package com.lnct.campus.service;

import com.lnct.campus.dto.LoginRequest;
import com.lnct.campus.dto.RegisterRequest;
import com.lnct.campus.dto.StudentResponse;
import com.lnct.campus.entity.Role;
import com.lnct.campus.entity.Student;
import com.lnct.campus.exception.DuplicateResourceException;
import com.lnct.campus.exception.InvalidOperationException;
import com.lnct.campus.exception.ResourceNotFoundException;
import com.lnct.campus.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public StudentResponse register(RegisterRequest req) {
        if (studentRepository.existsByEmailIgnoreCase(req.email())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        if (studentRepository.existsByRollNumber(req.rollNumber())) {
            throw new DuplicateResourceException("An account with this roll number already exists");
        }
        Student s = new Student();
        s.setName(req.name().trim());
        s.setEmail(req.email().trim().toLowerCase());
        s.setRollNumber(req.rollNumber().trim());
        s.setPhone(req.phone());
        s.setDepartment(req.department());
        s.setPassword(passwordEncoder.encode(req.password()));
        s.setRole(Role.STUDENT);
        return StudentResponse.from(studentRepository.save(s));
    }

    public StudentResponse login(LoginRequest req) {
        Student s = studentRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new InvalidOperationException("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), s.getPassword())) {
            throw new InvalidOperationException("Invalid email or password");
        }
        return StudentResponse.from(s);
    }

    public Student getByEmail(String email) {
        return studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
