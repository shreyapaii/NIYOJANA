package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.embedded.BusStop;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

public class CreateBusRouteRequest {

    @NotBlank(message = "routeName is mandatory")
    private String routeName;

    @NotBlank(message = "startLocation is mandatory")
    private String startLocation;

    @NotBlank(message = "endLocation is mandatory")
    private String endLocation;

    private List<BusStop> stops = new ArrayList<>();

    public CreateBusRouteRequest() {
    }

    public CreateBusRouteRequest(String routeName, String startLocation, String endLocation, List<BusStop> stops) {
        this.routeName = routeName;
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.stops = stops != null ? stops : new ArrayList<>();
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public void setEndLocation(String endLocation) {
        this.endLocation = endLocation;
    }

    public List<BusStop> getStops() {
        return stops;
    }

    public void setStops(List<BusStop> stops) {
        this.stops = stops != null ? stops : new ArrayList<>();
    }
}
