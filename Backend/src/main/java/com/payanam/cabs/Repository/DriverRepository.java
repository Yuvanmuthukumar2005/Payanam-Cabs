package com.payanam.cabs.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.payanam.cabs.Entity.Driver;
import com.payanam.cabs.Entity.User;
import com.payanam.cabs.Enum.DriverStatus;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

	Optional<Driver> findByUser(User user);
	
	List<Driver>findByOnlineStatusAndOnBreakFalseAndVerifiedTrue(
			DriverStatus status
			);

	List<Driver> findByVerifiedFalse();

	List<Driver> findByRejectedTrue();
	
}

