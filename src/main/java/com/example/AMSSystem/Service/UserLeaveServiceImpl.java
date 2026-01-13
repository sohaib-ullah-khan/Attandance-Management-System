package com.example.AMSSystem.Service;

import com.example.AMSSystem.Controller.RequestAction;
import com.example.AMSSystem.DTO.LeaveApplyRequestDTO;
import com.example.AMSSystem.Entity.*;
import com.example.AMSSystem.Exception.BusinessException;
import com.example.AMSSystem.Exception.ResourceNotFoundException;
import com.example.AMSSystem.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class UserLeaveServiceImpl implements UserLeaveService {

    @Autowired private UserLeaveLookupRepository userLeaveLookupRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private LeaveLookupRepository leaveLookupRepository;
    @Autowired private LeaveRequestRepository leaveRequestRepository;

    @Override
    @Transactional
    public LeaveRequest applyLeave(LeaveApplyRequestDTO dto) {
        if (dto.getLeaveTypeId() == null) throw new BusinessException("leaveTypeId is missing");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LeaveLookup leaveType = leaveLookupRepository.findById(dto.getLeaveTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Leave type not found"));

        // Pro-rata logic check
        UserLeaveLookup userLeave = userLeaveLookupRepository
                .findByUserIdAndLeaveTypeId(user.getId(), leaveType.getId())
                .orElseGet(() -> initializeProRataLeave(user, leaveType));

        int daysRequested = (int) ChronoUnit.DAYS.between(dto.getFromDate(), dto.getToDate()) + 1;
        if (daysRequested <= 0) throw new BusinessException("Invalid dates");

        if (userLeave.getUsedLeaves() + daysRequested > userLeave.getTotalLeaves()) {
            throw new BusinessException("Insufficient balance. Max allowed: " + userLeave.getTotalLeaves());
        }

        // Apply and deduct balance
        LeaveRequest request = new LeaveRequest();
        request.setUser(user);
        request.setLeaveType(leaveType);
        request.setFromDate(dto.getFromDate());
        request.setToDate(dto.getToDate());
        request.setDaysRequested(daysRequested);
        request.setReason(dto.getReason());
        request.setRequestStatus(LeaveRequestStatus.PENDING);

        userLeave.setUsedLeaves(userLeave.getUsedLeaves() + daysRequested);
        userLeaveLookupRepository.save(userLeave);

        return leaveRequestRepository.save(request);
    }

    // ADMIN SERVICE LOGIC (Accept/Reject)
    @Transactional


    public void processLeaveStatus(RequestAction action, Authentication auth) {


        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        if (request.getRequestStatus() != LeaveRequestStatus.PENDING) {
            throw new BusinessException("This request is already processed");
        }

        User admin = userRepository.findById(adminId).get();
        Optional<User> userOptional;
        request.setActionBy(admin);

        if (status.equalsIgnoreCase("REJECTED")) {
            // Leave Balance Refund
            UserLeaveLookup balance = userLeaveLookupRepository
                    .findByUserIdAndLeaveTypeId(request.getUser().getId(), request.getLeaveType().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Balance not found"));

            balance.setUsedLeaves(balance.getUsedLeaves() - request.getDaysRequested());
            userLeaveLookupRepository.save(balance);
            request.setRequestStatus(LeaveRequestStatus.REJECTED);
        } else {
            request.setRequestStatus(LeaveRequestStatus.APPROVED);
        }
        leaveRequestRepository.save(request);
    }

    private UserLeaveLookup initializeProRataLeave(User user, LeaveLookup leaveType) {
        int annualQuota = 14;
        int currentMonth = LocalDate.now().getMonthValue();
        int remainingMonths = 12 - currentMonth + 1;
        int calculatedQuota = (int) Math.round(((double) annualQuota / 12) * remainingMonths);

        UserLeaveLookup newQuota = new UserLeaveLookup();
        newQuota.setUser(user);
        newQuota.setLeaveType(leaveType);
        newQuota.setTotalLeaves(calculatedQuota);
        newQuota.setUsedLeaves(0);
        return userLeaveLookupRepository.save(newQuota);
    }

    @Override
    public List<LeaveRequest> getMyLeaves() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(auth.getName()).get();
        return leaveRequestRepository.findByUserId(user.getId());
    }
}