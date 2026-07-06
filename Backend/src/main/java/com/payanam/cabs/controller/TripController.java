package com.payanam.cabs.controller;

import java.sql.Driver;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.payanam.cabs.Entity.Trip;
import com.payanam.cabs.Enum.TripStatus;
import com.payanam.cabs.Repository.TripRepository;
import com.payanam.cabs.Service.TripService;

@RestController
@RequestMapping("/trip")
@CrossOrigin
public class TripController {

    @Autowired
    private TripService tripService;
    
    @Autowired
    private TripRepository tripRepo;

    // 🚖 Passenger books a trip
    @PostMapping("/book")
    public Trip bookTrip(@RequestBody Trip trip) {
        return tripService.bookTrip(trip);
    }
    
    @GetMapping("/estimate")
    public double estimateFare(
        @RequestParam double pickupLat,
        @RequestParam double pickupLng,
        @RequestParam double dropLat,
        @RequestParam double dropLng
    ){
        return tripService.calculateFare(
            pickupLat, pickupLng,
            dropLat, dropLng
        );
    }


    // 🚕 Driver dashboard → current trip
    @GetMapping("/current/{driverId}")
    public ResponseEntity<Trip> currentTrip(@PathVariable Long driverId) {
    		Trip trip = tripService.getCurrentTrip(driverId);
    		
    		if(trip == null) {
    			return ResponseEntity.noContent().build();
    		}
    		
    		return ResponseEntity.ok(trip);
    }
    
    @GetMapping("/user/current/{name}")
    public Trip getCurrentTrip(@PathVariable String name){
        return tripService.getCurrentTripForUser(name);
    }	


    // ✅ Driver accepts trip
    @PutMapping("/accept/{tripId}")
    public Trip acceptTrip(@PathVariable Long tripId) {
        return tripService.acceptTrip(tripId);
    }

    // ❌ Driver rejects trip (auto reassign)
    @PutMapping("/reject/{tripId}")
    public Trip rejectTrip(@PathVariable Long tripId) {
        return tripService.rejectTrip(tripId);
    }

    // ▶️ Trip started
    @PutMapping("/start/{tripId}")
    public Trip startTrip(@PathVariable Long tripId) {
        return tripService.startTrip(tripId);
    }

    // ✅ Trip completed
    @PutMapping("/complete/{tripId}")
    public Trip completeTrip(@PathVariable Long tripId) {
        return tripService.completeTrip(tripId);
    }
    
    @GetMapping("/history/user/{name}")
    public List<Trip> userHistory(@PathVariable String name){
        return tripRepo.findByPassengerNameOrderByCreatedAtDesc(name);
    }

    @GetMapping("/history/driver/{name}")
    public List<Trip> driverHistory(@PathVariable String name){
        return tripRepo.findByDriver_User_NameOrderByCreatedAtDesc(name);
    }
    
    @PutMapping("/cancel/{tripId}")
    public Trip cancelTrip(@PathVariable Long tripId){
        return tripService.cancelTripByUser(tripId);
    }


    
}
