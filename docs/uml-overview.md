# UML Overview

```mermaid
classDiagram
    class App
    class AppConfig
    class NavigationManager
    class TaskManagerFacade
    class AuthService
    class TaskService
    class UserRepository
    class TaskRepository
    class LoginViewModel
    class DashboardViewModel

    App --> NavigationManager
    App --> AppConfig
    NavigationManager --> LoginViewModel
    NavigationManager --> DashboardViewModel
    TaskManagerFacade --> AuthService
    TaskManagerFacade --> TaskService
    AuthService --> UserRepository
    TaskService --> TaskRepository
```
