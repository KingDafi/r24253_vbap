package com.r24253.vbap.security;

import com.r24253.vbap.user.Role;
import org.springframework.security.oauth2.jwt.Jwt;

public record Requester(Long id, boolean admin) {

    public static Requester from(Jwt jwt) {
        return new Requester(Long.valueOf(jwt.getSubject()),
                Role.ADMIN.name().equals(jwt.getClaimAsString("role")));
    }
}
