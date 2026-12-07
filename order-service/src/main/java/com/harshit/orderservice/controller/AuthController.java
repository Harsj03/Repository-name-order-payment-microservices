package com.harshit.orderservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.harshit.orderservice.dto.RegisterRequestDTO;
import com.harshit.orderservice.dto.LoginRequestDTO;
import com.harshit.orderservice.dto.LoginResponseDTO;
import com.harshit.orderservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
           @Valid @RequestBody LoginRequestDTO request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
          @Valid  @RequestBody RegisterRequestDTO request) {

        authService.register(request);
        return ResponseEntity.ok("User registered successfully");
    }

}