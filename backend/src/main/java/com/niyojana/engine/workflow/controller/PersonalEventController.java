package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.PersonalEvent;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.dto.personal.CreatePersonalEventRequest;
import com.niyojana.engine.workflow.dto.personal.UpdatePersonalEventRequest;
import com.niyojana.engine.workflow.service.PersonalEventService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/personal/events")
public class PersonalEventController {

    private final PersonalEventService personalEventService;

    public PersonalEventController(PersonalEventService personalEventService) {
        this.personalEventService = personalEventService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PersonalEvent>> listEvents(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (date != null) {
            return ResponseEntity.ok(personalEventService.listUserEventsByDate(date));
        }
        if (startDate != null && endDate != null) {
            return ResponseEntity.ok(personalEventService.listUserEventsBetween(startDate, endDate));
        }
        return ResponseEntity.ok(personalEventService.listUserEvents());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PersonalEvent> getEventById(@PathVariable String id) {
        return ResponseEntity.ok(personalEventService.getEventById(id));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PersonalEvent> createEvent(@Valid @RequestBody CreatePersonalEventRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personalEventService.createEvent(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PersonalEvent> updateEvent(@PathVariable String id, @Valid @RequestBody UpdatePersonalEventRequest request) {
        return ResponseEntity.ok(personalEventService.updateEvent(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteEvent(@PathVariable String id) {
        personalEventService.deleteEvent(id);
        return ResponseEntity.ok(ApiResponse.success("Personal event deleted: " + id));
    }
}
