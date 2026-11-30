package com.niyojana.engine.workflow.service;

import com.niyojana.engine.datamgmt.document.BusDriver;
import com.niyojana.engine.datamgmt.document.BusRoute;
import com.niyojana.engine.datamgmt.document.BusVehicle;
import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.repository.BusDriverRepository;
import com.niyojana.engine.datamgmt.repository.BusRouteRepository;
import com.niyojana.engine.datamgmt.repository.BusVehicleRepository;
import com.niyojana.engine.datamgmt.repository.TransportScheduleRepository;
import com.niyojana.engine.workflow.dto.transport.*;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class TransportService {

    private final BusRouteRepository routeRepository;
    private final BusVehicleRepository vehicleRepository;
    private final BusDriverRepository driverRepository;
    private final TransportScheduleRepository scheduleRepository;

    public TransportService(
            BusRouteRepository routeRepository,
            BusVehicleRepository vehicleRepository,
            BusDriverRepository driverRepository,
            TransportScheduleRepository scheduleRepository) {
        this.routeRepository = routeRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.scheduleRepository = scheduleRepository;
    }

    private String requireActiveTenantId() {
        String tenantId = TenantContextHolder.getActiveTenantId();
        if (tenantId == null || tenantId.isBlank()) {
            throw new TenantAccessDeniedException("Active institution context required for transport operations.");
        }
        return tenantId;
    }

    // ==========================================
    // Routes
    // ==========================================

    public List<BusRoute> listRoutes() {
        return routeRepository.findByInstitutionId(requireActiveTenantId());
    }

    public BusRoute getRouteById(String id) {
        return routeRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("BusRoute not found: " + id));
    }

    public BusRoute createRoute(CreateBusRouteRequest request) {
        String instId = requireActiveTenantId();
        BusRoute route = new BusRoute();
        route.setInstitutionId(instId);
        route.setRouteName(request.getRouteName());
        route.setStartLocation(request.getStartLocation());
        route.setEndLocation(request.getEndLocation());
        route.setStops(request.getStops());
        route.setActive(true);
        return routeRepository.save(route);
    }

    public BusRoute updateRoute(String id, UpdateBusRouteRequest request) {
        BusRoute route = getRouteById(id);
        if (request.getRouteName() != null) route.setRouteName(request.getRouteName());
        if (request.getStartLocation() != null) route.setStartLocation(request.getStartLocation());
        if (request.getEndLocation() != null) route.setEndLocation(request.getEndLocation());
        if (request.getStops() != null) route.setStops(request.getStops());
        if (request.getActive() != null) route.setActive(request.getActive());
        return routeRepository.save(route);
    }

    public void deleteRoute(String id) {
        String instId = requireActiveTenantId();
        if (!routeRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("BusRoute not found: " + id);
        }
        routeRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Vehicles
    // ==========================================

    public List<BusVehicle> listVehicles() {
        return vehicleRepository.findByInstitutionId(requireActiveTenantId());
    }

    public BusVehicle getVehicleById(String id) {
        return vehicleRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("BusVehicle not found: " + id));
    }

    public BusVehicle createVehicle(CreateBusVehicleRequest request) {
        String instId = requireActiveTenantId();
        BusVehicle vehicle = new BusVehicle(
                instId,
                request.getRegistrationNumber(),
                request.getBusNumber(),
                request.getCapacity()
        );
        vehicle.setStatus(request.getStatus());
        return vehicleRepository.save(vehicle);
    }

    public BusVehicle updateVehicle(String id, UpdateBusVehicleRequest request) {
        BusVehicle vehicle = getVehicleById(id);
        if (request.getRegistrationNumber() != null) vehicle.setRegistrationNumber(request.getRegistrationNumber());
        if (request.getBusNumber() != null) vehicle.setBusNumber(request.getBusNumber());
        if (request.getCapacity() != null) vehicle.setCapacity(request.getCapacity());
        if (request.getStatus() != null) vehicle.setStatus(request.getStatus());
        return vehicleRepository.save(vehicle);
    }

    public void deleteVehicle(String id) {
        String instId = requireActiveTenantId();
        if (!vehicleRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("BusVehicle not found: " + id);
        }
        vehicleRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Drivers
    // ==========================================

    public List<BusDriver> listDrivers() {
        return driverRepository.findByInstitutionId(requireActiveTenantId());
    }

    public BusDriver getDriverById(String id) {
        return driverRepository.findByInstitutionIdAndId(requireActiveTenantId(), id)
                .orElseThrow(() -> new NoSuchElementException("BusDriver not found: " + id));
    }

    public BusDriver createDriver(CreateBusDriverRequest request) {
        String instId = requireActiveTenantId();
        BusDriver driver = new BusDriver(
                instId,
                request.getEmployeeCode(),
                request.getFullName(),
                request.getLicenseNumber(),
                request.getContactNumber()
        );
        driver.setActive(true);
        return driverRepository.save(driver);
    }

    public BusDriver updateDriver(String id, UpdateBusDriverRequest request) {
        BusDriver driver = getDriverById(id);
        if (request.getEmployeeCode() != null) driver.setEmployeeCode(request.getEmployeeCode());
        if (request.getFullName() != null) driver.setFullName(request.getFullName());
        if (request.getLicenseNumber() != null) driver.setLicenseNumber(request.getLicenseNumber());
        if (request.getContactNumber() != null) driver.setContactNumber(request.getContactNumber());
        if (request.getActive() != null) driver.setActive(request.getActive());
        return driverRepository.save(driver);
    }

    public void deleteDriver(String id) {
        String instId = requireActiveTenantId();
        if (!driverRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("BusDriver not found: " + id);
        }
        driverRepository.deleteByInstitutionIdAndId(instId, id);
    }

    // ==========================================
    // Schedules
    // ==========================================

    public List<TransportSchedule> listSchedules() {
        String instId = requireActiveTenantId();
        TenantContext ctx = TenantContextHolder.getContext();
        UserRole role = ctx != null ? ctx.role() : null;

        if (role == UserRole.STUDENT) {
            // Students are restricted to active published schedules
            return scheduleRepository.findByInstitutionIdAndActiveTrue(instId);
        } else if (role == UserRole.DRIVER) {
            // Drivers are restricted to their assigned schedules
            String userId = ctx != null ? ctx.userId() : null;
            Optional<BusDriver> dOpt = driverRepository.findByInstitutionIdAndId(instId, userId);
            if (dOpt.isEmpty() && ctx != null && ctx.username() != null) {
                dOpt = driverRepository.findByInstitutionIdAndEmployeeCode(instId, ctx.username());
            }
            String driverDocId = dOpt.map(BusDriver::getId).orElse(userId);
            return scheduleRepository.findByInstitutionIdAndDriverId(instId, driverDocId);
        }

        return scheduleRepository.findByInstitutionId(instId);
    }

    public TransportSchedule getScheduleById(String id) {
        String instId = requireActiveTenantId();
        TransportSchedule schedule = scheduleRepository.findByInstitutionIdAndId(instId, id)
                .orElseThrow(() -> new NoSuchElementException("TransportSchedule not found: " + id));

        TenantContext ctx = TenantContextHolder.getContext();
        UserRole role = ctx != null ? ctx.role() : null;

        if (role == UserRole.STUDENT) {
            if (!schedule.isActive()) {
                throw new TenantAccessDeniedException("Student cannot view inactive transport schedule: " + id);
            }
        } else if (role == UserRole.DRIVER) {
            String userId = ctx != null ? ctx.userId() : null;
            Optional<BusDriver> dOpt = driverRepository.findByInstitutionIdAndId(instId, userId);
            if (dOpt.isEmpty() && ctx != null && ctx.username() != null) {
                dOpt = driverRepository.findByInstitutionIdAndEmployeeCode(instId, ctx.username());
            }
            String driverDocId = dOpt.map(BusDriver::getId).orElse(userId);
            if (!driverDocId.equals(schedule.getDriverId())) {
                throw new TenantAccessDeniedException("Driver is not assigned to schedule: " + id);
            }
        }

        return schedule;
    }

    public TransportSchedule createSchedule(CreateTransportScheduleRequest request) {
        String instId = requireActiveTenantId();

        // Integrity verification
        if (!routeRepository.existsByInstitutionIdAndId(instId, request.getRouteId())) {
            throw new IllegalArgumentException("Referenced BusRoute not found in this institution: " + request.getRouteId());
        }
        if (!vehicleRepository.existsByInstitutionIdAndId(instId, request.getVehicleId())) {
            throw new IllegalArgumentException("Referenced BusVehicle not found in this institution: " + request.getVehicleId());
        }
        if (!driverRepository.existsByInstitutionIdAndId(instId, request.getDriverId())) {
            throw new IllegalArgumentException("Referenced BusDriver not found in this institution: " + request.getDriverId());
        }

        TransportSchedule schedule = new TransportSchedule();
        schedule.setInstitutionId(instId);
        schedule.setRouteId(request.getRouteId());
        schedule.setVehicleId(request.getVehicleId());
        schedule.setDriverId(request.getDriverId());
        schedule.setTripType(request.getTripType());
        schedule.setDepartureTime(request.getDepartureTime());
        schedule.setExpectedArrivalTime(request.getExpectedArrivalTime());
        schedule.setOperatingDays(request.getOperatingDays());
        return scheduleRepository.save(schedule);
    }

    public TransportSchedule updateSchedule(String id, UpdateTransportScheduleRequest request) {
        TransportSchedule schedule = getScheduleById(id);
        String instId = requireActiveTenantId();

        if (request.getRouteId() != null) {
            if (!routeRepository.existsByInstitutionIdAndId(instId, request.getRouteId())) {
                throw new IllegalArgumentException("Referenced BusRoute not found: " + request.getRouteId());
            }
            schedule.setRouteId(request.getRouteId());
        }
        if (request.getVehicleId() != null) {
            if (!vehicleRepository.existsByInstitutionIdAndId(instId, request.getVehicleId())) {
                throw new IllegalArgumentException("Referenced BusVehicle not found: " + request.getVehicleId());
            }
            schedule.setVehicleId(request.getVehicleId());
        }
        if (request.getDriverId() != null) {
            if (!driverRepository.existsByInstitutionIdAndId(instId, request.getDriverId())) {
                throw new IllegalArgumentException("Referenced BusDriver not found: " + request.getDriverId());
            }
            schedule.setDriverId(request.getDriverId());
        }
        if (request.getTripType() != null) schedule.setTripType(request.getTripType());
        if (request.getDepartureTime() != null) schedule.setDepartureTime(request.getDepartureTime());
        if (request.getExpectedArrivalTime() != null) schedule.setExpectedArrivalTime(request.getExpectedArrivalTime());
        if (request.getOperatingDays() != null) schedule.setOperatingDays(request.getOperatingDays());

        return scheduleRepository.save(schedule);
    }

    public void deleteSchedule(String id) {
        String instId = requireActiveTenantId();
        if (!scheduleRepository.existsByInstitutionIdAndId(instId, id)) {
            throw new NoSuchElementException("TransportSchedule not found: " + id);
        }
        scheduleRepository.deleteByInstitutionIdAndId(instId, id);
    }
}
