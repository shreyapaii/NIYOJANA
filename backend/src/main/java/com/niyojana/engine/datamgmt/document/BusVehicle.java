package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.VehicleStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "bus_vehicles")
@CompoundIndexes({
        @CompoundIndex(name = "inst_reg_unique_idx", def = "{'institutionId': 1, 'registrationNumber': 1}", unique = true),
        @CompoundIndex(name = "inst_bus_num_unique_idx", def = "{'institutionId': 1, 'busNumber': 1}", unique = true)
})
public class BusVehicle {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "registrationNumber is mandatory")
    private String registrationNumber;

    @NotBlank(message = "busNumber is mandatory")
    private String busNumber;

    @Min(value = 1, message = "capacity must be at least 1")
    private int capacity;

    @NotNull(message = "status is mandatory")
    private VehicleStatus status = VehicleStatus.ACTIVE;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public BusVehicle() {
    }

    public BusVehicle(String institutionId, String registrationNumber, String busNumber, int capacity) {
        this.institutionId = institutionId;
        this.registrationNumber = registrationNumber;
        this.busNumber = busNumber;
        this.capacity = capacity;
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
