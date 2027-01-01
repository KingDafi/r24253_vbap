package com.r24253.vbap.user.dto;

import com.r24253.vbap.address.AddressDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record UserUpdateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Min(0) @Max(150) Integer age,
        @Size(max = 30) String phone,
        @Valid AddressDto address) {
}
