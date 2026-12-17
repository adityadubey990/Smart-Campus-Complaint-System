package com.lnct.campus.controller;

import com.lnct.campus.dto.*;
import com.lnct.campus.entity.ComplaintStatus;
import com.lnct.campus.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    @Autowired
    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ComplaintResponse> submit(@Valid @RequestBody ComplaintRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(complaintService.submit(request, auth.getName()));
    }

    /** Admin: all complaints. Student: own complaints. Optional ?status= filter. */
    @GetMapping
    public List<ComplaintResponse> list(@RequestParam(required = false) ComplaintStatus status, Authentication auth) {
        return complaintService.list(auth.getName(), isAdmin(auth), status);
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public DashboardResponse dashboard() {
        return complaintService.dashboard();
    }

    @GetMapping("/{id}")
    public ComplaintResponse get(@PathVariable String id, Authentication auth) {
        return complaintService.get(id, auth.getName(), isAdmin(auth));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ComplaintResponse updateStatus(@PathVariable String id, @Valid @RequestBody StatusUpdateRequest request) {
        return complaintService.updateStatus(id, request);
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ComplaintResponse assign(@PathVariable String id, @Valid @RequestBody AssignRequest request) {
        return complaintService.assign(id, request);
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
