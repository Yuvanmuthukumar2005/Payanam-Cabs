package com.payanam.cabs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.payanam.cabs.DTO.DriverSignupRequest;
import com.payanam.cabs.DTO.LoginRequest;
import com.payanam.cabs.DTO.LoginResponse;
import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Enum.DriverStatus;
import com.payanam.cabs.Service.DriverService;
import com.payanam.cabs.Service.TripService;
import com.payanam.cabs.util.JwtUtil;

@RestController
@RequestMapping("/driver")
@CrossOrigin
public class DriverController {

    @Autowired
    private DriverService driverService;
    
    @Autowired
    private JwtUtil jwtUtil;
    

    /* ===================== SIGNUP ===================== */
    @PostMapping("/signup")
    public String signup(@RequestBody DriverSignupRequest req) {
        return driverService.signupDriver(req);
    }

    /* ===================== LOGIN ===================== */

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {

        try {

            Driver driver = driverService.loginDriver(req);

            if(driver == null)
                throw new RuntimeException("INVALID");

            String token = jwtUtil.generateToken(driver.getUser().getEmail());

            return new LoginResponse(
                token,
                driver.getId(),
                driver.getUser().getName()
            );

        } catch (RuntimeException e){

            if(e.getMessage().equals("NOT_VERIFIED"))
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "NOT_VERIFIED"
                );

            if(e.getMessage().equals("REJECTED"))
                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "REJECTED"
                );

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "INVALID_LOGIN"
            );
        }
    }

    /* ===================== DASHBOARD ===================== */
    @GetMapping("/{driverId}/dashboard")
    public Driver dashboard(@PathVariable Long driverId) {
        return driverService.getDriverDashboard(driverId);
    }

    /* ===================== STATUS ===================== */
    @PutMapping("/{driverId}/status")
    public Driver updateStatus(
            @PathVariable Long driverId,
            @RequestParam DriverStatus status) {

        return driverService.updateStatus(driverId, status);
    }

    /* ===================== BREAK ===================== */
    @PutMapping("/{driverId}/break")
    public Driver toggleBreak(@PathVariable Long driverId) {
        return driverService.toggleBreak(driverId);
    }
    
    
  

    
}
