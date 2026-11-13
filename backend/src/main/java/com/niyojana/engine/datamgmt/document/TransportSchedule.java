package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.TripType;
import com.niyojana.engine.datamgmt.validation.TimeInterval;
import com.niyojana.engine.datamgmt.validation.ValidTimeRange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Institutional Transit Schedule
 * Operates autonomously within the Transportation Workspace.
 */
@Document(collection = "transport_schedules")
@CompoundIndexes({
        @CompoundIndex(name = "inst_route_trip_idx", def = "{'institutionId': 1, 'routeId': 1, 'tripType': 1}"),
        @CompoundIndex(name = "inst_vehicle_idx", def = "{'institutionId': 1, 'vehicleId': 1}"),
        @CompoundIndex(name = "inst_driver_idx", def = "{'institutionId': 1, 'driverId': 1}")
})
@ValidTimeRange
public class TransportSchedule implements TimeInterval {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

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

    @NotEmpty(message = "At least one operating day must be configured")
    private Set<DayOfWeek> operatingDays = new HashSet<>();

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public TransportSchedule() {
    }

    public TransportSchedule(String institutionId, String routeId, String vehicleId, String driverId,
                             TripType tripType, String departureTime, String expectedArrivalTime, Set<DayOfWeek> operatingDays) {
        this.institutionId = institutionId;
        this.routeId = routeId;
        this.vehicleId = vehicleId;
        this.driverId = driverId;
        this.tripType = tripType;
        this.departureTime = departureTime;
        this.expectedArrivalTime = expectedArrivalTime;
        this.operatingDays = operatingDays != null ? operatingDays : new HashSet<>();
    }

    @Override
    public String getStartTime() {
        return departureTime;
    }

    @Override
    public String getEndTime() {
        return expectedArrivalTime;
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
        this.operatingDays = operatingDays != null ? operatingDays : new HashSet<>();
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
