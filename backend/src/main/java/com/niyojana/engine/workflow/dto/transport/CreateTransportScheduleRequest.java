package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.enums.TripType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.util.Set;

public class CreateTransportScheduleRequest {

    @NotBlank(message = "routeId is mandatory")
    private String routeId;

    @NotBlank(message = "vehicleId is mandatory")
    private String vehicleId;

    @NotBlank(message = "driverId is mandatory")
    private String driverId;

    @NotNull(message = "tripType is mandatory")
    private TripType tripType;

    @NotBlank(message = "departureTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "departureTime must follow 24-hr HH:mm format")
    private String departureTime;

    @NotBlank(message = "expectedArrivalTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "expectedArrivalTime must follow 24-hr HH:mm format")
    private String expectedArrivalTime;

    @NotEmpty(message = "operatingDays must not be empty")
    private Set<DayOfWeek> operatingDays;

    public CreateTransportScheduleRequest() {
    }

    public CreateTransportScheduleRequest(String routeId, String vehicleId, String driverId, TripType tripType,
                                          String departureTime, String expectedArrivalTime, Set<DayOfWeek> operatingDays) {
        this.routeId = routeId;
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.tripType = tripType;
        this.departureTime = departureTime;
        this.expectedArrivalTime = expectedArrivalTime;
        this.operatingDays = operatingDays;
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
