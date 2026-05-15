package ua.edu.praktika.taskmanager.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;
import ua.edu.praktika.taskmanager.data.repository.JdbcCategoryRepository;
import ua.edu.praktika.taskmanager.data.repository.JdbcTagRepository;
import ua.edu.praktika.taskmanager.data.repository.JdbcTaskRepository;
import ua.edu.praktika.taskmanager.data.repository.RepositoryTestSupport;
import ua.edu.praktika.taskmanager.service.SessionManager;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.service.dto.TaskFilterDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;
import ua.edu.praktika.taskmanager.service.validation.AppValidator;

/**
 * Інтеграційні тести сервісу керування завданнями.
 */
class DefaultTaskManagementServiceIntegrationTest extends RepositoryTestSupport {
  private DefaultTaskManagementService taskManagementService;

  @BeforeEach
  void setUp() {
    DataSource dataSource = createDataSource();
    taskManagementService =
        new DefaultTaskManagementService(
            new JdbcTaskRepository(dataSource),
            new JdbcCategoryRepository(dataSource),
            new JdbcTagRepository(dataSource),
            new AppValidator());

    UserDto user = new UserDto();
    user.setId(2L);
    user.setUsername("demo");
    user.setDisplayName("Демо користувач");
    user.setRoles(List.of("USER"));
    SessionManager.getInstance().setCurrentUser(user);
  }

  @Test
  void shouldFindExistingTasks() {
    var tasks = taskManagementService.findTasks(new TaskFilterDto());

    assertFalse(tasks.isEmpty());
  }

  @Test
  void shouldSaveNewTaskForCurrentUser() {
    List<TagDto> tags = taskManagementService.getTags();

    TaskDto dto = new TaskDto();
    dto.setTitle("Перевірити тестовий сценарій");
    dto.setDescription("Опис нового завдання");
    dto.setDueDate(LocalDate.now().plusDays(2));
    dto.setPriority(TaskPriority.MEDIUM);
    dto.setStatus(TaskStatus.PLANNED);
    dto.setCategoryId(taskManagementService.getCategories().getFirst().getId());
    dto.setTagIds(List.of(tags.getFirst().getId()));

    taskManagementService.saveTask(dto);

    assertTrue(
        taskManagementService.findTasks(new TaskFilterDto()).stream()
            .anyMatch(task -> task.getTitle().equals("Перевірити тестовий сценарій")));
  }
}
