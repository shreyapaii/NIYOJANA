package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.enums.VehicleStatus;
import jakarta.validation.constraints.Min;

public class UpdateBusVehicleRequest {

    private String registrationNumber;
    private String busNumber;
    @Min(value = 1, message = "capacity must be at least 1")
    private Integer capacity;
    private VehicleStatus status;

    public UpdateBusVehicleRequest() {
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public void setBusNumber(String busNumber) {
        this.busNumber = busNumber;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }
}
