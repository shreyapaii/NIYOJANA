package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.SlotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;

public class CreateTimeSlotRequest {

    @NotNull(message = "dayOfWeek is mandatory")
    private DayOfWeek dayOfWeek;

    private Integer periodIndex;

    @NotBlank(message = "startTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "startTime must follow 24-hour HH:mm format")
    private String startTime;

    @NotBlank(message = "endTime is mandatory")
    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "endTime must follow 24-hour HH:mm format")
    private String endTime;

    @NotNull(message = "slotType is mandatory")
    private SlotType slotType = SlotType.ACADEMIC_PERIOD;

    private boolean isBreak = false;

    private String breakTitle;

    public CreateTimeSlotRequest() {
    }

    public CreateTimeSlotRequest(DayOfWeek dayOfWeek, Integer periodIndex, String startTime, String endTime, SlotType slotType, boolean isBreak, String breakTitle) {
        this.dayOfWeek = dayOfWeek;
        this.periodIndex = periodIndex;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotType = slotType;
        this.isBreak = isBreak;
        this.breakTitle = breakTitle;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public Integer getPeriodIndex() {
        return periodIndex;
    }

    public void setPeriodIndex(Integer periodIndex) {
        this.periodIndex = periodIndex;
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

    public SlotType getSlotType() {
        return slotType;
    }

    public void setSlotType(SlotType slotType) {
        this.slotType = slotType;
    }

    public boolean isBreak() {
        return isBreak;
    }

    public void setBreak(boolean aBreak) {
        isBreak = aBreak;
    }

    public String getBreakTitle() {
        return breakTitle;
    }

    public void setBreakTitle(String breakTitle) {
        this.breakTitle = breakTitle;
    }
}
