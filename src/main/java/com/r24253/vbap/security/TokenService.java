package com.r24253.vbap.security;

import com.r24253.vbap.dto.TokenResponse;
import com.r24253.vbap.user.User;

public interface TokenService {
    TokenResponse issueToken(User user);
}
