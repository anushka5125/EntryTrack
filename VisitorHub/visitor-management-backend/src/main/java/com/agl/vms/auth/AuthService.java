package com.agl.vms.auth;

import com.agl.vms.entity.User;
import com.agl.vms.exceptions.GenericException;
import com.agl.vms.exceptions.InvalidUserCredentialsException;
import com.agl.vms.exceptions.UserNotFoundException;
import com.agl.vms.jwt.JwtUtil;
import com.agl.vms.payload.LoginRequest;
import com.agl.vms.payload.RegisterRequest;
import com.agl.vms.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.username())
                .orElseThrow(() -> new InvalidUserCredentialsException("User not found"));

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new InvalidUserCredentialsException("Invalid credentials");
        }

        return jwtUtil.generateToken(user);
    }

    public void register(RegisterRequest registerRequest) {
        if (userRepository.findByUsername(registerRequest.username()).isPresent()) {
            throw new GenericException("Username already exists");
        }

        User user = new User();
        user.setUsername(registerRequest.username());
        user.setEmail(registerRequest.email());
        user.setPassword(passwordEncoder.encode(registerRequest.password()));
        user.setRole(registerRequest.role());

        userRepository.save(user);
    }

    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    public boolean updatePassword(String email, String newPassword) {
        // Find the user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User could not be found"));

        if (user != null) {
            // Encrypt the password before saving it
            String encryptedPassword = passwordEncoder.encode(newPassword);

            // Set the new password in the user entity
            user.setPassword(encryptedPassword);

            // Save the user with the updated password
            userRepository.save(user);
            return true; // Password updated successfully
        } else {
            return false; // User not found
        }
    }
}
