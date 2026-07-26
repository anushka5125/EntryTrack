package com.agl.vms.controller;

import com.agl.vms.auth.AuthService;
import com.agl.vms.payload.*;
import com.agl.vms.service.OtpService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private OtpService otpService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        String token = authService.login(loginRequest);
        return ResponseEntity.ok(new LoginResponse(token));
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest);
        return ResponseEntity.ok("User registered successfully");
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestHeader("Authorization") String token) {
        boolean isValid = authService.validateToken(token);
        return ResponseEntity.ok(isValid);
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generateOtp(@RequestBody OtpRequest otpRequest) throws MessagingException {
        Map<String, String> response = new HashMap<>();
        // Generate OTP and send it to the email
        otpService.generateOtp(otpRequest.email());
        response.put("message", "OTP sent successfully to " + otpRequest.email());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyOtp(@RequestBody OtpRequest otpRequest) {
        Map<String, String> response = new HashMap<>();

        boolean isOtpValid = otpService.verifyOtp(otpRequest.email(), otpRequest.otp());

        if (isOtpValid) {
            response.put("message", "OTP verified successfully.");
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Invalid or expired OTP.");
            return ResponseEntity.status(400).body(response);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody UserRequest userRequest) {
        Map<String, String> response = new HashMap<>();

        boolean passwordUpdated = authService.updatePassword(userRequest.email(), userRequest.password());

        if (passwordUpdated) {
            response.put("message", "Password updated successfully.");
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Error updating password.");
            return ResponseEntity.status(400).body(response);
        }
    }
}
