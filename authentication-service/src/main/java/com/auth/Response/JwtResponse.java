package com.auth.Response;

import java.util.List;

public record JwtResponse(
        String token,
        String type,
        long id,
        String username,
        String email,
        List<String> roles
) {
    public JwtResponse(String token, long id, String username, String email, List<String> roles) {
        this(token, "Bearer", id, username, email, roles); // Default value for `type`
    }
}
