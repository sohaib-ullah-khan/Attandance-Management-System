package com.example.AMSSystem.Security;

import com.example.AMSSystem.Entity.User;
import com.example.AMSSystem.Repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        // ✅ IMPORTANT: Default User ki jagah apna CustomUserDetails return karein
        // Taake Controller mein (CustomUserDetails) auth.getPrincipal() kaam kare
        return new CustomUserDetails(user);
    }
}