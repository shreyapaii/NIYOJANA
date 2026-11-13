package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.RoomType;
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

@Document(collection = "classrooms")
@CompoundIndexes({
        @CompoundIndex(name = "inst_room_building_unique_idx", def = "{'institutionId': 1, 'roomNumber': 1, 'building': 1}", unique = true),
        @CompoundIndex(name = "inst_roomtype_idx", def = "{'institutionId': 1, 'roomType': 1}")
})
public class Classroom {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

    @NotBlank(message = "roomNumber is mandatory")
    private String roomNumber;

    @NotBlank(message = "building is mandatory")
    private String building;

    @Min(value = 1, message = "capacity must be at least 1")
    private int capacity;

    @NotNull(message = "roomType is mandatory")
    private RoomType roomType = RoomType.LECTURE_HALL;

    private boolean active = true;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public Classroom() {
    }

    public Classroom(String institutionId, String roomNumber, String building, int capacity, RoomType roomType) {
        this.institutionId = institutionId;
        this.roomNumber = roomNumber;
        this.building = building;
        this.capacity = capacity;
        this.roomType = roomType;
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

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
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
