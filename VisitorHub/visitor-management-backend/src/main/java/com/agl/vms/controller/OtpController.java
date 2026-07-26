package com.agl.vms.controller;

import com.agl.vms.auth.AuthService;
import com.agl.vms.payload.OtpRequest;
import com.agl.vms.payload.UserRequest;
import com.agl.vms.service.OtpService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/vms/otp")
public class OtpController {
    @Autowired
    private OtpService otpService;

    @Autowired
    private AuthService authService;

    // Endpoint to generate OTP for the given email
    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generateOtp(@RequestBody OtpRequest otpRequest) throws MessagingException {
        Map<String, String> response = new HashMap<>();
        // Generate OTP and send it to the email
        otpService.generateOtp(otpRequest.email());
        response.put("message", "OTP sent successfully to " + otpRequest.email());
        return ResponseEntity.ok(response);
    }

    // Endpoint to verify the OTP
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
