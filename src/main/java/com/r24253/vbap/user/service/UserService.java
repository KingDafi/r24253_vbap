package com.r24253.vbap.user.service;

import com.r24253.vbap.dto.PageResponse;
import com.r24253.vbap.user.dto.UserResponse;
import com.r24253.vbap.user.dto.UserUpdateRequest;

public interface UserService {
    PageResponse<UserResponse> findAll(int page, int size);

    UserResponse findById(Long id);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);
}
