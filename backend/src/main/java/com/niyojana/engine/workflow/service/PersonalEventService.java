package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.PersonalEvent;
import com.niyojana.engine.datamgmt.repository.PersonalEventRepository;
import com.niyojana.engine.workflow.dto.personal.CreatePersonalEventRequest;
import com.niyojana.engine.workflow.dto.personal.UpdatePersonalEventRequest;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Personal Workspace Private Schedule Service
 * 
 * Strict Security Invariants:
 * - Belongs strictly to userId.
 * - Zero institutional keys (no institutionId).
 * - Institutional administrators have zero access.
 */
@Service
public class PersonalEventService {

    private final PersonalEventRepository eventRepository;

    public PersonalEventService(PersonalEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    private String requireAuthenticatedUserId() {
        String userId = TenantContextHolder.getUserId();
        if (userId == null || userId.isBlank()) {
            throw new TenantAccessDeniedException("Authenticated user identity required for personal calendar operations.");
        }
        return userId;
    }

    public List<PersonalEvent> listUserEvents() {
        return eventRepository.findByUserId(requireAuthenticatedUserId());
    }

    public List<PersonalEvent> listUserEventsByDate(LocalDate date) {
        return eventRepository.findByUserIdAndEventDate(requireAuthenticatedUserId(), date);
    }

    public List<PersonalEvent> listUserEventsBetween(LocalDate start, LocalDate end) {
        return eventRepository.findByUserIdAndEventDateBetween(requireAuthenticatedUserId(), start, end);
    }

    public PersonalEvent getEventById(String id) {
        String userId = requireAuthenticatedUserId();
        Optional<PersonalEvent> eventOpt = eventRepository.findById(id);
        if (eventOpt.isEmpty()) {
            throw new NoSuchElementException("PersonalEvent not found: " + id);
        }
        PersonalEvent event = eventOpt.get();
        if (!event.getUserId().equals(userId)) {
            throw new TenantAccessDeniedException("Access denied: You do not have permission to access personal events belonging to another user.");
        }
        return event;
    }

    public PersonalEvent createEvent(CreatePersonalEventRequest request) {
        String userId = requireAuthenticatedUserId();
        PersonalEvent event = new PersonalEvent(
                userId,
                request.getTitle(),
                request.getEventDate(),
                request.getStartTime(),
                request.getEndTime()
        );
        event.setDescription(request.getDescription());
        event.setReminderMinutes(request.getReminderMinutes());
        return eventRepository.save(event);
    }

    public PersonalEvent updateEvent(String id, UpdatePersonalEventRequest request) {
        PersonalEvent event = getEventById(id);
        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getDescription() != null) event.setDescription(request.getDescription());
        if (request.getEventDate() != null) event.setEventDate(request.getEventDate());
        if (request.getStartTime() != null) event.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) event.setEndTime(request.getEndTime());
        if (request.getReminderMinutes() != null) event.setReminderMinutes(request.getReminderMinutes());
        return eventRepository.save(event);
    }

    public void deleteEvent(String id) {
        String userId = requireAuthenticatedUserId();
        Optional<PersonalEvent> eventOpt = eventRepository.findById(id);
        if (eventOpt.isEmpty()) {
            throw new NoSuchElementException("PersonalEvent not found: " + id);
        }
        PersonalEvent event = eventOpt.get();
        if (!event.getUserId().equals(userId)) {
            throw new TenantAccessDeniedException("Access denied: You do not have permission to delete personal events belonging to another user.");
        }
        eventRepository.deleteById(id);
    }
}
