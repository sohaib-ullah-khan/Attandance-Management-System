package com.example.AMSSystem.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
@Getter
@Setter
public class LeaveRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;          // Employee who requested leave

    @ManyToOne
    @JoinColumn(name = "leave_type_id")
    private LeaveLookup leaveType;

    // Reason for leave
    private String reason;

    // this fixes the compile error
    private int daysRequested;

    @Enumerated(EnumType.STRING)
    private LeaveRequestStatus requestStatus; // PENDING, APPROVED, REJECTED

    private LocalDate fromDate;
    private LocalDate toDate;

    @ManyToOne
    @JoinColumn(name = "action_by_id")
    private User actionBy;      // ✅ Admin who approved/rejected
}
