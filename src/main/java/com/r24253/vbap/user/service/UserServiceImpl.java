package com.r24253.vbap.user.service;

import com.r24253.vbap.user.UserRepository;
import com.r24253.vbap.dto.PageResponse;
import com.r24253.vbap.user.dto.UserResponse;
import com.r24253.vbap.user.dto.UserUpdateRequest;
import com.r24253.vbap.address.Address;
import com.r24253.vbap.user.User;
import com.r24253.vbap.exception.ConflictException;
import com.r24253.vbap.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository users;

    public UserServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> findAll(int page, int size) {
        return PageResponse.from(users.findAll(PageRequest.of(page, size, Sort.by("id"))), UserResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return UserResponse.from(get(id));
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = get(id);
        String email = request.email().toLowerCase(Locale.ROOT);
        if (users.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("Email is already registered");
        }
        user.setName(request.name());
        user.setEmail(email);
        user.setAge(request.age());
        user.setPhone(request.phone());
        if (request.address() == null) {
            user.setAddress(null);
        } else {
            if (user.getAddress() == null) {
                user.setAddress(new Address());
            }
            request.address().applyTo(user.getAddress());
        }
        return UserResponse.from(user);
    }

    @Override
    public void delete(Long id) {
        // Removes the user_invoices rows and the address too; the invoices themselves stay.
        users.delete(get(id));
    }

    private User get(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
