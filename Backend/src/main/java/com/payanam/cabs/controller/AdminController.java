package com.payanam.cabs.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Entity.Trip;
import com.payanam.cabs.Repository.DriverRepository;
import com.payanam.cabs.Repository.TripRepository;
import com.payanam.cabs.Service.MailService;

@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private DriverRepository driverRepo;

    @Autowired
    private TripRepository tripRepo;
    
    @Autowired
    private MailService mailService;

    /* ================= PENDING DRIVERS ================= */
    @GetMapping("/drivers/pending")
    public List<Driver> pendingDrivers() {
        return driverRepo.findByVerifiedFalse();
    }

    /* ================= ALL DRIVERS ================= */
    @GetMapping("/drivers")
    public List<Driver> allDrivers() {
        return driverRepo.findAll();
    }

    /* ================= VERIFY DRIVER ================= */
    @PutMapping("/driver/{id}/verify")
    public Driver verifyDriver(@PathVariable Long id) {
        Driver d = driverRepo.findById(id).orElse(null);
        if (d == null) return null;

        d.setVerified(true);
        Driver saved = driverRepo.save(d);

        mailService.sendDriverStatusMail(saved.getUser().getEmail(), "approved");

        return saved;
    }
    
    /* ================= REJECT DRIVER ================= */
    @PutMapping("/driver/{id}/reject")
    public void rejectDriver(@PathVariable Long id) {
        Driver d = driverRepo.findById(id).orElse(null);
        if (d != null) {
            d.setRejected(true);
            driverRepo.save(d);

            mailService.sendDriverStatusMail(d.getUser().getEmail(), "rejected");

            driverRepo.deleteById(id);
        }
    }

    /* ================= ALL TRIPS ================= */
    @GetMapping("/trips")
    public List<Trip> allTrips() {
        return tripRepo.findAll();
    }
}
