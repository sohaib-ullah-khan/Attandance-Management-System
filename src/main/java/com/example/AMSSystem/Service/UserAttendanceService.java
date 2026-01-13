package com.example.AMSSystem.Service;

import com.example.AMSSystem.DTO.AttendanceResponseDTO;
import java.util.List;

public interface UserAttendanceService {

    void markSelfAttendance();

    List<AttendanceResponseDTO> getUserAttendance();
}
