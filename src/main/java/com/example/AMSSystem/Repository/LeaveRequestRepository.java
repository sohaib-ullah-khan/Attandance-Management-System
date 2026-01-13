package com.example.AMSSystem.Repository;

import com.example.AMSSystem.Entity.LeaveRequest;
import com.example.AMSSystem.Entity.LeaveRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByRequestStatus(
            LeaveRequestStatus status);

    List<LeaveRequest> findByUserId(Long userId);
}
