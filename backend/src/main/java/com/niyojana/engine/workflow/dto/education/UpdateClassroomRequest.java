package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.RoomType;
import jakarta.validation.constraints.Min;

public class UpdateClassroomRequest {

    private String roomNumber;

    private String building;

    @Min(value = 1, message = "capacity must be at least 1")
    private Integer capacity;

    private RoomType roomType;

    private Boolean active;

    public UpdateClassroomRequest() {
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

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
