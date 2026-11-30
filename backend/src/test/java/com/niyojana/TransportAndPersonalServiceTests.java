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
}
