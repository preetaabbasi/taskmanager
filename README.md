# Task Manager — Full-Stack Web Application

A full-stack task management application built with **Spring Boot** (Java 21) and **React** (TypeScript + Vite + TailwindCSS).
Supports full CRUD operations, sorting, searching, and form validation.

---

## Tech Stack

| Layer      | Technology                                    |
|------------|-----------------------------------------------|
| Frontend   | React 18, TypeScript, Vite, TailwindCSS, Axios |
| Backend    | Spring Boot 3.5, Spring Data JPA, Bean Validation |
| Database   | H2 (in-memory)                                |
| Docs       | SpringDoc OpenAPI (Swagger UI)                |
| Build      | Gradle 8.x (backend), npm + Vite (frontend)  |
| Testing    | JUnit 5, Mockito, MockMvc                    |

---

## Prerequisites

| Tool    | Version |
|---------|---------|
| Java    | 21+     |
| Node.js | 18+     |
| npm     | 9+      |

> **Note:** A Gradle wrapper (`gradlew` / `gradlew.bat`) is included — you do **not** need Gradle installed globally.

---

## Project Structure

```
taskmanager/
├── README.md                        # This file
├── docs/
│   ├── ARCHITECTURE.md              # Architecture & design decisions
│   └── TaskManager.postman_collection.json
├── backend/                         # Spring Boot API
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew / gradlew.bat
│   └── src/
│       ├── main/java/com/awesome/taskmanager/
│       │   ├── TaskManagerApplication.java
│       │   ├── config/               # CORS, OpenAPI, DataInitializer
│       │   ├── controller/           # REST controller
│       │   ├── exception/            # Global error handling
│       │   ├── model/                # Entity, DTOs, enum
│       │   ├── repository/           # Spring Data JPA
│       │   └── service/              # Business logic
│       ├── main/resources/
│       │   └── application.yml
│       └── test/java/                # JUnit 5 tests
└── frontend/                        # React + TypeScript SPA
    ├── package.json
    ├── vite.config.ts
    ├── tailwind.config.js
    └── src/
        ├── App.tsx
        ├── api/taskApi.ts
        ├── components/               # TaskForm, TaskItem, TaskList
        ├── hooks/useTasks.ts
        └── types/Task.ts
```

---

## IDE Setup

### IntelliJ IDEA Ultimate (Recommended)

Ultimate includes full Java, TypeScript, and Node.js support — open **one project** for everything:

1. **File → Open…** → select the `taskmanager/` root folder
2. IntelliJ auto-detects `backend/build.gradle` — click **"Load Gradle Project"** when prompted
3. IntelliJ auto-detects `frontend/package.json` — click **"Run 'npm install'"** when prompted
4. Both modules now have full intellisense, debugging, and run configurations

**Running from the IDE:**

| Module   | How to Run                                                                 |
|----------|----------------------------------------------------------------------------|
| Backend  | Right-click `TaskManagerApplication.java` → **Run**, or Gradle sidebar → `Tasks → application → bootRun` |
| Frontend | Open `package.json` → click ▶ next to `"dev"` script, or Terminal: `cd frontend ; npm run dev` |

**What you get in Ultimate:**

| Feature              | Backend (Java/Spring)    | Frontend (React/TS)         |
|----------------------|--------------------------|-----------------------------|
| Code intellisense    | ✅ Full Java + Spring     | ✅ Full TypeScript + React   |
| Run configurations   | ✅ Auto-detected          | ✅ npm scripts in gutter     |
| Debugging            | ✅ Java debugger           | ✅ JavaScript debugger       |
| Dependency mgmt      | ✅ Gradle tool window      | ✅ npm tool window            |
| Framework support    | ✅ Spring endpoints view   | ✅ Vite/React component nav  |

### IntelliJ IDEA Community Edition

Community Edition does **not** include JavaScript/Node.js support. Two alternatives:

**Option A — Open `taskmanager/` root folder:**

1. **File → Open…** → select the `taskmanager/` root folder
2. Load Gradle project when prompted (backend gets full Java support)
3. Frontend files are visible but without TypeScript intellisense
4. Use the built-in **Terminal** (`Alt+F12`) to run `cd frontend ; npm run dev`

**Option B — Open backend only, attach frontend as plain module:**

1. **File → Open…** → select `taskmanager/backend`
2. **File → Project Structure → Modules → `+` → Import Module**
3. Select `taskmanager/frontend` folder
4. Choose **"Create module from existing sources"** (not Maven/Gradle)
5. Click Next → Finish
6. Use Terminal for all frontend commands

> **Tip:** For full frontend intellisense with Community Edition, open `taskmanager/frontend` in **VS Code** alongside IntelliJ.

---

## Getting Started

### 1. Start the Backend

```bash
cd taskmanager/backend

# Windows
.\gradlew.bat bootRun

# macOS / Linux
./gradlew bootRun
```

The API starts at **http://localhost:8080**.

**Useful URLs:**

| URL                                  | Description        |
|--------------------------------------|--------------------|
| http://localhost:8080/api/tasks       | Tasks REST API     |
| http://localhost:8080/swagger-ui.html | Swagger UI         |
| http://localhost:8080/api-docs        | OpenAPI JSON spec  |
| http://localhost:8080/h2-console      | H2 Database Console|
| http://localhost:8080/actuator/health | Health check       |

> **H2 Console:** Use JDBC URL `jdbc:h2:mem:taskdb`, username `sa`, empty password.

### 2. Start the Frontend

```bash
cd taskmanager/frontend

# Install dependencies (first time only)
npm install

# Start dev server
npm run dev
```

The frontend starts at **http://localhost:5173**.

> The Vite dev server proxies `/api/*` requests to `http://localhost:8080` — no CORS issues in development.

### 3. Build for Production

**Backend:**
```bash
cd backend
.\gradlew.bat build          # Creates JAR in build/libs/
java -jar build/libs/taskmanager-backend-1.0.0-SNAPSHOT.jar
```

**Frontend:**
```bash
cd frontend
npm run build                # Creates static files in dist/
npm run preview              # Preview production build
```

---

## API Endpoints

| Method | Endpoint            | Description              | Request Body  |
|--------|---------------------|--------------------------|---------------|
| GET    | `/api/tasks`        | Get all tasks            | —             |
| GET    | `/api/tasks/{id}`   | Get task by ID           | —             |
| POST   | `/api/tasks`        | Create a new task        | `TaskRequest` |
| PUT    | `/api/tasks/{id}`   | Update an existing task  | `TaskRequest` |
| DELETE | `/api/tasks/{id}`   | Delete a task            | —             |

**Query Parameters (GET /api/tasks):**

| Param    | Type   | Description                      |
|----------|--------|----------------------------------|
| `sortBy` | string | Sort by `status` or `dueDate`    |
| `search` | string | Search tasks by title (case-insensitive) |

**TaskRequest Body:**
```json
{
  "title": "Implement login feature",
  "description": "Implement OAuth2 login with OTDS integration",
  "status": "TODO",
  "dueDate": "2026-05-01"
}
```

**Status values:** `TODO`, `IN_PROGRESS`, `DONE`

---

## Running Tests

```bash
cd backend

# Run all tests
.\gradlew.bat test

# View HTML report
start build/reports/tests/test/index.html
```

**Test coverage:**
- `TaskRepositoryTest` — Repository layer (7 tests)
- `TaskServiceImplTest` — Service layer with Mockito (10 tests)
- `TaskControllerTest` — Controller layer with MockMvc (13 tests)
- `TaskManagerApplicationTest` — Spring context integration test

---

## Features

- **CRUD Operations** — Create, read, update, and delete tasks
- **Status Management** — Change task status via dropdown (TODO / IN_PROGRESS / DONE)
- **Sorting** — Sort tasks by status or due date
- **Search** — Filter tasks by title keyword
- **Form Validation** — Client-side and server-side validation
  - Title: required, max 100 characters
  - Description: optional, max 500 characters
  - Status: required
  - Due Date: optional
- **Error Handling** — Structured error responses with field-level details
- **Overdue Indicator** — Visual warning for past-due tasks
- **Sample Data** — Pre-loaded sample tasks on startup
- **Swagger UI** — Interactive API documentation
- **Responsive Design** — Mobile-friendly layout with TailwindCSS

---

## AI-Assisted Development

This project was developed using **GitHub Copilot** as an agentic AI assistant throughout the complete SDLC:

| Phase              | AI Involvement                                          |
|--------------------|---------------------------------------------------------|
| Architecture       | Planned project structure, tech stack decisions         |
| API Design         | Generated REST endpoint specifications                  |
| Backend Code       | Generated entity, DTO, repository, service, controller  |
| Frontend Code      | Generated React components, hooks, API client           |
| Testing            | Generated JUnit 5 tests (repository, service, controller) |
| Documentation      | Generated README, architecture docs, Postman collection |
| Debugging          | Fixed Java toolchain and Spring Boot 3.5 import issues  |

### Reflections on AI Usage
- **Strengths:** Rapid scaffolding, consistent code patterns, comprehensive test generation
- **Limitations:** Required manual fixes for Spring Boot 3.5 breaking changes (`@MockBean` moved to new package)
- **Best Practice:** Always verify generated code compiles and tests pass before accepting

---

## License

Internal project — awesome Development Team.

