package com.agl.vms.service;

import com.agl.vms.entity.Otp;
import com.agl.vms.entity.User;
import com.agl.vms.exceptions.UserNotFoundException;
import com.agl.vms.repository.OtpRepository;
import com.agl.vms.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class OtpService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OtpService.class);

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    public void generateOtp(String email) throws MessagingException {
        // Check if the user exists
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("No user found with email: " + email));

        // Check and delete existing OTP if present
        otpRepository.findByEmail(user.getEmail()).ifPresent(otpRepository::delete);

        // Generate a random OTP
        String otp = generateRandomOtp();
        LOGGER.info("Generated OTP for email {}: {}", email, otp);

        // Set expiration time and create OTP entity
        LocalDateTime expirationTime = LocalDateTime.now().plusMinutes(5);
        Otp otpEntity = new Otp(email, otp, expirationTime, LocalDateTime.now());

        // Save and send the OTP
        otpRepository.save(otpEntity);
        emailService.sendOtpEmailNotification(otpEntity);
    }

    public boolean verifyOtp(String email, String otp) {
        Optional<Otp> otpEntity = otpRepository.findByEmail(email);
        if (otpEntity.isPresent()) {
            Otp otpData = otpEntity.get();
            if (otpData.getOtp().equals(otp) && otpData.getExpirationTime().isAfter(LocalDateTime.now())) {
                otpRepository.delete(otpData);
                return true;
            }
        }
        return false;
    }

    private String generateRandomOtp() {
        Random random = new Random();
        int otp = 1000 + random.nextInt(9000); // Generate a number between 1000 and 9999
        return String.valueOf(otp);
    }

}
