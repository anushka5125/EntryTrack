package com.agl.vms.payload;

public record RegisterRequest(String username, String email, String password, String role) {

}
