package com.example.AMSSystem.Repository;

import com.example.AMSSystem.Entity.LeaveLookup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaveLookupRepository
        extends JpaRepository<LeaveLookup, Long> {

    Optional<LeaveLookup> findByLeaveCode(String leaveCode);
}
