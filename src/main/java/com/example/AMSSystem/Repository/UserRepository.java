package com.example.AMSSystem.Repository;

import com.example.AMSSystem.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username); // Ye method ab required hai

    Optional<User> findByEmail(String email); // Agar email se bhi login karna ho
}
