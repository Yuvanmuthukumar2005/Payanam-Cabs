package com.payanam.cabs.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Entity.Trip;
import com.payanam.cabs.Enum.DriverStatus;
import com.payanam.cabs.Enum.TripStatus;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

	
	
	
	Optional<Trip>findByDriverAndStatusIn(
				Driver driver,
				List<TripStatus>statuses
			);

	Optional<Trip> findTopByPassengerNameAndStatusInOrderByCreatedAtDesc(String passengerName, List<TripStatus> of);
	
	List<Trip> findByPassengerNameOrderByCreatedAtDesc(String passengerName);

	List<Trip> findByDriver_User_NameOrderByCreatedAtDesc(String name);
	
}
