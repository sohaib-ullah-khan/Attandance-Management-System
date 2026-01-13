package com.example.AMSSystem.Controller;

import com.example.AMSSystem.DTO.AttendanceResponseDTO;
import com.example.AMSSystem.DTO.LeaveApplyRequestDTO;
import com.example.AMSSystem.Service.UserAttendanceService;
import com.example.AMSSystem.Service.UserLeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employee")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeController {

    @Autowired
    private UserAttendanceService attendanceService;

    @Autowired
    private UserLeaveService leaveService;

    // MARK SELF ATTENDANCE
    @PostMapping("/attendance")
    public ResponseEntity<String> markAttendance() {
        attendanceService.markSelfAttendance(); // no arguments
        return ResponseEntity.ok("Attendance marked successfully");
    }

    //  VIEW OWN ATTENDANCE
    @GetMapping("/attendance")
    public ResponseEntity<List<AttendanceResponseDTO>> viewAttendance() {
        return ResponseEntity.ok(attendanceService.getUserAttendance()); // no arguments
    }

    // APPLY LEAVE
    @PostMapping("/leave")
    public ResponseEntity<String> applyLeave(
            @RequestBody LeaveApplyRequestDTO dto) {

        leaveService.applyLeave(dto); //  no userId
        return ResponseEntity.ok("Leave request submitted");
    }
}
