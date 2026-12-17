package com.lnct.campus.repository;

import com.lnct.campus.entity.Complaint;
import com.lnct.campus.entity.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    Optional<Complaint> findByComplaintId(String complaintId);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<Complaint> findByStatusOrderByCreatedAtDesc(ComplaintStatus status);

    long countByStatus(ComplaintStatus status);

    @Query("select c.category.name, count(c) from Complaint c group by c.category.name")
    List<Object[]> countGroupedByCategory();

    @Query("select c.assignedStaff.name, count(c) from Complaint c where c.assignedStaff is not null group by c.assignedStaff.name")
    List<Object[]> countGroupedByStaff();

    @Query("select c from Complaint c where c.status = com.lnct.campus.entity.ComplaintStatus.RESOLVED and c.resolvedAt is not null")
    List<Complaint> findResolvedWithTimestamp();
}
