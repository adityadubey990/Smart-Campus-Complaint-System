package com.lnct.campus.service;

import com.lnct.campus.dto.StaffRequest;
import com.lnct.campus.entity.Staff;
import com.lnct.campus.exception.ResourceNotFoundException;
import com.lnct.campus.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;

    @Autowired
    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public List<Staff> findAll() {
        return staffRepository.findAll();
    }

    public Staff findById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff not found with id " + id));
    }

    public Staff create(StaffRequest req) {
        return staffRepository.save(new Staff(req.name().trim(), req.phone(), req.specialization()));
    }
}
