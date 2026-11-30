package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateClassroomRequest {

    @NotBlank(message = "roomNumber is mandatory")
    private String roomNumber;

    @NotBlank(message = "building is mandatory")
    private String building;

    @Min(value = 1, message = "capacity must be at least 1")
    private int capacity;

    @NotNull(message = "roomType is mandatory")
    private RoomType roomType = RoomType.LECTURE_HALL;

    public CreateClassroomRequest() {
    }

    public CreateClassroomRequest(String roomNumber, String building, int capacity, RoomType roomType) {
        this.roomNumber = roomNumber;
        this.building = building;
        this.capacity = capacity;
        this.roomType = roomType;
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
}
