package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.enums.VehicleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateBusVehicleRequest {

    @NotBlank(message = "registrationNumber is mandatory")
    private String registrationNumber;

    @NotBlank(message = "busNumber is mandatory")
    private String busNumber;

    @Min(value = 1, message = "capacity must be at least 1")
    private int capacity;

    @NotNull(message = "status is mandatory")
    private VehicleStatus status = VehicleStatus.ACTIVE;

    public CreateBusVehicleRequest() {
    }

    public CreateBusVehicleRequest(String registrationNumber, String busNumber, int capacity, VehicleStatus status) {
        this.registrationNumber = registrationNumber;
        this.busNumber = busNumber;
        this.capacity = capacity;
        this.status = status;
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

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }
}
