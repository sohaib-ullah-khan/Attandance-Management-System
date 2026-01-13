package com.example.AMSSystem.Service;

public interface AdminLeaveApprovalService {

    void approveLeave(Long leaveRequestId, Long adminId);

    void rejectLeave(Long leaveRequestId, Long adminId);
}
