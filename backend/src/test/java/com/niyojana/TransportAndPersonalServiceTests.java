package com.niyojana;

import com.niyojana.engine.datamgmt.document.BusDriver;
import com.niyojana.engine.datamgmt.document.BusRoute;
import com.niyojana.engine.datamgmt.document.BusVehicle;
import com.niyojana.engine.datamgmt.document.PersonalEvent;
import com.niyojana.engine.datamgmt.document.TransportSchedule;
import com.niyojana.engine.datamgmt.enums.TripType;
import com.niyojana.engine.datamgmt.enums.UserRole;
import com.niyojana.engine.datamgmt.enums.VehicleStatus;
import com.niyojana.engine.datamgmt.repository.BusDriverRepository;
import com.niyojana.engine.datamgmt.repository.BusRouteRepository;
import com.niyojana.engine.datamgmt.repository.BusVehicleRepository;
import com.niyojana.engine.datamgmt.repository.PersonalEventRepository;
import com.niyojana.engine.datamgmt.repository.TransportScheduleRepository;
import com.niyojana.engine.workflow.dto.personal.CreatePersonalEventRequest;
import com.niyojana.engine.workflow.dto.transport.CreateBusRouteRequest;
import com.niyojana.engine.workflow.dto.transport.CreateBusVehicleRequest;
import com.niyojana.engine.workflow.dto.transport.CreateTransportScheduleRequest;
import com.niyojana.engine.workflow.service.PersonalEventService;
import com.niyojana.engine.workflow.service.TransportService;
import com.niyojana.security.tenant.TenantAccessDeniedException;
import com.niyojana.security.tenant.TenantContext;
import com.niyojana.security.tenant.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Stage 7 & Personal Event Tests: Transport Workspace & Personal Schedule Isolation
 */
class TransportAndPersonalServiceTests {

    private BusRouteRepository routeRepo;
    private BusVehicleRepository vehicleRepo;
    private BusDriverRepository driverRepo;
    private TransportScheduleRepository scheduleRepo;
    private PersonalEventRepository personalEventRepo;

    private TransportService transportService;
    private PersonalEventService personalEventService;

    private Map<String, BusRoute> routeDb = new HashMap<>();
    private Map<String, BusVehicle> vehicleDb = new HashMap<>();
    private Map<String, BusDriver> driverDb = new HashMap<>();
    private Map<String, TransportSchedule> scheduleDb = new HashMap<>();
    private Map<String, PersonalEvent> personalDb = new HashMap<>();

    private static final String TENANT_1 = "INST_CAMPUS_A";
    private static final String USER_1 = "usr_student_42";

    @BeforeEach
    void setUp() {
        routeDb.clear();
        vehicleDb.clear();
        driverDb.clear();
        scheduleDb.clear();
        personalDb.clear();

        routeRepo = (BusRouteRepository) Proxy.newProxyInstance(
                BusRouteRepository.class.getClassLoader(),
                new Class<?>[]{BusRouteRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        BusRoute r = (BusRoute) args[0];
                        if (r.getId() == null) r.setId("rt-" + UUID.randomUUID());
                        routeDb.put(r.getId(), r);
                        return r;
                    } else if ("existsByInstitutionIdAndId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String id = (String) args[1];
                        return routeDb.values().stream().anyMatch(r -> r.getInstitutionId().equals(inst) && r.getId().equals(id));
                    }
                    return null;
                }
        );

        vehicleRepo = (BusVehicleRepository) Proxy.newProxyInstance(
                BusVehicleRepository.class.getClassLoader(),
                new Class<?>[]{BusVehicleRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        BusVehicle v = (BusVehicle) args[0];
                        if (v.getId() == null) v.setId("vh-" + UUID.randomUUID());
                        vehicleDb.put(v.getId(), v);
                        return v;
                    } else if ("existsByInstitutionIdAndId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String id = (String) args[1];
                        return vehicleDb.values().stream().anyMatch(v -> v.getInstitutionId().equals(inst) && v.getId().equals(id));
                    }
                    return null;
                }
        );

        driverRepo = (BusDriverRepository) Proxy.newProxyInstance(
                BusDriverRepository.class.getClassLoader(),
                new Class<?>[]{BusDriverRepository.class},
                (proxy, method, args) -> {
                    if ("existsByInstitutionIdAndId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String id = (String) args[1];
                        return driverDb.values().stream().anyMatch(d -> d.getInstitutionId().equals(inst) && d.getId().equals(id));
                    } else if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String id = (String) args[1];
                        return driverDb.values().stream().filter(d -> d.getInstitutionId().equals(inst) && d.getId().equals(id)).findFirst();
                    } else if ("findByInstitutionIdAndEmployeeCode".equals(method.getName())) {
                        String inst = (String) args[0];
                        String code = (String) args[1];
                        return driverDb.values().stream().filter(d -> d.getInstitutionId().equals(inst) && d.getEmployeeCode().equals(code)).findFirst();
                    }
                    return null;
                }
        );

        scheduleRepo = (TransportScheduleRepository) Proxy.newProxyInstance(
                TransportScheduleRepository.class.getClassLoader(),
                new Class<?>[]{TransportScheduleRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        TransportSchedule s = (TransportSchedule) args[0];
                        if (s.getId() == null) s.setId("sch-" + UUID.randomUUID());
                        scheduleDb.put(s.getId(), s);
                        return s;
                    } else if ("findByInstitutionId".equals(method.getName())) {
                        String inst = (String) args[0];
                        return scheduleDb.values().stream().filter(s -> s.getInstitutionId().equals(inst)).toList();
                    } else if ("findByInstitutionIdAndId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String id = (String) args[1];
                        return scheduleDb.values().stream().filter(s -> s.getInstitutionId().equals(inst) && s.getId().equals(id)).findFirst();
                    } else if ("findByInstitutionIdAndActiveTrue".equals(method.getName())) {
                        String inst = (String) args[0];
                        return scheduleDb.values().stream().filter(s -> s.getInstitutionId().equals(inst) && s.isActive()).toList();
                    } else if ("findByInstitutionIdAndDriverId".equals(method.getName())) {
                        String inst = (String) args[0];
                        String driverId = (String) args[1];
                        return scheduleDb.values().stream().filter(s -> s.getInstitutionId().equals(inst) && driverId.equals(s.getDriverId())).toList();
                    }
                    return null;
                }
        );

        personalEventRepo = (PersonalEventRepository) Proxy.newProxyInstance(
                PersonalEventRepository.class.getClassLoader(),
                new Class<?>[]{PersonalEventRepository.class},
                (proxy, method, args) -> {
                    if ("save".equals(method.getName())) {
                        PersonalEvent e = (PersonalEvent) args[0];
                        if (e.getId() == null) e.setId("pe-" + UUID.randomUUID());
                        personalDb.put(e.getId(), e);
                        return e;
                    } else if ("findById".equals(method.getName())) {
                        String id = (String) args[0];
                        return Optional.ofNullable(personalDb.get(id));
                    } else if ("findByUserId".equals(method.getName())) {
                        String uid = (String) args[0];
                        return personalDb.values().stream().filter(e -> e.getUserId().equals(uid)).toList();
                    } else if ("findByUserIdAndId".equals(method.getName())) {
                        String uid = (String) args[0];
                        String id = (String) args[1];
                        return personalDb.values().stream().filter(e -> e.getUserId().equals(uid) && e.getId().equals(id)).findFirst();
                    } else if ("deleteById".equals(method.getName())) {
                        String id = (String) args[0];
                        personalDb.remove(id);
                        return null;
                    }
                    return null;
                }
        );

        transportService = new TransportService(routeRepo, vehicleRepo, driverRepo, scheduleRepo);
        personalEventService = new PersonalEventService(personalEventRepo);

        TenantContextHolder.setContext(TenantContext.of(TENANT_1, USER_1, "coordinator", UserRole.TRANSPORT_COORDINATOR));
    }

    @AfterEach
    void tearDown() {
        TenantContextHolder.clearContext();
    }

    @Test
    @DisplayName("Transport route creation binds to active tenant ID")
    void testCreateBusRoute_BindsTenantId() {
        CreateBusRouteRequest req = new CreateBusRouteRequest("Majestic Shuttle", "Campus Gate 1", "Majestic Station", List.of());
        BusRoute route = transportService.createRoute(req);

        assertNotNull(route);
        assertEquals(TENANT_1, route.getInstitutionId());
        assertEquals("Majestic Shuttle", route.getRouteName());
    }

    @Test
    @DisplayName("Transport vehicle creation binds to active tenant ID")
    void testCreateBusVehicle_BindsTenantId() {
        CreateBusVehicleRequest req = new CreateBusVehicleRequest("KA-04-E-1024", "BUS-01", 55, VehicleStatus.ACTIVE);
        BusVehicle vehicle = transportService.createVehicle(req);

        assertNotNull(vehicle);
        assertEquals(TENANT_1, vehicle.getInstitutionId());
        assertEquals("KA-04-E-1024", vehicle.getRegistrationNumber());
    }

    @Test
    @DisplayName("Transport schedule rejects cross-tenant or nonexistent route references")
    void testCreateTransportSchedule_RejectsMissingRoute() {
        CreateTransportScheduleRequest req = new CreateTransportScheduleRequest(
                "nonexistent-route", "vehicle-1", "driver-1", TripType.MORNING_PICKUP,
                "07:30", "08:30", Set.of(DayOfWeek.MONDAY)
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                transportService.createSchedule(req)
        );
        assertTrue(ex.getMessage().contains("BusRoute not found"));
    }

    @Test
    @DisplayName("PersonalEvent is strictly isolated by userId and contains no institutionId")
    void testPersonalEvent_StrictUserIdOwnership() {
        CreatePersonalEventRequest req = new CreatePersonalEventRequest(
                "Dentist Appointment", "Routine checkup", LocalDate.of(2026, 12, 5), "14:00", "15:00", 30
        );

        PersonalEvent event = personalEventService.createEvent(req);

        assertNotNull(event);
        assertEquals(USER_1, event.getUserId(), "Personal event must be owned by the authenticated userId");

        // Verify lookup by same user succeeds
        List<PersonalEvent> userEvents = personalEventService.listUserEvents();
        assertEquals(1, userEvents.size());
        assertEquals(event.getId(), userEvents.getFirst().getId());

        // Verify switching to another user prevents access to USER_1's personal events
        TenantContextHolder.setContext(TenantContext.of(TENANT_1, "other_user_99", "other99", UserRole.INSTITUTION_ADMIN));
        List<PersonalEvent> otherEvents = personalEventService.listUserEvents();
        assertEquals(0, otherEvents.size(), "Other user (even INSTITUTION_ADMIN) must see 0 events of user-1");
    }

    @Test
    @DisplayName("Student transportation access: Can only list active published schedules; inactive schedules throw 403")
    void testStudentScheduleAccess_OnlyActivePublished() {
        TransportSchedule activeSch = new TransportSchedule(
                TENANT_1, "rt-1", "vh-1", "dr-1",
                TripType.MORNING_PICKUP, "08:00", "09:00", Set.of(DayOfWeek.MONDAY)
        );
        activeSch.setId("sch-active");
        activeSch.setActive(true);
        scheduleDb.put("sch-active", activeSch);

        TransportSchedule inactiveSch = new TransportSchedule(
                TENANT_1, "rt-1", "vh-1", "dr-1",
                TripType.EVENING_DROPOFF, "17:00", "18:00", Set.of(DayOfWeek.MONDAY)
        );
        inactiveSch.setId("sch-inactive");
        inactiveSch.setActive(false);
        scheduleDb.put("sch-inactive", inactiveSch);

        // Switch to STUDENT
        TenantContextHolder.setContext(TenantContext.of(TENANT_1, "usr_student_99", "student99", UserRole.STUDENT));

        // listSchedules returns only active
        List<TransportSchedule> studentSchedules = transportService.listSchedules();
        assertEquals(1, studentSchedules.size());
        assertEquals("sch-active", studentSchedules.getFirst().getId());

        // getScheduleById on active succeeds
        TransportSchedule retrieved = transportService.getScheduleById("sch-active");
        assertNotNull(retrieved);
        assertEquals("sch-active", retrieved.getId());

        // getScheduleById on inactive throws TenantAccessDeniedException
        TenantAccessDeniedException ex = assertThrows(TenantAccessDeniedException.class, () ->
                transportService.getScheduleById("sch-inactive")
        );
        assertTrue(ex.getMessage().contains("Student cannot view inactive transport schedule"));
    }

    @Test
    @DisplayName("Driver transportation access: Can only view assigned schedules; unassigned schedules throw 403")
    void testDriverScheduleAccess_OnlyAssignedSchedules() {
        BusDriver driver1 = new BusDriver(TENANT_1, "DRV-001", "Ramesh Kumar", "DL-12345", "+919876543210");
        driver1.setId("dr-1");
        driverDb.put("dr-1", driver1);

        BusDriver driver2 = new BusDriver(TENANT_1, "DRV-002", "Suresh Gowda", "DL-67890", "+919876543211");
        driver2.setId("dr-2");
        driverDb.put("dr-2", driver2);

        TransportSchedule sch1 = new TransportSchedule(
                TENANT_1, "rt-1", "vh-1", "dr-1",
                TripType.MORNING_PICKUP, "07:30", "08:30", Set.of(DayOfWeek.MONDAY)
        );
        sch1.setId("sch-driver-1");
        scheduleDb.put("sch-driver-1", sch1);

        TransportSchedule sch2 = new TransportSchedule(
                TENANT_1, "rt-1", "vh-2", "dr-2",
                TripType.MORNING_PICKUP, "08:00", "09:00", Set.of(DayOfWeek.MONDAY)
        );
        sch2.setId("sch-driver-2");
        scheduleDb.put("sch-driver-2", sch2);

        // Switch to DRIVER 1
        TenantContextHolder.setContext(TenantContext.of(TENANT_1, "dr-1", "DRV-001", UserRole.DRIVER));

        // listSchedules returns only sch1
        List<TransportSchedule> driverSchedules = transportService.listSchedules();
        assertEquals(1, driverSchedules.size());
        assertEquals("sch-driver-1", driverSchedules.getFirst().getId());

        // getScheduleById on sch1 succeeds
        TransportSchedule retrieved = transportService.getScheduleById("sch-driver-1");
        assertNotNull(retrieved);

        // getScheduleById on sch2 (assigned to driver 2) throws TenantAccessDeniedException
        TenantAccessDeniedException ex = assertThrows(TenantAccessDeniedException.class, () ->
                transportService.getScheduleById("sch-driver-2")
        );
        assertTrue(ex.getMessage().contains("Driver is not assigned to schedule"));
    }

    @Test
    @DisplayName("Coordinator transportation access: Can view all schedules within the active institution")
    void testCoordinatorScheduleAccess_AllSchedules() {
        TransportSchedule sch1 = new TransportSchedule(
                TENANT_1, "rt-1", "vh-1", "dr-1",
                TripType.MORNING_PICKUP, "07:30", "08:30", Set.of(DayOfWeek.MONDAY)
        );
        sch1.setId("sch-1");
        sch1.setActive(true);
        scheduleDb.put("sch-1", sch1);

        TransportSchedule sch2 = new TransportSchedule(
                TENANT_1, "rt-1", "vh-2", "dr-2",
                TripType.MORNING_PICKUP, "08:00", "09:00", Set.of(DayOfWeek.MONDAY)
        );
        sch2.setId("sch-2");
        sch2.setActive(false);
        scheduleDb.put("sch-2", sch2);

        // TRANSPORT_COORDINATOR can view all schedules (active and inactive)
        TenantContextHolder.setContext(TenantContext.of(TENANT_1, "usr_coord_1", "coord1", UserRole.TRANSPORT_COORDINATOR));
        List<TransportSchedule> schedules = transportService.listSchedules();
        assertEquals(2, schedules.size());
    }
}
