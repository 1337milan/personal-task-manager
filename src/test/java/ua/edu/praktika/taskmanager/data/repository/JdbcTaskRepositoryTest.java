package ua.edu.praktika.taskmanager.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.praktika.taskmanager.data.entity.TaskEntity;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;

/**
 * Тести репозиторію завдань.
 */
class JdbcTaskRepositoryTest extends RepositoryTestSupport {
  private JdbcTaskRepository taskRepository;

  @BeforeEach
  void setUp() {
    DataSource dataSource = createDataSource();
    taskRepository = new JdbcTaskRepository(dataSource);
  }

  @Test
  void shouldReturnTasksForRegularUser() {
    TaskSearchCriteria criteria = new TaskSearchCriteria();

    var result = taskRepository.findByCriteria(2L, false, criteria);

    assertEquals(2, result.size());
  }

  @Test
  void shouldSaveTask() {
    TaskEntity entity = new TaskEntity();
    entity.setUserId(2L);
    entity.setCategoryId(1L);
    entity.setTitle("Нове тестове завдання");
    entity.setDescription("Опис");
    entity.setDueDate(LocalDate.now().plusDays(5));
    entity.setPriority(TaskPriority.HIGH);
    entity.setStatus(TaskStatus.PLANNED);

    TaskEntity saved = taskRepository.save(entity);

    assertTrue(saved.getId() > 0);
    assertEquals("Нове тестове завдання", taskRepository.findById(saved.getId()).orElseThrow().getTitle());
  }
}
