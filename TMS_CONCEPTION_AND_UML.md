# Enterprise Transport Management System (TMS) — System Conception & UML Diagrams

> **Document Classification:** System Conception, Database Modeling & UML Architectural Report  
> **System Name:** Transport Management System (TMS Enterprise)  
> **Version:** 1.0.0 (Production Release)  
> **Diagram Standard:** GitHub Flavored Markdown (GFM) Mermaid  

---

## 1. Introduction & Conceptual Foundations

The **Transport Management System (TMS)** is designed around a modular domain model separating security identities from operational logistics artifacts.

### 1.1 Conceptual Domain Separation Rationale
1. **Authentication & Security Domain (`auth-db`)**:
   - Manages identity credentials (`StaffUser`, `ClientUser`).
   - Enforces role-based authorization (`SUPER_ADMIN`, `ADMIN`, `DRIVER`, `CLIENT`).
   - Maintains an immutable audit log (`AuditLog`).
2. **TMS Core Operations Domain (`tms-db`)**:
   - Manages physical resources (`Vehicle`, `DriverProfile`).
   - Tracks operational workflows (`TransportRequest`, `Mission`, `MaintenanceRecord`).

---

## 2. Use Case Diagrams

### 2.1 Complete System Use Case Diagram

```mermaid
graph TD
    subgraph System Actors
        SA[Super Admin]
        AD[Admin / Dispatcher]
        DR[Driver]
        CL[Corporate Client]
    end

    subgraph Auth & Security Module
        UC1[Register Client Account]
        UC2[Authenticate / Login]
        UC3[Provision Admin Account]
        UC4[Provision Staff / Driver Account]
        UC5[Enable / Disable User Account]
        UC6[View Security Audit Logs]
    end

    subgraph Operations & Logistics Module
        UC7[Submit Transport Request]
        UC8[Approve / Reject Transport Request]
        UC9[Manage Vehicles Fleet]
        UC10[Manage Driver Profiles]
        UC11[Create & Dispatch Mission]
        UC12[Update Mission Status]
        UC13[Schedule Vehicle Maintenance]
        UC14[View Operational Dashboard Analytics]
    end

    subgraph Observability Module
        UC15[View Prometheus & Grafana System Metrics]
    end

    CL --> UC1
    CL --> UC2
    CL --> UC7

    DR --> UC2
    DR --> UC12

    AD --> UC2
    AD --> UC4
    AD --> UC5
    AD --> UC6
    AD --> UC8
    AD --> UC9
    AD --> UC10
    AD --> UC11
    AD --> UC13
    AD --> UC14
    AD --> UC15

    SA --> UC2
    SA --> UC3
    SA --> UC4
    SA --> UC5
    SA --> UC6
    SA --> UC8
    SA --> UC9
    SA --> UC10
    SA --> UC11
    SA --> UC13
    SA --> UC14
    SA --> UC15
```

---

## 3. Comprehensive Domain Class Diagram

```mermaid
classDiagram
    namespace AuthDomain {
        class StaffUser {
            +Long id
            +String matricule
            +String firstName
            +String lastName
            +String email
            +String password
            +Role role
            +Boolean enabled
            +Long createdById
            +LocalDateTime lastLoginAt
        }

        class ClientUser {
            +Long id
            +String companyName
            +String responsibleFirstName
            +String responsibleLastName
            +String email
            +String password
            +Boolean enabled
            +LocalDateTime lastLoginAt
        }

        class AuditLog {
            +Long id
            +String actorUsername
            +String actorRole
            +String action
            +String module
            +String details
            +LocalDateTime timestamp
        }

        class Role {
            <<enumeration>>
            SUPER_ADMIN
            ADMIN
            DRIVER
        }
    }

    namespace TmsDomain {
        class Vehicle {
            +Long id
            +String licensePlate
            +String brand
            +String model
            +Double capacityTons
            +VehicleStatus status
        }

        class DriverProfile {
            +Long id
            +Long staffUserId
            +String licenseNumber
            +String phoneNumber
            +AvailabilityStatus availability
        }

        class TransportRequest {
            +Long id
            +Long clientId
            +String pickupLocation
            +String deliveryLocation
            +Double weightTons
            +String cargoDescription
            +TransportRequestStatus status
            +String rejectionReason
        }

        class Mission {
            +Long id
            +Long transportRequestId
            +Long driverId
            +Long vehicleId
            +MissionStatus status
            +LocalDateTime dispatchedAt
            +LocalDateTime completedAt
        }

        class MaintenanceRecord {
            +Long id
            +Long vehicleId
            +String description
            +Double cost
            +MaintenanceStatus status
            +LocalDate scheduledDate
            +LocalDate completedDate
        }

        class VehicleStatus {
            <<enumeration>>
            AVAILABLE
            IN_USE
            MAINTENANCE
            OUT_OF_SERVICE
        }

        class AvailabilityStatus {
            <<enumeration>>
            AVAILABLE
            ON_MISSION
            SUSPENDED
        }

        class TransportRequestStatus {
            <<enumeration>>
            PENDING
            APPROVED
            REJECTED
            IN_PROGRESS
            COMPLETED
        }

        class MissionStatus {
            <<enumeration>>
            DISPATCHED
            IN_TRANSIT
            COMPLETED
            CANCELLED
        }

        class MaintenanceStatus {
            <<enumeration>>
            SCHEDULED
            IN_PROGRESS
            COMPLETED
            CANCELLED
        }
    }

    StaffUser --> Role
    Vehicle --> VehicleStatus
    DriverProfile --> AvailabilityStatus
    TransportRequest --> TransportRequestStatus
    Mission --> MissionStatus
    MaintenanceRecord --> MaintenanceStatus
    TransportRequest "1" <-- "1" Mission
    DriverProfile "1" <-- "0..*" Mission
    Vehicle "1" <-- "0..*" Mission
    Vehicle "1" <-- "0..*" MaintenanceRecord
```

---

## 4. Sequence Diagrams

### 4.1 Client Transport Request Submission Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client as Corporate Client
    participant SPA as React Frontend
    participant API as Spring Boot API
    participant JWT as JwtAuthenticationFilter
    participant TRS as TransportRequestService
    participant DB as TMS Database (tms_db)
    participant AUD as AuditLogService

    Client->>SPA: Fill Cargo Request Form (Pickup, Delivery, Weight)
    SPA->>API: POST /api/transport-requests (Bearer JWT)
    API->>JWT: Validate Token & Role (CLIENT)
    JWT-->>API: Authorized (clientId extracted)
    API->>TRS: createRequest(dto, clientId)
    TRS->>DB: Save TransportRequest (Status = PENDING)
    DB-->>TRS: Entity Persisted (id=101)
    TRS->>AUD: log("CLIENT", "CREATE_REQUEST", "ID: 101")
    TRS-->>API: TransportRequestDto
    API-->>SPA: 201 Created (DTO JSON)
    SPA-->>Client: Display Success Notification
```

### 4.2 Mission Dispatching & Resource Allocation Flow

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Dispatcher / Admin
    participant SPA as React Frontend
    participant API as Spring Boot API
    participant MS as MissionService
    participant VS as VehicleService
    participant DS as DriverProfileService
    participant DB as TMS Database (tms_db)

    Admin->>SPA: Select Approved Request, Driver, Vehicle
    SPA->>API: POST /api/missions (MissionCreateRequest)
    API->>MS: createMission(request)
    MS->>VS: getVehicleById(vehicleId)
    VS-->>MS: Vehicle (Status = AVAILABLE)
    MS->>DS: getDriverById(driverId)
    DS-->>MS: DriverProfile (Availability = AVAILABLE)
    MS->>DB: Save Mission (Status = DISPATCHED)
    MS->>VS: updateStatus(vehicleId, IN_USE)
    MS->>DS: updateAvailability(driverId, ON_MISSION)
    MS->>DB: Update TransportRequest (Status = IN_PROGRESS)
    MS-->>API: MissionDto
    API-->>SPA: 201 Created
    SPA-->>Admin: Show Mission Dispatched Banner
```

### 4.3 Driver Mission Completion Flow

```mermaid
sequenceDiagram
    autonumber
    actor Driver as Driver Staff
    participant SPA as React Frontend
    participant API as Spring Boot API
    participant MS as MissionService
    participant VS as VehicleService
    participant DS as DriverProfileService
    participant TRS as TransportRequestService
    participant DB as TMS Database (tms_db)

    Driver->>SPA: Click "Complete Mission" button
    SPA->>API: PATCH /api/missions/{id}/status?status=COMPLETED
    API->>MS: updateMissionStatus(id, COMPLETED)
    MS->>DB: Fetch Mission entity
    MS->>VS: updateStatus(vehicleId, AVAILABLE)
    MS->>DS: updateAvailability(driverId, AVAILABLE)
    MS->>TRS: updateRequestStatus(transportRequestId, COMPLETED)
    MS->>DB: Save Mission (completedAt = now)
    MS-->>API: Updated MissionDto
    API-->>SPA: 200 OK Response
    SPA-->>Driver: Mission Marked Completed
```

---

## 5. Entity-Relationship (ER) Database Schemas

### 5.1 Auth Database Schema (`auth_db`)

```mermaid
erDiagram
    staff {
        bigint id PK
        varchar matricule UK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar password
        varchar role
        boolean enabled
        bigint created_by_id FK
        datetime created_at
        datetime updated_at
        datetime last_login_at
    }

    clients {
        bigint id PK
        varchar company_name
        varchar responsible_first_name
        varchar responsible_last_name
        varchar email UK
        varchar password
        boolean enabled
        datetime created_at
        datetime updated_at
        datetime last_login_at
    }

    audit_logs {
        bigint id PK
        varchar actor_username
        varchar actor_role
        varchar action
        varchar module
        text details
        datetime timestamp
    }

    staff ||--o{ staff : "created_by"
```

### 5.2 TMS Core Database Schema (`tms_db`)

```mermaid
erDiagram
    vehicles {
        bigint id PK
        varchar license_plate UK
        varchar brand
        varchar model
        double capacity_tons
        varchar status
        datetime created_at
        datetime updated_at
    }

    driver_profiles {
        bigint id PK
        bigint staff_user_id UK
        varchar license_number UK
        varchar phone_number
        varchar availability
        datetime created_at
        datetime updated_at
    }

    transport_requests {
        bigint id PK
        bigint client_id
        varchar pickup_location
        varchar delivery_location
        double weight_tons
        text cargo_description
        varchar status
        text rejection_reason
        datetime created_at
        datetime updated_at
    }

    missions {
        bigint id PK
        bigint transport_request_id UK, FK
        bigint driver_id FK
        bigint vehicle_id FK
        varchar status
        datetime dispatched_at
        datetime completed_at
        datetime created_at
        datetime updated_at
    }

    maintenance_records {
        bigint id PK
        bigint vehicle_id FK
        text description
        double cost
        varchar status
        date scheduled_date
        date completed_date
        datetime created_at
        datetime updated_at
    }

    transport_requests ||--o| missions : "fulfilled_by"
    driver_profiles ||--o{ missions : "assigned_to"
    vehicles ||--o{ missions : "used_in"
    vehicles ||--o{ maintenance_records : "undergoes"
```

---

## 6. State Machine Diagrams

### 6.1 Transport Request Lifecycle

```mermaid
stateDiagram-v8
    [*] --> PENDING: Client Submits Request
    PENDING --> APPROVED: Admin Approves Request
    PENDING --> REJECTED: Admin Rejects Request
    APPROVED --> IN_PROGRESS: Admin Dispatches Mission
    IN_PROGRESS --> COMPLETED: Driver Marks Mission Complete
    REJECTED --> [*]
    COMPLETED --> [*]
```

### 6.2 Vehicle Operational State Transitions

```mermaid
stateDiagram-v8
    [*] --> AVAILABLE: Fleet Registration
    AVAILABLE --> IN_USE: Mission Dispatched
    IN_USE --> AVAILABLE: Mission Completed
    AVAILABLE --> MAINTENANCE: Maintenance Scheduled
    IN_USE --> MAINTENANCE: Breakdown Reported
    MAINTENANCE --> AVAILABLE: Repair Completed
    MAINTENANCE --> OUT_OF_SERVICE: Decommissioned
    OUT_OF_SERVICE --> [*]
```

### 6.3 Driver Profile Availability Transitions

```mermaid
stateDiagram-v8
    [*] --> AVAILABLE: Profile Created
    AVAILABLE --> ON_MISSION: Mission Assigned
    ON_MISSION --> AVAILABLE: Mission Completed
    AVAILABLE --> SUSPENDED: License Expired / Account Disabled
    ON_MISSION --> SUSPENDED: Violation Reported
    SUSPENDED --> AVAILABLE: Reinstated
```

---

## 7. Component & Container Architecture Network Diagram

```mermaid
graph TB
    subgraph Host Network / Docker Stack
        subgraph Web Tier
            FE[Frontend Container: Nginx - Port 80]
        end

        subgraph Application Tier
            APP[Backend Container: Spring Boot - Port 8080]
        end

        subgraph Database Tier
            ADB[(Auth MySQL DB - Port 3307)]
            TDB[(TMS MySQL DB - Port 3308)]
        end

        subgraph Telemetry & Observability Stack
            NE[Node Exporter - Port 9100]
            PROM[Prometheus - Port 9090]
            GRAF[Grafana - Port 3000]
        end
    end

    FE -->|HTTP REST Requests| APP
    APP -->|JDBC Connection| ADB
    APP -->|JDBC Connection| TDB
    PROM -->|Scrape /actuator/prometheus| APP
    PROM -->|Scrape /metrics| NE
    GRAF -->|PromQL Queries| PROM
```
