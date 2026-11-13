package com.niyojana.engine.datamgmt.document;

import com.niyojana.engine.datamgmt.validation.TimeInterval;
import com.niyojana.engine.datamgmt.validation.ValidTimeRange;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Personal Workspace Private Event
 * 
 * Invariants:
 * - Strictly owned by userId. Contains zero institutional keys (no institutionId).
 * - Non-unique compound index on { userId: 1, eventDate: 1, startTime: 1 } allowing multiple personal events per date.
 * - Institutional operations possess zero read/write access to this collection.
 */
@Document(collection = "personal_events")
@CompoundIndexes({
        @CompoundIndex(name = "user_event_date_start_idx", def = "{'userId': 1, 'eventDate': 1, 'startTime': 1}", unique = false),
        @CompoundIndex(name = "user_event_date_idx", def = "{'userId': 1, 'eventDate': 1}")
})
@ValidTimeRange
public class PersonalEvent implements TimeInterval {

    @Id
    private String id;

    @NotBlank(message = "userId is mandatory for strict personal schedule ownership")
    private String userId;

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

    private String colorTag = "#4F46E5";

    @Min(value = 0, message = "reminderMinutes cannot be negative")
    private int reminderMinutes = 15;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt = Instant.now();

    public PersonalEvent() {
    }

    public PersonalEvent(String userId, String title, LocalDate eventDate, String startTime, String endTime) {
        this.userId = userId;
        this.title = title;
        this.eventDate = eventDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public String getStartTime() {
        return startTime;
    }

    @Override
    public String getEndTime() {
        return endTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getColorTag() {
        return colorTag;
    }

    public void setColorTag(String colorTag) {
        this.colorTag = colorTag;
    }

    public int getReminderMinutes() {
        return reminderMinutes;
    }

    public void setReminderMinutes(int reminderMinutes) {
        this.reminderMinutes = reminderMinutes;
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
