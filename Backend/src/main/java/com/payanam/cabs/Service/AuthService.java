package com.payanam.cabs.Service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.payanam.cabs.DTO.LoginRequest;
import com.payanam.cabs.DTO.UserSignupRequest;
import com.payanam.cabs.Entity.User;
import com.payanam.cabs.Enum.Role;
import com.payanam.cabs.Repository.UserRepository;
import com.payanam.cabs.util.JwtUtil;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepo;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public String signupUser(UserSignupRequest req) {

        if (userRepo.findByEmail(req.getEmail()).isPresent()) {
            return "EMAIL_EXISTS";
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        
        
        user.setRole(Role.USER);
 

        userRepo.save(user);
        return "SUCCESS";
    }

    public Map<String, Object> login(LoginRequest req) {

        Map<String, Object> response = new HashMap<>();

        User user = userRepo.findByEmail(req.getEmail()).orElse(null);
        System.out.println("RAW PASSWORD: " + req.getPassword());
        System.out.println("DB PASSWORD: " + user.getPassword());
        System.out.println(
          "MATCHES: " + passwordEncoder.matches(req.getPassword(), user.getPassword())
        );

        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            response.put("status", "INVALID");
            return response;
        }

        if (user.getRole() != Role.USER) {
            response.put("status", "NOT_USER");
            return response;
        }

        String token = jwtUtil.generateToken(user.getEmail());

        response.put("status", "SUCCESS");
        response.put("token", token);
        response.put("userId", user.getId());
        response.put("name", user.getName());

        return response;
    }

}

