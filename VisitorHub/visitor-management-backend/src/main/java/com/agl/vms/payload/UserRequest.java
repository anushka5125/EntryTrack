package com.agl.vms.payload;

public record UserRequest(Long id, String username, String email, String password, String role) {
}
