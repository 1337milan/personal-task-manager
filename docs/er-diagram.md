# ER Diagram

```mermaid
erDiagram
    USERS ||--o{ CATEGORIES : owns
    USERS ||--o{ TAGS : owns
    USERS ||--o{ TASKS : creates
    USERS ||--o{ USER_ROLES : receives
    ROLES ||--o{ USER_ROLES : assigned
    CATEGORIES ||--o{ TASKS : groups
    TASKS ||--o{ TASK_TAGS : has
    TAGS ||--o{ TASK_TAGS : marks
```
