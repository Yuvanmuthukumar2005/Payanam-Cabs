package com.payanam.cabs.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Repository.DriverRepository;


@RestController
@CrossOrigin
public class Controller {
	
	@Autowired
	DriverRepository driverRepo;
	
	@PostMapping("/driver/location")
	public void updateLocation(
	    @RequestParam Long driverId,
	    @RequestParam double lat,
	    @RequestParam double lng){

	    Driver d = driverRepo.findById(driverId).orElse(null);
	    if(d!=null){
	        d.setLatitude(lat);
	        d.setLongitude(lng);
	        driverRepo.save(d);
	    }
	}

}
