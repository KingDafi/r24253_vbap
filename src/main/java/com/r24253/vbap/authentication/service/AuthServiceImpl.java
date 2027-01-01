package com.r24253.vbap.authentication.service;

import com.r24253.vbap.user.UserRepository;
import com.r24253.vbap.dto.*;
import com.r24253.vbap.address.Address;
import com.r24253.vbap.user.User;
import com.r24253.vbap.exception.ConflictException;
import com.r24253.vbap.exception.InvalidCredentialsException;
import com.r24253.vbap.security.TokenService;
import com.r24253.vbap.user.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthServiceImpl(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAge(request.age());
        user.setPhone(request.phone());
        if (request.address() != null) {
            Address address = new Address();
            request.address().applyTo(address);
            user.setAddress(address);
        }
        return UserResponse.from(users.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().toLowerCase(Locale.ROOT))
                .filter(u -> u.getPasswordHash() != null
                        && passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        return tokenService.issueToken(user);
    }
}
