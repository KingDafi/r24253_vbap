package com.r24253.vbap.User.Controllers;

import com.r24253.vbap.User.Address;
import com.r24253.vbap.User.AddressRepository;
import com.r24253.vbap.User.User;
import com.r24253.vbap.User.UserRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/v1/user")
public class UserController {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    public UserController(UserRepository userRepository, AddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    @PostMapping
    public User createUser() {
        Address address = new Address("123 Main St", "Springfield", "IL", "62701", "USA");

        User user = new User();
        user.setName("Bob");
        user.setEmail("bob@example.com");
        user.setAge(30);
        user.setAddress(addressRepository.save(address));

        return userRepository.save(user);
    }
}