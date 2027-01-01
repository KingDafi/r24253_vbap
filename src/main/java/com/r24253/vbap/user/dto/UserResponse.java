package com.r24253.vbap.user.dto;

import com.r24253.vbap.address.AddressDto;
import com.r24253.vbap.user.Role;
import com.r24253.vbap.user.User;

public record UserResponse(Long id, String name, String email, Role role, Integer age, String phone,
                           AddressDto address) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getAge(), user.getPhone(), AddressDto.from(user.getAddress()));
    }
}
