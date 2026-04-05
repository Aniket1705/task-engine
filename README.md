# 🚀 Distributed Task Execution Engine (Java Implementation)

## 📌 Overview

This project implements a **Distributed Task Execution Engine** where clients can submit long-running tasks and track their execution in real-time.

## 🧠 Architecture Overview

```
Client → Controller → Service → Queue Manager → Worker Pool → Database
                                          ↓
                                         SSE
                                          ↓
                                       Client UI
```

### Key Components

* **Controller Layer** → Handles REST APIs
* **Service Layer** → Business logic, task lifecycle
* **Queue Manager** → Fair scheduling + priority handling
* **Worker Pool** → Concurrent task execution
* **SSE Service** → Real-time updates to clients
* **Database (H2)** → Task persistence

---

## ⚙️ Features

### ✅ Task API

* Submit task (`type`, `priority`, `payload`)
* Cancel running or queued task
* Query tasks with:

  * status
  * type
  * priority
  * date range
  * pagination
* Real-time updates using **Server-Sent Events (SSE)**

---

### ⚡ Task Execution Engine

* Worker pool using `ExecutorService`
* Configurable concurrency (5 workers)
* Priority-based execution
* Progress updates every few seconds
* Retry mechanism (max 3 retries)
* Dead letter handling for failed tasks

---

### ⚖️ Rate Limiting & Fairness

#### Rate Limiting

* Max **10 tasks per minute per client**

#### Fairness Mechanism (Important)

Each client has its own queue:

```
Map<clientId, PriorityQueue<Task>>
```

Execution strategy:

* Round-robin across clients
* Priority ordering within each client

👉 This ensures:

* No starvation
* Fair distribution of execution

---

## 📡 Real-Time Updates (SSE)

Clients can subscribe to:

```
GET /tasks/stream
```

They receive live updates:

```json
{
  "id": 1,
  "status": "RUNNING",
  "progress": 60
}
```

---

## 🔄 Task Lifecycle

```
QUEUED → RUNNING → COMPLETED
             ↓
          FAILED → RETRY → DEAD
```

---

## ❌ Cancellation Handling

* Tasks can be cancelled anytime
* A concurrent set tracks cancelled task IDs
* Workers check this set during execution

---

## 🔍 Filtering

Dynamic filtering implemented using **JPA Specifications**:

```
/tasks/filter?status=RUNNING&type=REPORT&priority=5
```

---

## 📊 Logging

* Structured logging using SLF4J
* Logs include:

  * Task creation
  * Queue operations
  * Execution progress
  * Retry attempts
  * Failures

Example:

```
INFO  Task 1 created
INFO  Executing task 1
WARN  Retrying task 1 attempt 2
ERROR Task 1 failed after max retries
```

---

## 🗄️ Database Choice

* **H2 in-memory database**

👉 In production:

* Replace with MySQL/PostgreSQL

---

## 🌱 Seed Data

* Automatically generates **50+ tasks**
* Multiple clients
* Different priorities and types

---

## 🐳 Running the Application

### Step 1: Build

```bash
mvn clean package
```

### Step 2: Run

```bash
java -jar target/task-engine-1.0.jar
```

---

## 🔗 API Endpoints

| Method | Endpoint        | Description  |
| ------ | --------------- | ------------ |
| POST   | `/tasks`        | Create task  |
| GET    | `/tasks`        | List tasks   |
| GET    | `/tasks/filter` | Filter tasks |
| DELETE | `/tasks/{id}`   | Cancel task  |
| GET    | `/tasks/stream` | SSE updates  |

---
## 👨‍💻 Author

**Aniket Mall**
