package com.booking.booking.controller;

import com.booking.booking.dto.AuthRequest;
import com.booking.booking.dto.AuthResponse;
import com.booking.booking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@RequestBody AuthRequest request) {
        return userService.register(request);
    }

    @PostMapping("/auth")
    public AuthResponse authenticate(@RequestBody AuthRequest request) {
        return userService.authenticate(request);
    }
}


