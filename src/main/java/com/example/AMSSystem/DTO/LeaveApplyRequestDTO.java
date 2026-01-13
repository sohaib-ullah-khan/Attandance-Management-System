package com.example.AMSSystem.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveApplyRequestDTO {

    private Long leaveTypeId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String reason;
}