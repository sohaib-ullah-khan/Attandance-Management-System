package com.example.AMSSystem.Service;

import com.example.AMSSystem.DTO.LeaveApplyRequestDTO;
import com.example.AMSSystem.Entity.LeaveRequest;
import java.util.List;

public interface UserLeaveService {

    LeaveRequest applyLeave(LeaveApplyRequestDTO dto); // ✅ no userId

    List<LeaveRequest> getMyLeaves(); // optional: fetch user's own leaves
}
