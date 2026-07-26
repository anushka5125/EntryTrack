package com.agl.vms.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "vms_otp")
public class Otp {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String otp;
    private LocalDateTime expirationTime;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public LocalDateTime getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(LocalDateTime expirationTime) {
        this.expirationTime = expirationTime;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Otp(Long id, String email, String otp, LocalDateTime expirationTime, LocalDateTime createdAt) {
        super();
        this.id = id;
        this.email = email;
        this.otp = otp;
        this.expirationTime = expirationTime;
        this.createdAt = createdAt;
    }

    public Otp() {
        super();
    }

    public Otp(String email, String otp, LocalDateTime expirationTime, LocalDateTime createdAt) {
        this.email = email;
        this.otp = otp;
        this.expirationTime = expirationTime;
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Otp [id=" + id + ", email=" + email + ", otp=" + otp + ", expirationTime=" + expirationTime
                + ", createdAt=" + createdAt + "]";
    }

}
