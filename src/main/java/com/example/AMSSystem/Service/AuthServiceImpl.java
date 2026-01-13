package com.example.AMSSystem.Service;

import com.example.AMSSystem.DTO.LoginDTO;
import com.example.AMSSystem.Entity.User;
import com.example.AMSSystem.Exception.ResourceNotFoundException;
import com.example.AMSSystem.Repository.UserRepository;
import com.example.AMSSystem.Security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    public String login(LoginDTO loginDTO) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginDTO.getEmail(),
                                loginDTO.getPassword()
                        )
                );

        User user = userRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );
    }


    }

