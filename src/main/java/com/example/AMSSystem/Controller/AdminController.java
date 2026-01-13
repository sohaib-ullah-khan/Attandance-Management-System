package com.example.AMSSystem.Controller;

import com.example.AMSSystem.Security.CustomUserDetails;
import com.example.AMSSystem.Service.UserLeaveServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserLeaveServiceImpl leaveService;

    // APPROVE LEAVE
    @PutMapping("/leave/{id}/approve")
    public ResponseEntity<String> approveLeave(@RequestBody RequestAction action, Authentication auth) {


        leaveService.processLeaveStatus(action
                , auth);
        return ResponseEntity.ok("Leave approved successfully");

    }

    //  REJECT LEAVE (Refund will happen automatically)
    @PutMapping("/leave/{id}/reject")
    public ResponseEntity<String> rejectLeave(@PathVariable Long id, Authentication auth) {
        CustomUserDetails admin = (CustomUserDetails) auth.getPrincipal();
        leaveService.processLeaveStatus(id, admin.getUserId(), "REJECTED");
        return ResponseEntity.ok("Leave rejected and days refunded to user balance");
    }
}