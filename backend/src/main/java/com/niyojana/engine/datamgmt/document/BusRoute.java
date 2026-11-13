package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.embedded.BusStop;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "bus_routes")
@CompoundIndexes({
        @CompoundIndex(name = "inst_route_name_unique_idx", def = "{'institutionId': 1, 'routeName': 1}", unique = true),
        @CompoundIndex(name = "inst_route_active_idx", def = "{'institutionId': 1, 'active': 1}")
})
public class BusRoute {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "routeName is mandatory")
    private String routeName;

    @NotBlank(message = "startLocation is mandatory")
    private String startLocation;

    @NotBlank(message = "endLocation is mandatory")
    private String endLocation;

    private List<BusStop> stops = new ArrayList<>();

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public BusRoute() {
    }

    public BusRoute(String institutionId, String routeName, String startLocation, String endLocation) {
        this.institutionId = institutionId;
        this.routeName = routeName;
        this.startLocation = startLocation;
        this.endLocation = endLocation;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInstitutionId() {
        return institutionId;
    }

    public void setInstitutionId(String institutionId) {
        this.institutionId = institutionId;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
