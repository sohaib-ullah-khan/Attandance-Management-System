package com.example.AMSSystem.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import com.example.AMSSystem.Entity.UserLeaveLookup;

@Repository
public interface UserLeaveLookupRepository
        extends JpaRepository<UserLeaveLookup, Long> {

    Optional<UserLeaveLookup> findByUserIdAndLeaveTypeId(
            Long userId, Long leaveTypeId);

    List<UserLeaveLookup> findByUserId(Long userId);
}
