package com.r24253.vbap.dto;

import com.r24253.vbap.address.AddressDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.nio.charset.StandardCharsets;

public record RegisterRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @Min(0) @Max(150) Integer age,
        @Size(max = 30) String phone,
        @Valid AddressDto address) {

    @Schema(hidden = true)
    @AssertTrue(message = "password must be at most 72 bytes")
    public boolean isPasswordShortEnough() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
