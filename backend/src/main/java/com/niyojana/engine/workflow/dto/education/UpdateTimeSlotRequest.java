package com.niyojana.engine.workflow.dto.education;

import com.niyojana.engine.datamgmt.enums.SlotType;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;

public class UpdateTimeSlotRequest {

    private DayOfWeek dayOfWeek;

    private Integer periodIndex;

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "startTime must follow 24-hour HH:mm format")
    private String startTime;

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "endTime must follow 24-hour HH:mm format")
    private String endTime;

    private SlotType slotType;

    private Boolean isBreak;

    private String breakTitle;

    public UpdateTimeSlotRequest() {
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

    public Boolean getBreak() {
        return isBreak;
    }

    public void setBreak(Boolean aBreak) {
        isBreak = aBreak;
    }

    public String getBreakTitle() {
        return breakTitle;
    }

    public void setBreakTitle(String breakTitle) {
        this.breakTitle = breakTitle;
    }
}
