package com.niyojana.engine.workflow.dto.personal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class CreatePersonalEventRequest {

    @NotBlank(message = "title is mandatory")
    private String title;

    private String description;

    @NotNull(message = "eventDate is mandatory")
    private LocalDate eventDate;

    @NotBlank(message = "startTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "startTime must follow 24-hr HH:mm format")
    private String startTime;

    @NotBlank(message = "endTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "endTime must follow 24-hr HH:mm format")
    private String endTime;

    @Min(value = 0, message = "reminderMinutes must be >= 0")
    private int reminderMinutes = 15;

    public CreatePersonalEventRequest() {
    }

    public CreatePersonalEventRequest(String title, String description, LocalDate eventDate, String startTime, String endTime, int reminderMinutes) {
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reminderMinutes = reminderMinutes;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getReminderMinutes() {
        return reminderMinutes;
    }

    public void setReminderMinutes(int reminderMinutes) {
        this.reminderMinutes = reminderMinutes;
    }
}
