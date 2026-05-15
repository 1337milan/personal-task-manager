# Personal Task Manager

Навчальний настільний застосунок на `Java 21 + JavaFX + PostgreSQL`.

Що є в проєкті:

- тришарова архітектура: `data`, `service`, `ui`
- патерни `Repository`, `Data Mapper`, `Lazy Initialization`, `DI`, `IoC`, `DTO`, `Singleton`, `Facade`, `MVVM`
- реєстрація, вхід, ролі користувачів
- CRUD для завдань, категорій і тегів
- пошук і фільтрація
- асинхронні операції через `javafx.concurrent.Task`
- SQL-скрипти для створення та наповнення БД
- тести для репозиторіїв і бізнес-логіки

Демо-користувачі після першого запуску:

- `admin / admin123`
- `demo / demo123`

Основні папки:

- `src/main/java` - код програми
- `src/main/resources/db` - SQL-скрипти
- `src/main/resources/fxml` - опис вікон
- `src/main/resources/css` - стилі
- `src/test` - тести
- `docs` - допоміжні схеми та нотатки

Запуск у IntelliJ IDEA:

1. Відкрити цю папку як Maven-проєкт.
2. Вказати JDK `21`.
3. Налаштувати доступ до PostgreSQL у файлі `src/main/resources/app.properties`.
4. Запустити клас `ua.edu.praktika.taskmanager.App`.

Запуск через Maven:

```powershell
$env:JAVA_HOME='C:\Users\milan\.jdks\ms-21.0.10'
D:\jet\IntelliJ IDEA Community Edition 2025.2.2\plugins\maven\lib\maven3\bin\mvn.cmd clean test
D:\jet\IntelliJ IDEA Community Edition 2025.2.2\plugins\maven\lib\maven3\bin\mvn.cmd javafx:run
```
