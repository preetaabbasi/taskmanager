# Task Manager — Architecture & Design Decisions

## Table of Contents

1. [Feature Summary](#1-feature-summary)
2. [Business Context](#2-business-context)
3. [Technical Architecture](#3-technical-architecture)
4. [Component Responsibilities](#4-component-responsibilities)
5. [Data Flow](#5-data-flow)
6. [Architecture Diagrams (PlantUML)](#6-architecture-diagrams-plantuml)
7. [Use Cases](#7-use-cases)
8. [Acceptance Criteria](#8-acceptance-criteria)
9. [Test Strategy](#9-test-strategy)
10. [Architecture Decisions](#10-architecture-decisions)

---

## 1. Feature Summary

The **Task Manager** is a full-stack web application that provides CRUD (Create, Read, Update, Delete) capabilities for managing tasks. Users can create tasks with a title, description, status, and due date. Tasks can be sorted by status or due date, and searched by title. The application uses a React frontend communicating with a Spring Boot REST API backed by an H2 in-memory database.

---

## 2. Business Context

### Problem Statement
Teams need a lightweight, self-contained task management tool for tracking work items through their lifecycle (To Do, In Progress, Done).

### Goals
- Provide a simple, intuitive UI for task management
- Expose a well-documented REST API
- Demonstrate clean architecture and modern full-stack development practices
- Enable rapid development with AI-assisted tooling

### Non-Goals
- User authentication (single-user application)
- Persistent storage (in-memory only for demo purposes)
- Multi-tenant support

---

## 3. Technical Architecture

### High-Level Overview

```
┌─────────────────────┐        HTTP/JSON         ┌─────────────────────────┐
│   React Frontend    │  ◄──────────────────────► │   Spring Boot Backend   │
│  (Vite + TS + TW)   │     localhost:5173        │     localhost:8080       │
│                     │     proxy → :8080          │                         │
│  ┌───────────────┐  │                           │  ┌───────────────────┐  │
│  │  Components   │  │                           │  │  TaskController    │  │
│  │  TaskList     │  │    GET /api/tasks          │  │  (REST endpoints) │  │
│  │  TaskForm     │  │    POST /api/tasks         │  ├───────────────────┤  │
│  │  TaskItem     │  │    PUT /api/tasks/{id}     │  │  TaskServiceImpl  │  │
│  ├───────────────┤  │    DELETE /api/tasks/{id}  │  │  (Business logic) │  │
│  │  useTasks     │  │                           │  ├───────────────────┤  │
│  │  (Custom Hook)│  │                           │  │  TaskRepository   │  │
│  ├───────────────┤  │                           │  │  (Spring Data JPA)│  │
│  │  taskApi.ts   │  │                           │  ├───────────────────┤  │
│  │  (Axios)      │  │                           │  │  H2 Database      │  │
│  └───────────────┘  │                           │  │  (In-Memory)      │  │
└─────────────────────┘                           └─────────────────────────┘
```

### Technology Choices

| Concern           | Choice                | Rationale                                              |
|-------------------|-----------------------|--------------------------------------------------------|
| Backend Framework | Spring Boot 3.5       | Industry-standard, production-ready, rich ecosystem    |
| Language          | Java 21               | Latest LTS, modern language features                   |
| Frontend Framework| React 18 + TypeScript | Type safety, component-based architecture              |
| Build (Frontend)  | Vite                  | Fast HMR, native ES modules, minimal config            |
| CSS Framework     | TailwindCSS 3         | Utility-first, rapid UI development, no custom CSS     |
| HTTP Client       | Axios                 | Promise-based, interceptors, clean error handling      |
| Database          | H2 (in-memory)        | Zero config, embedded, ideal for development/demo      |
| API Documentation | SpringDoc OpenAPI     | Auto-generated Swagger UI from annotations             |
| Testing           | JUnit 5 + Mockito     | Standard testing stack for Spring Boot                 |

---

## 4. Component Responsibilities

### Backend Components

| Component                | Responsibility                                           |
|--------------------------|----------------------------------------------------------|
| `TaskManagerApplication` | Spring Boot entry point                                  |
| `TaskController`         | REST API endpoint definitions, request validation        |
| `TaskService`            | Business logic interface (abstraction layer)             |
| `TaskServiceImpl`        | CRUD business logic implementation                       |
| `TaskRepository`         | Data access layer (Spring Data JPA)                      |
| `Task`                   | JPA entity representing a task                           |
| `TaskRequest`            | Inbound DTO with validation constraints                  |
| `TaskResponse`           | Outbound DTO for API responses                           |
| `TaskStatus`             | Enum: TODO, IN_PROGRESS, DONE                            |
| `GlobalExceptionHandler` | Centralized error handling (`@RestControllerAdvice`)     |
| `TaskNotFoundException`  | Domain exception for missing tasks                       |
| `CorsConfig`             | CORS filter configuration                                |
| `OpenApiConfig`          | Swagger/OpenAPI metadata configuration                   |
| `DataInitializer`        | Sample data seeding on startup                           |

### Frontend Components

| Component      | Responsibility                                             |
|----------------|------------------------------------------------------------|
| `App.tsx`      | Root component, state orchestration, layout                |
| `TaskList.tsx` | Renders task grid with search/sort controls                |
| `TaskItem.tsx` | Individual task card with status dropdown, edit/delete      |
| `TaskForm.tsx` | Create/edit form with client-side validation               |
| `useTasks.ts`  | Custom hook encapsulating CRUD state and API calls         |
| `taskApi.ts`   | Axios wrapper for all REST API calls                       |
| `Task.ts`      | TypeScript interfaces and types                            |

---

## 5. Data Flow

### Create Task Flow

```
User fills form → TaskForm validates → taskApi.createTask(request)
  → POST /api/tasks → TaskController.createTask()
    → @Valid validates TaskRequest
    → TaskServiceImpl.createTask()
      → TaskRepository.save(task)
      → Returns TaskResponse
    → HTTP 201 Created
  → useTasks.addTask() updates local state
  → TaskList re-renders with new task
```

### Read Tasks Flow

```
App mounts → useTasks.loadTasks()
  → taskApi.fetchTasks(sortBy, search)
  → GET /api/tasks?sortBy=...&search=...
    → TaskController.getAllTasks()
    → TaskServiceImpl.getAllTasks()
      → TaskRepository.findAll() / findByTitle... / findAllByOrder...
      → Maps entities to TaskResponse list
    → HTTP 200 OK
  → useTasks sets tasks state
  → TaskList renders task cards
```

### Update Task Flow (Status Change)

```
User selects new status in dropdown → TaskItem.handleStatusChange()
  → taskApi.updateTask(id, request)
  → PUT /api/tasks/{id} → TaskController.updateTask()
    → TaskServiceImpl.updateTask()
      → TaskRepository.findById(id) (or throw 404)
      → Updates fields, TaskRepository.save()
    → HTTP 200 OK
  → useTasks.editTask() updates local state
```

### Delete Task Flow

```
User clicks Delete → confirm() → TaskItem.handleDelete()
  → taskApi.deleteTask(id)
  → DELETE /api/tasks/{id} → TaskController.deleteTask()
    → TaskServiceImpl.deleteTask()
      → TaskRepository.existsById(id) (or throw 404)
      → TaskRepository.deleteById(id)
    → HTTP 204 No Content
  → useTasks.removeTask() removes from local state
```

---

## 6. Architecture Diagrams (PlantUML)

### 6.1 Component Diagram

```plantuml
@startuml Component Diagram
skinparam componentStyle rectangle

package "Frontend (React SPA)" {
  [App.tsx] as App
  [TaskList.tsx] as TaskList
  [TaskForm.tsx] as TaskForm
  [TaskItem.tsx] as TaskItem
  [useTasks.ts] as UseTasks
  [taskApi.ts] as TaskApi

  App --> TaskList
  App --> TaskForm
  TaskList --> TaskItem
  App --> UseTasks
  UseTasks --> TaskApi
}

package "Backend (Spring Boot)" {
  [TaskController] as Controller
  [TaskServiceImpl] as Service
  [TaskRepository] as Repository
  [GlobalExceptionHandler] as ExHandler
  [CorsConfig] as Cors
  [OpenApiConfig] as OpenApi
  [DataInitializer] as DataInit

  Controller --> Service
  Service --> Repository
  Controller ..> ExHandler : handles exceptions
  DataInit --> Repository
}

database "H2 Database\n(In-Memory)" as DB

TaskApi --> Controller : HTTP/JSON\nREST API
Repository --> DB : JPA/JDBC

@enduml
```

### 6.2 Class Diagram

```plantuml
@startuml Class Diagram
skinparam classAttributeIconSize 0

enum TaskStatus {
  TODO
  IN_PROGRESS
  DONE
}

class Task <<Entity>> {
  -id: Long
  -title: String
  -description: String
  -status: TaskStatus
  -dueDate: LocalDate
}

class TaskRequest <<DTO>> {
  -title: String {NotBlank, Size(max=100)}
  -description: String {Size(max=500)}
  -status: TaskStatus {NotNull}
  -dueDate: LocalDate
}

class TaskResponse <<DTO>> {
  -id: Long
  -title: String
  -description: String
  -status: TaskStatus
  -dueDate: LocalDate
  +{static} fromEntity(Task): TaskResponse
}

interface TaskService <<interface>> {
  +getAllTasks(sortBy, search): List<TaskResponse>
  +getTaskById(id): TaskResponse
  +createTask(request): TaskResponse
  +updateTask(id, request): TaskResponse
  +deleteTask(id): void
}

class TaskServiceImpl <<Service>> {
  -taskRepository: TaskRepository
  +getAllTasks(sortBy, search): List<TaskResponse>
  +getTaskById(id): TaskResponse
  +createTask(request): TaskResponse
  +updateTask(id, request): TaskResponse
  +deleteTask(id): void
}

interface TaskRepository <<Repository>> {
  +findByStatus(status): List<Task>
  +findAllByOrderByDueDateAsc(): List<Task>
  +findAllByOrderByStatusAsc(): List<Task>
  +findByTitleContainingIgnoreCase(keyword): List<Task>
}

class TaskController <<RestController>> {
  -taskService: TaskService
  +getAllTasks(sortBy, search): ResponseEntity
  +getTaskById(id): ResponseEntity
  +createTask(request): ResponseEntity
  +updateTask(id, request): ResponseEntity
  +deleteTask(id): ResponseEntity
}

class GlobalExceptionHandler <<ControllerAdvice>> {
  +handleTaskNotFound(ex): ResponseEntity
  +handleValidationErrors(ex): ResponseEntity
  +handleGenericException(ex): ResponseEntity
}

class TaskNotFoundException <<RuntimeException>> {
  +TaskNotFoundException(id: Long)
}

Task --> TaskStatus
TaskRequest --> TaskStatus
TaskResponse --> TaskStatus
TaskService <|.. TaskServiceImpl
TaskServiceImpl --> TaskRepository
TaskController --> TaskService
TaskServiceImpl ..> TaskNotFoundException : throws
GlobalExceptionHandler ..> TaskNotFoundException : catches
TaskResponse ..> Task : fromEntity()

@enduml
```

### 6.3 Sequence Diagram — Create Task

```plantuml
@startuml Create Task Sequence
actor User
participant "TaskForm\n(React)" as Form
participant "useTasks\n(Hook)" as Hook
participant "taskApi\n(Axios)" as Api
participant "TaskController\n(Spring)" as Controller
participant "TaskServiceImpl" as Service
participant "TaskRepository" as Repo
database "H2 Database" as DB

User -> Form : Fill form & submit
Form -> Form : Client-side validation
Form -> Hook : addTask(request)
Hook -> Api : createTask(request)
Api -> Controller : POST /api/tasks\n{title, description, status, dueDate}
Controller -> Controller : @Valid validation
Controller -> Service : createTask(request)
Service -> Service : Build Task entity
Service -> Repo : save(task)
Repo -> DB : INSERT INTO tasks
DB --> Repo : Persisted task with generated ID
Repo --> Service : Task entity
Service -> Service : TaskResponse.fromEntity(task)
Service --> Controller : TaskResponse
Controller --> Api : HTTP 201 Created\n{id, title, ...}
Api --> Hook : TaskResponse
Hook -> Hook : Update tasks state
Hook --> Form : Success
Form -> Form : Reset form
Form --> User : Show new task in list

@enduml
```

### 6.4 State Diagram — Task Status Lifecycle

```plantuml
@startuml Task Status State Diagram
skinparam stateBackgroundColor<<TODO>> #FFFDE7
skinparam stateBackgroundColor<<INPROGRESS>> #E3F2FD
skinparam stateBackgroundColor<<DONE>> #E8F5E9

[*] --> TODO : Task Created

state TODO <<TODO>> {
}

state IN_PROGRESS <<INPROGRESS>> {
}

state DONE <<DONE>> {
}

TODO --> IN_PROGRESS : Start work
TODO --> DONE : Mark complete
IN_PROGRESS --> DONE : Complete task
IN_PROGRESS --> TODO : Move back to backlog
DONE --> TODO : Reopen task
DONE --> IN_PROGRESS : Resume work

DONE --> [*] : Task Deleted
TODO --> [*] : Task Deleted
IN_PROGRESS --> [*] : Task Deleted

@enduml
```

### 6.5 Block Architecture Diagram

```plantuml
@startuml Block Architecture
skinparam rectangle {
  BackgroundColor<<frontend>> #E3F2FD
  BackgroundColor<<backend>> #FFF3E0
  BackgroundColor<<data>> #E8F5E9
  BackgroundColor<<infra>> #F3E5F5
}

rectangle "Presentation Tier" <<frontend>> {
  rectangle "React SPA" as SPA {
    rectangle "Components\n(TaskList, TaskForm, TaskItem)" as Components
    rectangle "State Management\n(useTasks Hook)" as State
    rectangle "API Client\n(Axios / taskApi.ts)" as ApiClient
  }
}

rectangle "Application Tier" <<backend>> {
  rectangle "Spring Boot Application" as SpringApp {
    rectangle "REST Controller\n(@RestController)" as Rest
    rectangle "Service Layer\n(@Service)" as SvcLayer
    rectangle "Exception Handling\n(@ControllerAdvice)" as EH
    rectangle "Configuration\n(CORS, OpenAPI)" as Config
  }
}

rectangle "Data Tier" <<data>> {
  rectangle "Spring Data JPA\n(TaskRepository)" as JPA
  rectangle "H2 Database\n(In-Memory)" as H2
}

rectangle "Cross-Cutting" <<infra>> {
  rectangle "Bean Validation\n(Jakarta)" as Validation
  rectangle "Swagger UI\n(SpringDoc)" as Swagger
  rectangle "Actuator\n(Health Check)" as Actuator
}

Components --> State
State --> ApiClient
ApiClient --> Rest : HTTP/JSON
Rest --> SvcLayer
Rest --> EH
SvcLayer --> JPA
JPA --> H2
Rest ..> Validation
Rest ..> Config
SpringApp ..> Swagger
SpringApp ..> Actuator

@enduml
```

### 6.6 Deployment Diagram

```plantuml
@startuml Deployment Diagram
node "Developer Machine" {
  node "Frontend Dev Server" as FDS {
    [Vite Dev Server\nport 5173] as Vite
    [React SPA] as ReactApp
  }

  node "Backend Server" as BS {
    [Spring Boot\nport 8080] as SpringBoot
    [Embedded Tomcat] as Tomcat
    [H2 In-Memory DB] as H2
  }

  Vite --> SpringBoot : Proxy /api/* requests\nto localhost:8080
  SpringBoot --> H2
  ReactApp --> Vite
}

actor "Browser" as Browser
Browser --> Vite : http://localhost:5173
Browser --> SpringBoot : http://localhost:8080/swagger-ui.html

@enduml
```

---

## 7. Use Cases

### UC-01: View All Tasks
- **Actor:** User
- **Precondition:** Application is running
- **Flow:** User opens the home page; all tasks are displayed in a grid layout
- **Postcondition:** Tasks are displayed with title, description, status badge, and due date

### UC-02: Create a Task
- **Actor:** User
- **Precondition:** User is on the home page
- **Flow:** User clicks "New Task", fills in the form, and submits
- **Postcondition:** New task appears in the list with status TODO

### UC-03: Edit a Task
- **Actor:** User
- **Precondition:** At least one task exists
- **Flow:** User clicks "Edit" on a task; form pre-fills with task data; user modifies and saves
- **Postcondition:** Task is updated in the list

### UC-04: Change Task Status
- **Actor:** User
- **Precondition:** At least one task exists
- **Flow:** User selects a new status from the dropdown on a task card
- **Postcondition:** Task status is updated immediately

### UC-05: Delete a Task
- **Actor:** User
- **Precondition:** At least one task exists
- **Flow:** User clicks "Delete"; confirms in dialog
- **Postcondition:** Task is removed from the list

### UC-06: Search Tasks
- **Actor:** User
- **Flow:** User types a keyword in the search bar
- **Postcondition:** Task list filters to show only tasks matching the keyword in title

### UC-07: Sort Tasks
- **Actor:** User
- **Flow:** User selects a sort option (by Status or Due Date)
- **Postcondition:** Tasks are reordered accordingly

---

## 8. Acceptance Criteria

### Gherkin Format

```gherkin
Feature: Task Management CRUD

  Scenario: Create a new task
    Given the user is on the home page
    When the user clicks "New Task"
    And fills in "Title" with "Implement login"
    And selects status "TODO"
    And clicks "Create Task"
    Then the task "Implement login" appears in the task list
    And the API returns HTTP 201

  Scenario: Create task with validation error
    Given the user is on the task form
    When the user submits the form with an empty title
    Then a validation error "Title is required" is displayed
    And no API call is made

  Scenario: Create task with title exceeding limit
    Given the user is on the task form
    When the user enters a title with 101 characters
    And clicks "Create Task"
    Then a validation error "Title must not exceed 100 characters" is displayed

  Scenario: View all tasks
    Given there are 5 tasks in the database
    When the user opens the home page
    Then 5 task cards are displayed
    And each card shows title, status badge, and due date

  Scenario: Edit an existing task
    Given a task "Old Title" exists
    When the user clicks "Edit" on that task
    And changes the title to "New Title"
    And clicks "Update Task"
    Then the task shows "New Title" in the list

  Scenario: Delete a task
    Given a task "To Delete" exists
    When the user clicks "Delete" on that task
    And confirms the deletion
    Then the task is removed from the list
    And the API returns HTTP 204

  Scenario: Change task status via dropdown
    Given a task with status "TODO" exists
    When the user changes the status dropdown to "IN_PROGRESS"
    Then the task status badge updates to "In Progress"
    And the API receives a PUT request

  Scenario: Search tasks by title
    Given tasks "Backend API" and "Frontend UI" exist
    When the user types "Backend" in the search bar
    Then only "Backend API" is displayed

  Scenario: Sort tasks by due date
    Given tasks with various due dates exist
    When the user selects "Sort: By Due Date"
    Then tasks are displayed in ascending due date order

  Scenario: Handle API failure gracefully
    Given the backend is unavailable
    When the user opens the home page
    Then an error message "Failed to load tasks" is displayed

  Scenario: Get non-existent task returns 404
    Given no task with ID 999 exists
    When a GET request is made to /api/tasks/999
    Then the API returns HTTP 404
    And the response contains "Task not found with id: 999"
```

---

## 9. Test Strategy

### 9.1 Unit Tests

| Test Class              | Layer      | Framework        | Tests |
|-------------------------|------------|------------------|-------|
| `TaskRepositoryTest`    | Repository | @DataJpaTest     | 7     |
| `TaskServiceImplTest`   | Service    | Mockito          | 10    |
| `TaskControllerTest`    | Controller | @WebMvcTest      | 13    |
| `TaskManagerApplicationTest` | Integration | @SpringBootTest | 1  |

### 9.2 Test Scenarios by Layer

**Repository Layer (`TaskRepositoryTest`):**
- Save and retrieve a task
- Find tasks by status
- Find all tasks ordered by due date
- Find all tasks ordered by status
- Search tasks by title (case-insensitive)
- Delete a task by ID
- Return empty when task not found

**Service Layer (`TaskServiceImplTest`):**
- Return all tasks (no sort, no search)
- Return tasks sorted by due date
- Return tasks sorted by status
- Search tasks by title keyword
- Return empty list when no tasks
- Return task when found by ID
- Throw TaskNotFoundException when not found
- Create and return a new task
- Update an existing task
- Throw when updating non-existent task
- Delete an existing task
- Throw when deleting non-existent task

**Controller Layer (`TaskControllerTest`):**
- GET /api/tasks returns 200 with task list
- GET /api/tasks returns empty list
- GET /api/tasks with sortBy parameter
- GET /api/tasks with search parameter
- GET /api/tasks/{id} returns 200 when found
- GET /api/tasks/{id} returns 404 when not found
- POST /api/tasks returns 201 on success
- POST /api/tasks returns 400 when title blank
- POST /api/tasks returns 400 when title too long
- POST /api/tasks returns 400 when status null
- POST /api/tasks returns 400 when description too long
- PUT /api/tasks/{id} returns 200 on success
- PUT /api/tasks/{id} returns 404 when not found
- PUT /api/tasks/{id} returns 400 for invalid payload
- DELETE /api/tasks/{id} returns 204 on success
- DELETE /api/tasks/{id} returns 404 when not found

### 9.3 Edge Cases

| Scenario                          | Expected Behavior                    |
|-----------------------------------|--------------------------------------|
| Empty title                       | 400 Bad Request with field error     |
| Title with 100 characters         | Accepted (boundary)                  |
| Title with 101 characters         | 400 Bad Request                      |
| Description with 500 characters   | Accepted (boundary)                  |
| Description with 501 characters   | 400 Bad Request                      |
| Null status                       | 400 Bad Request                      |
| Invalid status string             | 400 Bad Request (deserialization)    |
| Task ID = 0 or negative           | 404 Not Found                        |
| Concurrent delete + update        | One succeeds, one gets 404           |
| Very long search string           | Returns empty results gracefully     |
| Special characters in title       | Stored and retrieved correctly       |

---

## 10. Architecture Decisions

### ADR-01: Layered Architecture (Controller → Service → Repository)

**Context:** Need a maintainable, testable backend structure.
**Decision:** Use a classic three-layer architecture with clear separation of concerns.
**Consequences:**
- Each layer can be tested independently (MockMvc, Mockito, DataJpaTest)
- Service interface allows future implementation swapping
- Slightly more boilerplate than a minimal approach

### ADR-02: DTO Pattern (TaskRequest / TaskResponse)

**Context:** Need to decouple API contracts from JPA entities.
**Decision:** Use separate Request and Response DTOs.
**Consequences:**
- API contract is independent of database schema changes
- Validation annotations live on DTOs, not entities
- Prevents accidental exposure of internal fields

### ADR-03: H2 In-Memory Database

**Context:** Demo/development application with no persistence requirements.
**Decision:** Use H2 in-memory database with `create-drop` strategy.
**Consequences:**
- Zero configuration, no external database needed
- Data resets on every restart (acceptable for demo)
- Easy to swap to PostgreSQL for production (just change datasource config)

### ADR-04: Vite + TailwindCSS for Frontend

**Context:** Need a fast, modern frontend build tool with minimal CSS overhead.
**Decision:** Use Vite (over CRA) and TailwindCSS (over Material UI).
**Consequences:**
- Sub-second HMR, fast production builds
- Utility-first CSS reduces custom stylesheet maintenance
- No component library dependency — full design control

### ADR-05: Custom Hook for State Management

**Context:** Need centralized state for CRUD operations without a heavy state library.
**Decision:** Use a custom React hook (`useTasks`) instead of Redux/Zustand.
**Consequences:**
- Simple, minimal boilerplate for a single-entity app
- All CRUD + sort/search logic encapsulated in one hook
- Would need to migrate to Redux/Zustand if app grows significantly

### ADR-06: Vite Proxy for Development CORS

**Context:** Frontend (port 5173) and backend (port 8080) run on different origins.
**Decision:** Use Vite's built-in proxy to forward `/api/*` to the backend.
**Consequences:**
- No CORS issues in development
- Backend `CorsConfig` still provided for production/Swagger UI access
- Same-origin requests simplify cookie/credential handling

### ADR-07: Centralized Exception Handling

**Context:** Need consistent error response format across all endpoints.
**Decision:** Use `@RestControllerAdvice` with structured error responses.
**Consequences:**
- All errors return a consistent JSON structure
- Validation errors include per-field messages
- Frontend can reliably parse and display errors

### ADR-08: SpringDoc OpenAPI for API Documentation

**Context:** Need interactive API documentation for developers and testing.
**Decision:** Use SpringDoc with annotation-driven OpenAPI 3 specs.
**Consequences:**
- Swagger UI auto-generated at `/swagger-ui.html`
- API docs stay in sync with code
- No separate documentation maintenance

---

*Document generated with AI assistance — April 15, 2026*

