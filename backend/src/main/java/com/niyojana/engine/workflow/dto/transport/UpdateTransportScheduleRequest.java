package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.enums.TripType;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.util.Set;

public class UpdateTransportScheduleRequest {

    private String routeId;
    private String vehicleId;
    private String driverId;
    private TripType tripType;

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "departureTime must follow 24-hr HH:mm format")
    private String departureTime;

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "expectedArrivalTime must follow 24-hr HH:mm format")
    private String expectedArrivalTime;

    private Set<DayOfWeek> operatingDays;

    public UpdateTransportScheduleRequest() {
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public TripType getTripType() {
        return tripType;
    }

    public void setTripType(TripType tripType) {
        this.tripType = tripType;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getExpectedArrivalTime() {
        return expectedArrivalTime;
    }

    public void setExpectedArrivalTime(String expectedArrivalTime) {
        this.expectedArrivalTime = expectedArrivalTime;
    }

    public Set<DayOfWeek> getOperatingDays() {
        return operatingDays;
    }

    public void setOperatingDays(Set<DayOfWeek> operatingDays) {
        this.operatingDays = operatingDays;
    }
}
