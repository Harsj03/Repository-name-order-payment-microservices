package com.harshit.orderservice.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import com.harshit.orderservice.entity.AppUser;
import com.harshit.orderservice.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.harshit.orderservice.dto.LoginRequestDTO;
import com.harshit.orderservice.dto.LoginResponseDTO;
import com.harshit.orderservice.dto.RegisterRequestDTO;
import com.harshit.orderservice.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponseDTO login(LoginRequestDTO request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()));

        String token = jwtService.generateToken(request.getUsername());

        return new LoginResponseDTO(token, "Bearer");
    }

    public void register(RegisterRequestDTO request) {

        if (appUserRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        AppUser appUser = new AppUser();
        appUser.setUsername(request.getUsername());
        appUser.setPassword(passwordEncoder.encode(request.getPassword()));
        appUser.setRole("USER");

        appUserRepository.save(appUser);
    }

}