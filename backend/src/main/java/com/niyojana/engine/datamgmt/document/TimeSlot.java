package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.enums.SlotType;
import com.niyojana.engine.datamgmt.validation.TimeInterval;
import com.niyojana.engine.datamgmt.validation.ValidTimeRange;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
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

/**
 * Time Slot Document
 * 
 * Rules:
 * - If slotType == ACADEMIC_PERIOD: periodIndex in 1..8 and isBreak == false
 * - If slotType == BREAK_PERIOD: periodIndex is null and isBreak == true
 * - startTime and endTime follow 24-hr HH:mm format and startTime < endTime
 */
@Document(collection = "time_slots")
@CompoundIndexes({
        @CompoundIndex(name = "inst_day_start_unique_idx", def = "{'institutionId': 1, 'dayOfWeek': 1, 'startTime': 1}", unique = true),
        @CompoundIndex(
                name = "inst_day_period_unique_idx",
                def = "{'institutionId': 1, 'dayOfWeek': 1, 'periodIndex': 1}",
                unique = true,
                partialFilter = "{'slotType': 'ACADEMIC_PERIOD'}"
        )
})
@ValidTimeRange
public class TimeSlot implements TimeInterval {

    @Id
    private String id;

    @NotBlank(message = "institutionId is mandatory")
    private String institutionId;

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

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public TimeSlot() {
    }

    /**
     * Factory for Academic Periods (1..8)
     */
    public static TimeSlot createAcademicPeriod(String institutionId, DayOfWeek dayOfWeek, int periodIndex, String startTime, String endTime) {
        TimeSlot slot = new TimeSlot();
        slot.setInstitutionId(institutionId);
        slot.setDayOfWeek(dayOfWeek);
        slot.setPeriodIndex(periodIndex);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setSlotType(SlotType.ACADEMIC_PERIOD);
        slot.setBreak(false);
        return slot;
    }

    /**
     * Factory for Break Intervals (periodIndex = null, isBreak = true)
     */
    public static TimeSlot createBreakSlot(String institutionId, DayOfWeek dayOfWeek, String breakTitle, String startTime, String endTime) {
        TimeSlot slot = new TimeSlot();
        slot.setInstitutionId(institutionId);
        slot.setDayOfWeek(dayOfWeek);
        slot.setPeriodIndex(null);
        slot.setStartTime(startTime);
        slot.setEndTime(endTime);
        slot.setSlotType(SlotType.BREAK_PERIOD);
        slot.setBreak(true);
        slot.setBreakTitle(breakTitle);
        return slot;
    }

    @AssertTrue(message = "Academic periods must have periodIndex between 1 and 8 and isBreak=false")
    public boolean isValidAcademicPeriod() {
        if (slotType == SlotType.ACADEMIC_PERIOD) {
            return periodIndex != null && periodIndex >= 1 && periodIndex <= 8 && !isBreak;
        }
        return true;
    }

    @AssertTrue(message = "Break periods must have null periodIndex and isBreak=true")
    public boolean isValidBreakPeriod() {
        if (slotType == SlotType.BREAK_PERIOD) {
            return periodIndex == null && isBreak;
        }
        return true;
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

    @Override
    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    @Override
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
