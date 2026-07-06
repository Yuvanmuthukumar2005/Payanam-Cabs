package com.payanam.cabs.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Entity.Trip;
import com.payanam.cabs.Enum.DriverStatus;
import com.payanam.cabs.Enum.TripStatus;
import com.payanam.cabs.Repository.DriverRepository;
import com.payanam.cabs.Repository.TripRepository;

@Service
public class TripService {
	
	@Autowired
	private DriverRepository driverRepo;
	
	@Autowired 
	private TripRepository tripRepo;
	
	
	public Trip startTrip(Long tripId) {
        Trip trip = tripRepo.findById(tripId).orElse(null);
        if (trip == null) return null;

        trip.setStatus(TripStatus.STARTED);
        return tripRepo.save(trip);
    }
	
	public double calculateFare(
		    double lat1,double lon1,
		    double lat2,double lon2){

		    int base = 40;

		    double dist = distance(lat1,lon1,lat2,lon2);

		    return Math.round(base + dist * 12);
		}

	
	public Trip completeTrip(Long tripId) {
		Trip trip = tripRepo.findById(tripId).orElse(null);
		
		if(trip == null) return null;

		
		trip.setStatus(TripStatus.COMPLETED);

		
		Driver driver =  trip.getDriver();
		driver.setTotalTrips(driver.getTotalTrips()+1);
		driver.setTodayEarnings(
				driver.getTodayEarnings()+trip.getFare()
				);
		
		driverRepo.save(driver);
		return tripRepo.save(trip);
	}
	
	public Trip getCurrentTrip(Long driverId) {

	    Driver driver = driverRepo.findById(driverId).orElse(null);
	    if(driver == null) return null;

	    return tripRepo.findByDriverAndStatusIn(
	        driver,
	        List.of(
	            TripStatus.ASSIGNED,
	            TripStatus.ACCEPTED,
	            TripStatus.STARTED,
	            TripStatus.CANCELLED_BY_USER   // ✅ ADD THIS
	        )
	    ).orElse(null);
	}
	
	public Trip getCurrentTripForUser(String passengerName){
	    return tripRepo
	        .findTopByPassengerNameAndStatusInOrderByCreatedAtDesc(
	            passengerName,
	            List.of(
	                TripStatus.ASSIGNED,
	                TripStatus.ACCEPTED,
	                TripStatus.STARTED,
	                TripStatus.COMPLETED,         // optional
	                TripStatus.CANCELLED_BY_USER 
	            )
	        ).orElse(null);
	}

	
	public Trip bookTrip(Trip trip) {
		
		int base_price = 40;

		System.out.println("Trip received: " + trip.getPickup());
		
	    trip.setStatus(TripStatus.REQUESTED);
	    trip.setCreatedAt(LocalDateTime.now());
	    trip.setDriver(null);
	   
	    
	 // SIMPLE FARE
	    double dist = distance(
	        trip.getPickupLat(),
	        trip.getPickupLng(),
	        trip.getDropLat(),
	        trip.getDropLng()
	    );

	    trip.setFare(Math.round(base_price + dist * 12));

	    Trip savedTrip = tripRepo.save(trip);
	    
	    assignNearestDriver(savedTrip);

	    return savedTrip;
	}

	
	private double distance(double lat1, double lon1,
            double lat2, double lon2) {

		final int R = 6371; // Earth radius in km
		
		double dLat = Math.toRadians(lat2 - lat1);
		double dLon = Math.toRadians(lon2 - lon1);
		
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
		+ Math.cos(Math.toRadians(lat1))
		* Math.cos(Math.toRadians(lat2))
		* Math.sin(dLon / 2)
		* Math.sin(dLon / 2);
		
		double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
		
		return R * c;
	}



	
	public void assignNearestDriver(Trip trip) {

	    List<Driver> drivers =
	        driverRepo.findByOnlineStatusAndOnBreakFalseAndVerifiedTrue(
	            DriverStatus.ONLINE
	        );

	    Driver nearest = null;
	    double minDistance = Double.MAX_VALUE;

	    for (Driver driver : drivers) {
	    	
	    	    // ❌ skip rejected driver
	    	    if(trip.getRejectedDriverId() != null &&
	    	       driver.getId().equals(trip.getRejectedDriverId()))
	    	        continue;


	        boolean hasActiveTrip =
	            tripRepo.findByDriverAndStatusIn(driver,
	                List.of(
	                    TripStatus.ASSIGNED,
	                    TripStatus.ACCEPTED,
	                    TripStatus.STARTED
	                )
	            ).isPresent();

	        if (hasActiveTrip) continue;

	        double dist = distance(
	        	    trip.getPickupLat(),
	        	    trip.getPickupLng(),
	        	    driver.getLatitude(),    // ✅ correct
	        	    driver.getLongitude()
	        	);

	        if (dist < minDistance) {
	            minDistance = dist;
	            nearest = driver;
	        }
	    }

	    if (nearest != null) {
	        trip.setDriver(nearest);
	        trip.setStatus(TripStatus.ASSIGNED);
	        tripRepo.save(trip);
	    }
	}

	
	public Trip acceptTrip(Long tripId) {
	    Trip trip = tripRepo.findById(tripId).orElse(null);
	    if (trip == null) return null;

	    if (trip.getStatus() != TripStatus.ASSIGNED) {
	        return trip; // already handled
	    }

	    trip.setStatus(TripStatus.ACCEPTED);
	    return tripRepo.save(trip);
	}

	public Trip rejectTrip(Long tripId) {

	    Trip trip = tripRepo.findById(tripId).orElse(null);
	    if (trip == null) return null;

	    Driver rejectedDriver = trip.getDriver();

	    trip.setStatus(TripStatus.REJECTED);
	    trip.setDriver(null);

	    // Save rejected driver
	    trip.setRejectedDriverId(rejectedDriver.getId());

	    tripRepo.save(trip);

	    assignNearestDriver(trip);

	    return trip;
	}
	
	public Trip cancelTripByUser(Long tripId){

	    Trip trip = tripRepo.findById(tripId).orElse(null);
	    if(trip == null) return null;

	    if(trip.getStatus() == TripStatus.COMPLETED)
	        return trip;

	    trip.setStatus(TripStatus.CANCELLED_BY_USER);
	    trip.setDriver(null);

	    return tripRepo.save(trip);
	}




}
