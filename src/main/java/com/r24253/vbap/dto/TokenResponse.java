package com.r24253.vbap.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
