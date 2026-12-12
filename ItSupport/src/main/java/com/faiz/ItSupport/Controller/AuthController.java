package com.faiz.ItSupport.Controller;

import com.faiz.ItSupport.DTO.RegisterRequest;
import com.faiz.ItSupport.DTO.UserResponse;
import com.faiz.ItSupport.Entity.Role;
import com.faiz.ItSupport.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) { this.userService = userService; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest req) {
        return userService.createUser(req, Role.EMPLOYEE);   // public signup = EMPLOYEE only
    }

    @GetMapping("/me")
    public UserResponse me(Authentication auth) {
        return userService.getByEmail(auth.getName());
    }
}