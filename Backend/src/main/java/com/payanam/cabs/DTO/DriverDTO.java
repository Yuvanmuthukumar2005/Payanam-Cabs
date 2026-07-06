package com.payanam.cabs.DTO;

import com.payanam.cabs.Entity.Driver;

public class DriverDTO {

	private Long id;
    private String name;
    private String mobile;
    private String vehicleNo;
    private String vehicleModel;
    private double latitude;
    private double longitude;

    // constructor
    public DriverDTO(Driver d){
        this.id = d.getId();
        this.name = d.getUser().getName();
        this.mobile = d.getUser().getMobile();
        this.vehicleNo = d.getVehicleNo();
        this.vehicleModel = d.getVehicleModel();
        this.latitude = d.getLatitude();
        this.longitude = d.getLongitude();
    }
}
