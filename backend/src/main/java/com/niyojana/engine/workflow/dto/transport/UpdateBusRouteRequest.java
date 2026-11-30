package com.niyojana.engine.workflow.dto.transport;

import com.niyojana.engine.datamgmt.embedded.BusStop;

import java.util.List;

public class UpdateBusRouteRequest {

    private String routeName;
    private String startLocation;
    private String endLocation;
    private List<BusStop> stops;
    private Boolean active;

    public UpdateBusRouteRequest() {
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
        this.stops = stops;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
