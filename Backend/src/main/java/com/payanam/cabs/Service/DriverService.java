package com.payanam.cabs.Service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.payanam.cabs.DTO.DriverSignupRequest;
import com.payanam.cabs.DTO.LoginRequest;
import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Entity.User;
import com.payanam.cabs.Enum.DriverStatus;
import com.payanam.cabs.Enum.Role;
import com.payanam.cabs.Repository.DriverRepository;
import com.payanam.cabs.Repository.UserRepository;

@Service
public class DriverService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private DriverRepository driverRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /* ===================== DRIVER SIGNUP ===================== */
    public String signupDriver(DriverSignupRequest req) {

        if (!req.getPassword().equals(req.getConfirmPassword()))
            return "PASSWORD_MISMATCH";

        if (userRepo.findByEmail(req.getEmail()).isPresent())
            return "EMAIL_EXISTS";

        // Create User
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setMobile(req.getMobile());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(Role.DRIVER);

        userRepo.save(user);

        // Create Driver
        Driver driver = new Driver();
        driver.setUser(user);
        driver.setLicenseNo(req.getLicenseNo());
        driver.setVehicleNo(req.getVehicleNo());
        driver.setVehicleType(req.getVehicleType());
        driver.setVehicleModel(req.getVehicleModel());
        driver.setOnlineStatus(DriverStatus.OFFLINE);
        driver.setVerified(false);
        driver.setOnBreak(false);
        driver.setTodayEarnings(0);
        driver.setTotalTrips(0);

        driverRepo.save(driver);

        return "SUCCESS";
    }

    public Driver loginDriver(LoginRequest req) {

        User user = userRepo.findByEmail(req.getEmail()).orElse(null);
        if (user == null) return null;

        if (user.getRole() != Role.DRIVER) return null;

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword()))
            return null;

        Driver driver = driverRepo.findByUser(user).orElse(null);
        if (driver == null) return null;

        // 🔴 CHECK VERIFIED
        if (!driver.isVerified())
            throw new RuntimeException("NOT_VERIFIED");

        // 🔴 CHECK REJECTED
        if (driver.isRejected())
            throw new RuntimeException("REJECTED");

        return driver;
    }
    
    /* ===================== DRIVER STATUS ===================== */
    public Driver updateStatus(Long driverId, DriverStatus status) {
        Driver driver = driverRepo.findById(driverId).orElse(null);
        if (driver == null) return null;

        driver.setOnlineStatus(status);
        return driverRepo.save(driver);
    }

    /* ===================== BREAK TOGGLE ===================== */
    public Driver toggleBreak(Long driverId) {
        Driver driver = driverRepo.findById(driverId).orElse(null);
        if (driver == null) return null;

        boolean nowOnBreak = !driver.isOnBreak();
        driver.setOnBreak(nowOnBreak);

        // Driver stays ONLINE, but trip assignment will skip him
        if (nowOnBreak && driver.getOnlineStatus() != DriverStatus.ONLINE) {
            driver.setOnlineStatus(DriverStatus.ONLINE);
        }

        return driverRepo.save(driver);
    }


    /* ===================== DASHBOARD DATA ===================== */
    public Driver getDriverDashboard(Long driverId) {
        return driverRepo.findById(driverId).orElse(null);
    }

	
}

