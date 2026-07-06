package com.payanam.cabs.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.payanam.cabs.DTO.LoginRequest;
import com.payanam.cabs.DTO.UserSignupRequest;
import com.payanam.cabs.Service.AuthService;

@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/user/signup")
    public String userSignup(@RequestBody UserSignupRequest req) {
        return authService.signupUser(req);
    }

    @PostMapping("/user/login")
    public Map<String, Object> login(@RequestBody LoginRequest req){
        return authService.login(req);
    }
}
