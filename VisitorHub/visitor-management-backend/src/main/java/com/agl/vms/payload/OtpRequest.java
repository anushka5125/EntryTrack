package com.agl.vms.payload;

import java.time.LocalDateTime;

public record OtpRequest(
        Long id,
        String email,
        String otp,
        LocalDateTime expirationTime,
        LocalDateTime createdAt
) {
}
