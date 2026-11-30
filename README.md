# NIYOJANA

**Full Title:** Constraint-Based Educational and Transport Scheduling Integration  
**Theme:** Theme 3 — Constraint-Based Timetable Scheduling System  
**Academic Context:** Semester 5 Mini Project, Computer Science and Engineering (Artificial Intelligence)  
**Project Guide:** Santosh Pattar  

### Team Members (Team 08)
- **Shreya Pai (02FE24BCI029)**: Engine 1 — Academic Scheduling and Validation Engine (DAA)
- **Soundarya (02FE24BCI041)**: Engine 2 — Web Interaction and Workflow Engine (Web Tech)
- **Sanjana (02FE24BCI055)**: Engine 3 — Scheduling Execution and Resource Coordination Engine (OS)
- **Rajnish (02FE24BCI056)**: Engine 4 — Scheduling Data Management Engine (DBMS)

---

## Architecture Overview

NIYOJANA is structured around **Three Workspaces** and a **Four-Engine Architecture**:

### Workspaces
1. **Education Workspace**: Academic timetables, teacher/room resources, constraint reviews, validation, and publishing.
2. **Transportation Workspace**: Autonomous institutional bus fleet, driver schedules, routes, and stops (referencing institutional operating hours).
3. **Personal Workspace**: Independently owned private calendar and activities (non-unique date indexing, isolated from institutional records).

### Four Core Engines
1. **Academic Scheduling and Validation Engine (DAA)**: CSP Solver (Backtracking + MRV Heuristic + Forward Checking) & Independent Post-Generation Validator.
2. **Web Interaction and Workflow Engine (Web Technology)**: React 18 frontend, REST API controllers, and Human-in-the-Loop constraint confirmation.
3. **Scheduling Execution and Resource Coordination Engine (Operating Systems)**: Concurrency management, bounded thread pool, point-in-time constraint snapshots, and timeout guards.
4. **Scheduling Data Management Engine (DBMS)**: MongoDB multi-tenant persistence, constraint audit logging, and data isolation.

---

## Project Implementation Progress

### Phase 3: MongoDB Multi-Tenant Persistence & Index Architecture
- Status: **COMPLETED & APPROVED** (Commit `503fa57`)
- 17 collections initialized with compound uniqueness, multi-tenant boundaries, and TTL sessions.

### Phase 4: Authentication, Multi-Tenant Security & Access Control
- **Stage 4.1: Backend Authentication Foundation** — **COMPLETED & APPROVED**
  - BCrypt password verification (cost factor 12).
  - Multi-tenant login, JWT access-token generation (HMAC-SHA256).
  - Refresh-token session foundation with AES-256-GCM encryption, atomic token rotation, and replay detection.
  - HttpOnly SameSite=Strict cookies scoped to `/api/v1/auth`.
- **Stage 4.2: Tenant Context & Multi-Tenant Enforcement** — **COMPLETED & APPROVED**
  - `TenantContextFilter` executing after `JwtAuthenticationFilter`.
  - Pure tenant state management deriving boundaries exclusively from authenticated principal in `SecurityContext`.
  - Mandatory `InstitutionRepository` dependency injection with zero validation bypasses.
  - Fail-closed datastore outage handling emitting standardized HTTP 503 Service Unavailable JSON.
  - Authorized Super Admin institution targeting (`X-Target-Institution-Id`), rejecting nonexistent or inactive institutions with HTTP 403.
  - Strict personal event boundary protection: strictly private to `userId` with zero institutional administrator access.
- **Stage 4.3: Request-Level JWT Authentication & Security-Stamp Cache** — **COMPLETED & APPROVED**
  - `JwtAuthenticationFilter` (`OncePerRequestFilter`) validating Bearer tokens, HMAC-SHA256 signatures, expirations, and required claims.
  - Decoupled filter chain order: `JwtAuthenticationFilter` (Stage 4.3) precedes `TenantContextFilter` (Stage 4.2).
  - `SecurityStampService` backed by bounded Caffeine cache (30s TTL, 10,000 capacity) and version-fence cache (2m TTL).
  - Version fencing to neutralize stale MongoDB replica reads after administrative updates.
  - Fail-closed security stamp verification: datastore failures reject unverified requests with HTTP 401.
  - Immediate rejection of inactive/suspended accounts.
  - Programmatic `rotateSecurityStamp` method with instant invalidation of active JWTs.
  - Public authentication endpoints (`/login`, `/refresh`, `/logout`, `/health`, `/error`) safely bypassed so expired access tokens do not block RFC 6265 cookie-based logout.
- **Stage 4.4: TenantAwareTaskDecorator for Async Thread Pools** — **COMPLETED & APPROVED**
  - `TenantAwareTaskDecorator` (`org.springframework.core.task.TaskDecorator`) for async worker threads.
  - Safe propagation of immutable `TenantContext` and cloned `SecurityContext` from calling thread to worker threads.
  - Strict prevention of ThreadLocal leakage across long-lived pooled thread reuse.
  - Guaranteed ThreadLocal cleanup in `finally` blocks (both on normal completion and unhandled worker exceptions).
  - Clean-slate execution for system/background tasks submitted without tenant context.
  - Decorator support for `Runnable`, `Callable`, and `Supplier` (`CompletableFuture.supplyAsync()`).
  - `AsyncConfig` (`@EnableAsync`) configuring primary `ThreadPoolTaskExecutor` (`taskExecutor`) with bounded pool size and `TenantAwareTaskDecorator`.
- **Stage 4.5: Role-Based Access Control & User Management** — **COMPLETED & APPROVED**
  - Strict method-level and URL namespace access control for all six approved roles: `SUPER_ADMIN`, `INSTITUTION_ADMIN`, `TEACHER`, `STUDENT`, `TRANSPORT_COORDINATOR`, `DRIVER`.
  - Public cookie eviction routes `/logout` and `/refresh/logout` preserved.
  - Zero-trust default authorization fallback `.anyRequest().denyAll()`.
- **Stages 4.6 & 4.7: Institution & User Management Services and Controllers** — **COMPLETED & APPROVED**
  - Full CRUD for institutions (`/api/v1/institutions`), user administration, and authenticated password rotation.
- **Stage 4.8: RBAC & Multi-Tenant Authorization Test Suite** — **COMPLETED & APPROVED**
  - 13 comprehensive integration tests verifying role hierarchies, allowed/forbidden methods, and targeting constraints.

### Phase 5: Academic Scheduling Domain & CSP Engine
- Status: **COMPLETED & APPROVED**
- **Engine 1 CSP Solver (`AcademicCspSolver`)**:
  - Constraint Satisfaction Problem solver using Backtracking Search, Forward Checking, and Minimum Remaining Values (MRV) heuristic.
  - Hard constraint enforcement: teacher conflicts, room conflicts, class cohort conflicts, room capacity checks, break slot avoidance, and teacher daily limits.
- **Independent Post-Generation Validator (`IndependentScheduleValidator`)**:
  - Zero-trust post-generation audit gate verifying all hard constraints.
  - Produces immutable `ValidationReport` gating the publishing workflow.
- **Publishing Workflow (`TimetableService`)**:
  - Generation creates `DRAFT` timetable linked to `schedulingJobId`.
  - Independent validation audit gate strictly enforced: timetables cannot transition to `PUBLISHED` unless validation passes with 0 violations.
- **Academic Resource Management (`EducationService` & `EducationController`)**:
  - Full multitenant CRUD for Classes, Rooms, Subjects, Teachers, TimeSlots, and Constraints.
  - Human-in-the-loop constraint proposal and confirmation with immutable `ConstraintAuditLog` history.

### Phase 6: Scheduling Execution and Resource Coordination Engine
- Status: **COMPLETED & APPROVED**
- **Concurrency Management (`TimeSlotDistributedLockService`)**:
  - Distributed lock acquisition per institution academic scope with monotonically increasing fencing tokens.
- **Point-in-Time Constraint Snapshots (`PointInTimeConstraintSnapshotGenerator`)**:
  - Freezes active confirmed rules, decoupling solver execution from concurrent administrative updates.
- **Async Execution Pipeline (`SchedulingExecutionService`)**:
  - Asynchronous dispatch on `ThreadPoolTaskExecutor` decorated with `TenantAwareTaskDecorator`.
  - Job lifecycle tracking (`QUEUED`, `RUNNING`, `COMPLETED`, `FAILED_VALIDATION`, `TIMED_OUT`).
  - Structured `SchedulingDiagnostics` schema capturing metrics and failure categories.

### Phase 7: Transportation Workspace & Personal Calendar Isolation
- Status: **COMPLETED & APPROVED**
- **Autonomous Transit Fleet (`TransportService` & `TransportController`)**:
  - Multitenant CRUD for Routes (`BusRoute`), Fleet Vehicles (`BusVehicle`), Drivers (`BusDriver`), and Transit Schedules (`TransportSchedule`).
  - Separation invariant: Transport operating hours provide temporal boundaries for bus fleets, isolated from academic timetable solver constraints.
- **Personal Workspace Private Schedules (`PersonalEventService` & `PersonalEventController`)**:
  - Strict `userId` ownership with zero institutional keys (no `institutionId` field).
  - Absolute privacy invariant: institutional administrators have zero read/write access to personal events.

### Phase 8: Frontend Multi-Workspace Integration & Editorial UI
- Status: **COMPLETED & APPROVED**
- **Full REST API Integration (`frontend/src/api/client.js`)**:
  - Comprehensive client supporting all backend endpoints across Authentication, Institutions, Education, Timetables, Transport, and Personal events.
  - Automatic Bearer token and `X-Target-Institution-Id` header propagation.
- **Three Core Workspaces & Six Roles**:
  - `EducationWorkspaceView`: Interactive Timetable Matrix, CSP Solver trigger, publishing gate, and resource catalogs.
  - `TransportationWorkspaceView`: Fleet management, route planning with stop sequences, driver allocations, and transit schedules.
  - `PersonalWorkspaceView`: Private calendar commitments with clash detection and strict privacy isolation.
  - `Topbar`: Super Admin institutional switcher supporting seamless transition between GLOBAL mode and targeted institution mode.
  - Cinematic Animated WebGL2 ATC Shader for authentication experience.

### Phase 9: End-to-End Integration & Final Verification
- Status: **COMPLETED & APPROVED**
- 126 backend tests executed across 22 test classes (126 passed, 0 failures, 0 errors, 0 skipped when Atlas connected; 123 passed, 3 skipped offline).
- Production build verified: backend packaged into `niyojana-backend-1.0.0.jar`, frontend built cleanly into `dist/`.

---

## Technology Stack
- **Frontend**: React 18, Vite, Tailwind CSS, Axios, Lucide React
- **Backend**: Java 21, Spring Boot 3.3.x, Spring Web, Spring Data MongoDB
- **Database**: MongoDB
- **Build Tools**: Maven (Backend), npm / Vite (Frontend)

---

## Getting Started

### Prerequisites
- Node.js (v18+ or v24+) & npm
- JDK 21 (or compatible JDK with Java 21 release target)
- MongoDB instance (local or Atlas URI)

### Backend Setup
```bash
cd backend
# Run with Spring Boot Maven plugin
mvn spring-boot:run
```
Backend runs at: `http://localhost:8081`  
Health check endpoint: `http://localhost:8081/api/v1/health`

### Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at: `http://localhost:5173` (proxied to backend `/api` in `vite.config.js`)
