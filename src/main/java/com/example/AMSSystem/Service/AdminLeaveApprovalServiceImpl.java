package com.example.AMSSystem.Service;
import com.example.AMSSystem.Entity.*;
import com.example.AMSSystem.Exception.BusinessException;
import com.example.AMSSystem.Exception.ResourceNotFoundException;
import com.example.AMSSystem.Repository.AttendanceRepository;
import com.example.AMSSystem.Repository.LeaveRequestRepository;
import com.example.AMSSystem.Repository.UserLeaveLookupRepository;
import com.example.AMSSystem.Repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class AdminLeaveApprovalServiceImpl
        implements AdminLeaveApprovalService {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private UserLeaveLookupRepository userLeaveLookupRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void approveLeave(Long requestId, Long adminId) {

        LeaveRequest request =
                leaveRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Leave request not found"));

        if (request.getRequestStatus() != LeaveRequestStatus.PENDING) {
            throw new BusinessException("Leave already processed");
        }

        long days =
                ChronoUnit.DAYS.between(
                        request.getFromDate(),
                        request.getToDate()) + 1;

        UserLeaveLookup userLeave =
                userLeaveLookupRepository
                        .findByUserIdAndLeaveTypeId(
                                request.getUser().getId(),
                                request.getLeaveType().getId())
                        .orElseThrow(() ->
                                new BusinessException("Leave config missing"));

        if (userLeave.getUsedLeaves() + days
                > userLeave.getTotalLeaves()) {
            throw new BusinessException("Insufficient leave balance");
        }

        userLeave.setUsedLeaves(
                userLeave.getUsedLeaves() + (int) days);

        // auto mark attendance as LEAVE
        LocalDate date = request.getFromDate();
        while (!date.isAfter(request.getToDate())) {

            if (!attendanceRepository
                    .existsByUserIdAndAttendanceDate(
                            request.getUser().getId(), date)) {

                // Get logged-in admin entity
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String email = authentication.getName();

                User adminEntity = userRepository.findByEmail(email)
                        .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

                // Assign admin as actionBy
                request.setActionBy(adminEntity);
                request.setRequestStatus(LeaveRequestStatus.APPROVED); // or REJECTED
                leaveRequestRepository.save(request);

            }
            date = date.plusDays(1);
        }

        request.setRequestStatus(LeaveRequestStatus.APPROVED);
        request.setActionBy(
                userRepository.findById(adminId).orElseThrow());

        userLeaveLookupRepository.save(userLeave);
        leaveRequestRepository.save(request);
    }

    @Override
    public void rejectLeave(Long requestId, Long adminId) {

        LeaveRequest request =
                leaveRequestRepository.findById(requestId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Leave request not found"));

        if (request.getRequestStatus() != LeaveRequestStatus.PENDING) {
            throw new BusinessException("Leave already processed");
        }

        request.setRequestStatus(LeaveRequestStatus.REJECTED);
        request.setActionBy(
                userRepository.findById(adminId).orElseThrow());

        leaveRequestRepository.save(request);
    }
}
