package com.niyojana.engine.datamgmt.embedded;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class BusStop {

    @NotBlank(message = "Stop name is mandatory")
    private String stopName;

    @Min(value = 1, message = "Sequence must be at least 1")
    private int sequence;

    @Min(value = 0, message = "Arrival offset minutes cannot be negative")
    private int arrivalOffsetMinutes;

    public BusStop() {
    }

    public BusStop(String stopName, int sequence, int arrivalOffsetMinutes) {
        this.stopName = stopName;
        this.sequence = sequence;
        this.arrivalOffsetMinutes = arrivalOffsetMinutes;
    }

    public String getStopName() {
        return stopName;
    }

    public void setStopName(String stopName) {
        this.stopName = stopName;
    }

    public int getSequence() {
        return sequence;
    }

    public void setSequence(int sequence) {
        this.sequence = sequence;
    }

    public int getArrivalOffsetMinutes() {
        return arrivalOffsetMinutes;
    }

    public void setArrivalOffsetMinutes(int arrivalOffsetMinutes) {
        this.arrivalOffsetMinutes = arrivalOffsetMinutes;
    }
}
