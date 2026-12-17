package com.lnct.campus.service;

import com.lnct.campus.dto.*;
import com.lnct.campus.entity.*;
import com.lnct.campus.exception.InvalidOperationException;
import com.lnct.campus.exception.ResourceNotFoundException;
import com.lnct.campus.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CategoryService categoryService;
    private final StaffService staffService;
    private final StudentService studentService;

    @Autowired
    public ComplaintService(ComplaintRepository complaintRepository, CategoryService categoryService,
                            StaffService staffService, StudentService studentService) {
        this.complaintRepository = complaintRepository;
        this.categoryService = categoryService;
        this.staffService = staffService;
        this.studentService = studentService;
    }

    /** Creates a complaint and generates its unique complaint ID (CMP-YYYY-00001). */
    @Transactional
    public ComplaintResponse submit(ComplaintRequest req, String studentEmail) {
        Student student = studentService.getByEmail(studentEmail);
        Category category = categoryService.findById(req.categoryId());

        Complaint c = new Complaint();
        c.setTitle(req.title().trim());
        c.setDescription(req.description().trim());
        c.setLocation(req.location().trim());
        c.setCategory(category);
        c.setStudent(student);
        c.setStatus(ComplaintStatus.PENDING);
        c = complaintRepository.save(c);

        c.setComplaintId(String.format("CMP-%d-%05d", LocalDateTime.now().getYear(), c.getId()));
        return ComplaintResponse.from(complaintRepository.save(c));
    }

    /** Admin sees everything (optionally filtered by status); a student sees only own complaints. */
    @Transactional(readOnly = true)
    public List<ComplaintResponse> list(String email, boolean isAdmin, ComplaintStatus statusFilter) {
        List<Complaint> complaints;
        if (isAdmin) {
            complaints = statusFilter == null
                    ? complaintRepository.findAllByOrderByCreatedAtDesc()
                    : complaintRepository.findByStatusOrderByCreatedAtDesc(statusFilter);
        } else {
            Student s = studentService.getByEmail(email);
            complaints = complaintRepository.findByStudentIdOrderByCreatedAtDesc(s.getId());
            if (statusFilter != null) {
                complaints = complaints.stream().filter(c -> c.getStatus() == statusFilter).toList();
            }
        }
        return complaints.stream().map(ComplaintResponse::from).toList();
    }

    /** {@code idOrComplaintId} may be the numeric DB id or the complaint ID such as CMP-2026-00001. */
    @Transactional(readOnly = true)
    public ComplaintResponse get(String idOrComplaintId, String email, boolean isAdmin) {
        Complaint c = find(idOrComplaintId);
        if (!isAdmin && !c.getStudent().getEmail().equalsIgnoreCase(email)) {
            throw new ResourceNotFoundException("Complaint not found: " + idOrComplaintId);
        }
        return ComplaintResponse.from(c);
    }

    @Transactional
    public ComplaintResponse updateStatus(String idOrComplaintId, StatusUpdateRequest req) {
        Complaint c = find(idOrComplaintId);
        if (c.getStatus() == ComplaintStatus.RESOLVED && req.status() != ComplaintStatus.RESOLVED) {
            throw new InvalidOperationException("A resolved complaint cannot be re-opened");
        }
        if (req.status() == ComplaintStatus.IN_PROGRESS && c.getAssignedStaff() == null) {
            throw new InvalidOperationException("Assign a staff member before marking the complaint In Progress");
        }
        c.setStatus(req.status());
        if (req.remarks() != null && !req.remarks().isBlank()) {
            c.setRemarks(req.remarks().trim());
        }
        c.setResolvedAt(req.status() == ComplaintStatus.RESOLVED ? LocalDateTime.now() : null);
        return ComplaintResponse.from(complaintRepository.save(c));
    }

    /** Assigns maintenance staff. A pending complaint automatically moves to In Progress. */
    @Transactional
    public ComplaintResponse assign(String idOrComplaintId, AssignRequest req) {
        Complaint c = find(idOrComplaintId);
        if (c.getStatus() == ComplaintStatus.RESOLVED) {
            throw new InvalidOperationException("Cannot assign staff to a resolved complaint");
        }
        c.setAssignedStaff(staffService.findById(req.staffId()));
        if (c.getStatus() == ComplaintStatus.PENDING) {
            c.setStatus(ComplaintStatus.IN_PROGRESS);
        }
        return ComplaintResponse.from(complaintRepository.save(c));
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        long pending = complaintRepository.countByStatus(ComplaintStatus.PENDING);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long total = pending + inProgress + resolved;
        double rate = total == 0 ? 0 : Math.round(resolved * 10000.0 / total) / 100.0;

        double avgHours = complaintRepository.findResolvedWithTimestamp().stream()
                .mapToLong(c -> Duration.between(c.getCreatedAt(), c.getResolvedAt()).toMinutes())
                .average().orElse(0) / 60.0;
        avgHours = Math.round(avgHours * 100.0) / 100.0;

        Map<String, Long> byCategory = new LinkedHashMap<>();
        for (Object[] row : complaintRepository.countGroupedByCategory()) {
            byCategory.put((String) row[0], (Long) row[1]);
        }
        Map<String, Long> byStaff = new LinkedHashMap<>();
        for (Object[] row : complaintRepository.countGroupedByStaff()) {
            byStaff.put((String) row[0], (Long) row[1]);
        }
        return new DashboardResponse(total, pending, inProgress, resolved, rate, avgHours, byCategory, byStaff);
    }

    private Complaint find(String idOrComplaintId) {
        if (idOrComplaintId.matches("\\d+")) {
            return complaintRepository.findById(Long.parseLong(idOrComplaintId))
                    .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + idOrComplaintId));
        }
        return complaintRepository.findByComplaintId(idOrComplaintId.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + idOrComplaintId));
    }
}
