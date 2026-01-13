package com.example.AMSSystem.Service;

import com.example.AMSSystem.DTO.AttendanceResponseDTO;
import com.example.AMSSystem.Entity.Attendance;
import com.example.AMSSystem.Entity.AttendanceStatus;
import com.example.AMSSystem.Entity.User;
import com.example.AMSSystem.Exception.BusinessException;
import com.example.AMSSystem.Exception.ResourceNotFoundException;
import com.example.AMSSystem.Repository.AttendanceRepository;
import com.example.AMSSystem.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UserAttendanceServiceImpl implements UserAttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void markSelfAttendance() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LocalDate today = LocalDate.now();

        if (attendanceRepository.existsByUserIdAndAttendanceDate(user.getId(), today)) {
            throw new BusinessException("Attendance already marked for today");
        }

        Attendance attendance = new Attendance();
        attendance.setUser(user);
        attendance.setAttendanceDate(today);
        attendance.setAttendanceStatus(AttendanceStatus.PRESENT);

        attendanceRepository.save(attendance);
    }

    @Override
    public List<AttendanceResponseDTO> getUserAttendance() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return attendanceRepository.findByUserId(user.getId())
                .stream()
                .map(a -> new AttendanceResponseDTO(
                        a.getAttendanceDate(),
                        a.getAttendanceStatus() != null ? a.getAttendanceStatus().name() : null
                ))
                .toList();
    }
}