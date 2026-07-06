package com.payanam.cabs.DTO;

public class LoginResponse {

    private String token;
    private Long driverId;
    private String driverName;

    public LoginResponse(String token, Long driverId, String driverName){
        this.token = token;
        this.driverId = driverId;
        this.driverName = driverName;
    }

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Long getDriverId() {
		return driverId;
	}

	public void setDriverId(Long driverId) {
		this.driverId = driverId;
	}

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

    
}