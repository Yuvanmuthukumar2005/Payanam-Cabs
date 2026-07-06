package com.payanam.cabs.DTO;

import com.payanam.cabs.Enum.DriverStatus;

public class DriverDashboardResponse {
	
	private String name;
    private DriverStatus status;
    private boolean onBreak;
    private int todayTrips;
    private double todayEarnings;
    private double incentives;
    
 // getters & setters
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public DriverStatus getStatus() {
        return status;
    }
    public void setStatus(DriverStatus status) {
        this.status = status;
    }
    public boolean isOnBreak() {
        return onBreak;
    }
    public void setOnBreak(boolean onBreak) {
        this.onBreak = onBreak;
    }
    public int getTodayTrips() {
        return todayTrips;
    }
    public void setTodayTrips(int todayTrips) {
        this.todayTrips = todayTrips;
    }
    public double getTodayEarnings() {
        return todayEarnings;
    }
    public void setTodayEarnings(double todayEarnings) {
        this.todayEarnings = todayEarnings;
    }
    public double getIncentives() {
        return incentives;
    }
    public void setIncentives(double incentives) {
        this.incentives = incentives;
    }
}
