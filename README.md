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
Backend runs at: `http://localhost:8080`  
Health check endpoint: `http://localhost:8080/api/v1/health`

### Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at: `http://localhost:5173` (proxied to backend `/api` in `vite.config.js`)
