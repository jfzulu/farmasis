package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.dto.UserRegistrationDto;
import dev.jfzulu.farmasis.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {
    User save(UserRegistrationDto registrationDto);
}
