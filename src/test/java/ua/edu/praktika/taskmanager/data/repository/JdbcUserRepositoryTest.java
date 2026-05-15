package ua.edu.praktika.taskmanager.data.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.edu.praktika.taskmanager.data.entity.UserEntity;

/**
 * Тести репозиторію користувачів.
 */
class JdbcUserRepositoryTest extends RepositoryTestSupport {
  private JdbcUserRepository userRepository;
  private JdbcRoleRepository roleRepository;

  @BeforeEach
  void setUp() {
    DataSource dataSource = createDataSource();
    userRepository = new JdbcUserRepository(dataSource);
    roleRepository = new JdbcRoleRepository(dataSource);
  }

  @Test
  void shouldFindSeededUserByUsername() {
    var result = userRepository.findByUsername("demo");

    assertTrue(result.isPresent());
    assertEquals("Демо користувач", result.get().getDisplayName());
  }

  @Test
  void shouldSaveUserAndAssignRole() {
    UserEntity entity = new UserEntity();
    entity.setUsername("new_user");
    entity.setDisplayName("Новий користувач");
    entity.setEmail("new@local");
    entity.setPasswordHash("secret123");
    entity.setActive(true);

    UserEntity saved = userRepository.save(entity);
    long roleId = roleRepository.findByName("USER").orElseThrow().getId();
    userRepository.assignRole(saved.getId(), roleId);

    assertTrue(userRepository.findById(saved.getId()).isPresent());
    assertEquals(1, roleRepository.findByUserId(saved.getId()).size());
  }
}
