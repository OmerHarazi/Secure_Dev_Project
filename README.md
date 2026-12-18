# BusyBee - Tasks Management Service (Backend)

**BusyBee** is a **Spring Boot** web service for managing tasks and comments, built with a strong focus on **Secure Coding** principles.

## Architecture & Project Structure

The project is organized into three main packages:

* **`controllers`**:
  * `TasksController`: Exposes the REST API endpoints for managing tasks.
  * `TaskOut` / `TaskCommentOut`: Data Transfer Objects (DTOs) implemented as Java `record`s for safely returning data to the client.
* **`safety`**:
  * Input validation and Value Object classes that ensure user input adheres to strict security rules before reaching the business logic:
    * `TaskName`
    * `TaskDescription`
    * `Name` (extends `BoundedWord` from **OWASP SafeTypes**)
* **`storage`**:
  * `TasksStorage`: Service responsible for managing and storing tasks (currently in-memory).
  * `Task`: The task domain model (intended to be immutable).

## REST API Endpoints

The server exposes the following endpoints (note: `@CrossOrigin(origins = "null")` is currently configured for local development):

### 1. Get All Tasks
* **Endpoint:** `GET /tasks`
* **Description:** Returns a list of all existing tasks in the system, including their nested comments.
* **Response (JSON):**
  ```json
  [
    {
      "taskid": "UUID",
      "name": "Task name",
      "desc": "Task description",
      "dueDate": "YYYY-MM-DD (optional)",
      "dueTime": "HH:mm:ss (optional)",
      "createdBy": "Creator name",
      "responsibilityOf": ["User 1", "User 2"],
      "creationDatetime": "YYYY-MM-DDTHH:mm:ss",
      "done": false,
      "comments": [
        {
          "commentid": "UUID",
          "text": "Comment text",
          "image": "URL/path (optional)",
          "attachment": "URL/path (optional)",
          "indent": 0,
          "createdBy": "Creator name",
          "createdOn": "YYYY-MM-DDTHH:mm:ss"
        }
      ]
    }
  ]
  ```

### 2. Create a New Task
* **Endpoint:** `POST /create`
* **Description:** Creates a new task after performing full validation on all fields.
* **Request Body (JSON):**
  ```json
  {
    "name": "Task name",
    "desc": "Task description",
    "dueDate": "YYYY-MM-DD (or null)",
    "dueTime": "HH:mm:ss (or null)",
    "responsibilityOf": ["User 1", "User 2"]
  }
  ```
* **Validation Rules:**
  * `name`, `desc`, and `responsibilityOf` are required.
  * `responsibilityOf` must contain at least 1 user, up to a maximum of **20 users**, with no `null` values.
  * A `dueTime` cannot be provided without a `dueDate`.
* **Response (JSON):**
  ```json
  {
    "taskid": "UUID"
  }
  ```

### 3. Mark Task as Done
* **Endpoint:** `POST /done`
* **Description:** Marks an existing task as `done: true`.
* **Request Body (JSON):**
  ```json
  {
    "taskid": "UUID"
  }
  ```
* **Response (JSON):**
  ```json
  {
    "success": true
  }
  ```

## Security & Input Validation

The service uses dedicated classes (`safety` package) to prevent injection attacks and invalid data:

| Field | Class | Min Length | Max Length | Allowed Characters / Notes |
| :--- | :--- | :---: | :---: | :--- |
| **Task Name** | `TaskName` | 1 | 50 | Letters, numbers, spaces, and basic punctuation (`.,!?:;'()-_/&#`) |
| **Task Description** | `TaskDescription` | 1 | 500 | Letters, numbers, whitespace, and extended punctuation (`.,!?:;'"()-_/&#%+*=`) |
| **Responsible User** | `Name` | 1 | 20 | Extends `BoundedWord` from OWASP SafeTypes |

## Known Gaps & TODOs

Based on the code comments and current implementation, the following items require completion or security improvements:

1. **File Persistence (`TasksStorage`):**
   * `loadTasks()` and `saveTasks()` are not yet implemented. The system currently initializes with hardcoded data (`InitialDataGenerator`) on every startup and does not persist changes across restarts.
2. **Immutability of `Task`:**
   * The `Task` class is intended to be immutable following Oracle Secure Coding guidelines, but `addComment` and `removeComment` currently mutate the internal `m_comments` list.
   * The `m_responsibilityOf` array is returned directly by its getter and stored without a defensive copy in the constructor—this should be addressed to prevent external mutation.
   * `Task.asDone(Task)` creates a new task instance without copying over the existing `m_comments`.
3. **Hardcoded Creator:**
   * In `TasksStorage.add(...)`, the creator name is hardcoded as `"Yariv"`. This should be replaced with the authenticated user once authentication is implemented.
4. **Error Handling in `TasksController`:**
   * In `markTaskDone`, an `IOException` triggers `e.printStackTrace()`. Logging should rely exclusively on `LOGGER`.
   * Ensure `markTaskDone` handles non-existent `taskid` values gracefully (currently throws `TaskNotFoundException`).
