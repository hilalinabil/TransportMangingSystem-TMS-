# Transport Management System (TMS)

## Overview

Transport Management System (TMS) is an enterprise-grade web application designed to manage transportation and logistics operations for companies that provide passenger and freight transportation services.

The platform centralizes the management of:

* Fleet vehicles
* Drivers
* Client companies
* Contracts
* Transport missions
* Maintenance operations
* Administrative documents
* Monitoring and reporting

The project is being developed as part of an internship project and follows a modern software engineering approach combining a **Modular Monolith** architecture for the core business domain with **independent services** for cross-cutting concerns such as authentication, notifications, payments, geolocation, and document management.

---

# Project Goals

The main objectives of the system are:

* Centralize transportation operations.
* Improve fleet utilization.
* Simplify mission planning and assignment.
* Manage vehicle and driver availability.
* Track maintenance operations.
* Manage contracts and client relationships.
* Provide operational dashboards and KPIs.
* Apply modern DevOps practices.
* Build a scalable architecture that can evolve toward event-driven systems.

---

# Architecture

## Architectural Approach

The project follows a **Hybrid Architecture**:

### Core Application

The core business logic is implemented as a **Modular Monolith**.

Modules:

* Fleet Management
* Driver Management
* Client Management
* Contract Management
* Mission Management
* Maintenance Management
* Dashboard & Reporting

### Independent Services

Certain domains are isolated as standalone services:

* Authentication Service
* Notification Service
* Payment Service (Future)
* Map Service (Future)
* File Management Service (Future)

This approach provides:

* Better maintainability
* Easier development
* Improved security
* Better scalability
* Future migration path toward microservices

---

# Technology Stack

## Frontend

* React
* TypeScript
* React Router
* Axios
* React Query
* Material UI
* Leaflet (Maps)

## Backend

* Java 21
* Spring Boot 3
* Spring Security
* Spring Data JPA
* Hibernate
* JWT Authentication
* Maven

## Database

* MySQL

## DevOps

* Docker
* Docker Compose
* GitHub Actions
* Nginx

## Monitoring

* Prometheus
* Grafana

## Future Technologies

* Apache Kafka
* Redis
* ELK Stack

---

# Repository Structure

```text
transport-management-system/

├── frontend/
│
├── tms-core/
│
├── auth-service/
│
├── notification-service/
│
├── nginx/
│
├── monitoring/
│
├── docs/
│
├── docker-compose.yml
│
└── README.md
```

---

# Core Modules

## Fleet Management

Manages:

* Vehicles
* Vehicle status
* Vehicle availability
* Fleet statistics
* Vehicle history

Vehicle statuses:

* Available
* Assigned
* In Mission
* Maintenance
* Out of Service

---

## Driver Management

Manages:

* Driver profiles
* Driver availability
* Driver licenses
* Driver assignment history

Driver statuses:

* Available
* Assigned
* On Leave
* Suspended

---

## Client Management

Manages:

* Business clients
* Contact information
* Contract relationships
* Client history

---

## Contract Management

Manages:

* Contract creation
* Contract renewal
* Contract expiration
* Contract archive

---

## Mission Management

Central business module.

Manages:

* Mission creation
* Vehicle assignment
* Driver assignment
* Mission planning
* Mission tracking

Mission statuses:

* Planned
* Assigned
* Started
* In Progress
* Completed
* Cancelled

---

## Maintenance Management

Manages:

* Preventive maintenance
* Corrective maintenance
* Technical inspections
* Maintenance history

---

# Authentication Service

Responsibilities:

* User registration
* User authentication
* JWT generation
* Refresh tokens
* Role management

Roles:

* SUPER_ADMIN
* ADMIN
* FLEET_MANAGER
* OPERATIONS_MANAGER
* DRIVER
* CLIENT

---

# Notification Service

Responsibilities:

* Email notifications
* Mission alerts
* Contract expiration alerts
* Vehicle maintenance reminders
* Document expiration alerts

---

# Security

Security measures include:

* JWT Authentication
* Role-Based Access Control (RBAC)
* Password hashing with BCrypt
* Input validation
* Secure API endpoints
* HTTPS support

---

# Monitoring

The system includes:

## Prometheus

Monitoring:

* CPU Usage
* Memory Usage
* JVM Metrics
* HTTP Requests
* Application Health

## Grafana

Dashboards:

* Infrastructure Dashboard
* Application Dashboard
* Fleet Dashboard
* Business Dashboard

---

# Development Workflow

## Branch Strategy

```text
main

develop

feature/auth-service

feature/notification-service

feature/vehicle-module

feature/driver-module

feature/mission-module

feature/dashboard
```

Workflow:

```text
Feature Branch
      ↓
Develop
      ↓
Main
```

---

# Docker Architecture

Containers:

* Frontend
* TMS Core
* Auth Service
* Notification Service
* MySQL
* Nginx
* Prometheus
* Grafana

Each component runs independently while communicating through internal Docker networks.

---

# CI/CD Pipeline

GitHub Actions pipeline:

1. Source Code Checkout
2. Build
3. Unit Tests
4. Docker Build
5. Docker Image Publishing
6. Deployment
7. Health Checks

---

# Development Roadmap

## Phase 1

* Project setup
* Database design
* Authentication Service

## Phase 2

* Fleet Management
* Driver Management

## Phase 3

* Client Management
* Contract Management

## Phase 4

* Mission Management

## Phase 5

* Dashboard
* Monitoring

## Phase 6

* Dockerization
* CI/CD
* Deployment

---

# Future Improvements

## Kafka

Introduce event-driven architecture:

Events:

* MissionCreated
* MissionAssigned
* MissionCompleted
* DriverAssigned
* MaintenanceScheduled

---

## Redis

Use cases:

* Caching
* Session storage
* Rate limiting

---

## ELK Stack

Centralized logging:

* Elasticsearch
* Logstash
* Kibana

---

## Microservices Evolution

Potential future service extraction:

* Fleet Service
* Mission Service
* Analytics Service
* Billing Service

---

# Project Status

🚧 Currently Under Development

This project is actively being developed as part of an internship focused on enterprise software engineering, system design, DevOps practices, and scalable backend architectures.

---

# License

This project is intended for educational and internship purposes.
