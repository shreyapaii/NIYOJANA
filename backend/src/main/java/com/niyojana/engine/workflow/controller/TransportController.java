package com.niyojana.engine.workflow.controller;

import com.niyojana.engine.datamgmt.document.BusDriver;
import com.niyojana.engine.datamgmt.document.BusRoute;
import com.niyojana.engine.datamgmt.document.BusVehicle;
import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.workflow.dto.common.ApiResponse;
import com.niyojana.engine.workflow.dto.transport.*;
import com.niyojana.engine.workflow.service.TransportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transport")
public class TransportController {

    private final TransportService transportService;

    public TransportController(TransportService transportService) {
        this.transportService = transportService;
    }

    // ==========================================
    // Routes
    // ==========================================

    @GetMapping("/routes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER')")
    public ResponseEntity<List<BusRoute>> listRoutes() {
        return ResponseEntity.ok(transportService.listRoutes());
    }

    @GetMapping("/routes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER')")
    public ResponseEntity<BusRoute> getRouteById(@PathVariable String id) {
        return ResponseEntity.ok(transportService.getRouteById(id));
    }

    @PostMapping("/routes")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusRoute> createRoute(@Valid @RequestBody CreateBusRouteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transportService.createRoute(request));
    }

    @PutMapping("/routes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusRoute> updateRoute(@PathVariable String id, @Valid @RequestBody UpdateBusRouteRequest request) {
        return ResponseEntity.ok(transportService.updateRoute(id, request));
    }

    @DeleteMapping("/routes/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<ApiResponse> deleteRoute(@PathVariable String id) {
        transportService.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.success("Route deleted: " + id));
    }

    // ==========================================
    // Vehicles
    // ==========================================

    @GetMapping("/vehicles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<List<BusVehicle>> listVehicles() {
        return ResponseEntity.ok(transportService.listVehicles());
    }

    @GetMapping("/vehicles/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusVehicle> getVehicleById(@PathVariable String id) {
        return ResponseEntity.ok(transportService.getVehicleById(id));
    }

    @PostMapping("/vehicles")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusVehicle> createVehicle(@Valid @RequestBody CreateBusVehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transportService.createVehicle(request));
    }

    @PutMapping("/vehicles/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusVehicle> updateVehicle(@PathVariable String id, @Valid @RequestBody UpdateBusVehicleRequest request) {
        return ResponseEntity.ok(transportService.updateVehicle(id, request));
    }

    @DeleteMapping("/vehicles/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<ApiResponse> deleteVehicle(@PathVariable String id) {
        transportService.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("Vehicle deleted: " + id));
    }

    // ==========================================
    // Drivers
    // ==========================================

    @GetMapping("/drivers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<List<BusDriver>> listDrivers() {
        return ResponseEntity.ok(transportService.listDrivers());
    }

    @GetMapping("/drivers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER')")
    public ResponseEntity<BusDriver> getDriverById(@PathVariable String id) {
        return ResponseEntity.ok(transportService.getDriverById(id));
    }

    @PostMapping("/drivers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusDriver> createDriver(@Valid @RequestBody CreateBusDriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transportService.createDriver(request));
    }

    @PutMapping("/drivers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<BusDriver> updateDriver(@PathVariable String id, @Valid @RequestBody UpdateBusDriverRequest request) {
        return ResponseEntity.ok(transportService.updateDriver(id, request));
    }

    @DeleteMapping("/drivers/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<ApiResponse> deleteDriver(@PathVariable String id) {
        transportService.deleteDriver(id);
        return ResponseEntity.ok(ApiResponse.success("Driver deleted: " + id));
    }

    // ==========================================
    // Schedules
    // ==========================================

    @GetMapping("/schedules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER', 'STUDENT')")
    public ResponseEntity<List<TransportSchedule>> listSchedules() {
        return ResponseEntity.ok(transportService.listSchedules());
    }

    @GetMapping("/schedules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER', 'STUDENT')")
    public ResponseEntity<TransportSchedule> getScheduleById(@PathVariable String id) {
        return ResponseEntity.ok(transportService.getScheduleById(id));
    }

    @PostMapping("/schedules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<TransportSchedule> createSchedule(@Valid @RequestBody CreateTransportScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transportService.createSchedule(request));
    }

    @PutMapping("/schedules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<TransportSchedule> updateSchedule(@PathVariable String id, @Valid @RequestBody UpdateTransportScheduleRequest request) {
        return ResponseEntity.ok(transportService.updateSchedule(id, request));
    }

    @DeleteMapping("/schedules/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR')")
    public ResponseEntity<ApiResponse> deleteSchedule(@PathVariable String id) {
        transportService.deleteSchedule(id);
        return ResponseEntity.ok(ApiResponse.success("Schedule deleted: " + id));
    }
}
