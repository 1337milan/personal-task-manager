package ua.edu.praktika.taskmanager.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import ua.edu.praktika.taskmanager.data.repository.JdbcRoleRepository;
import ua.edu.praktika.taskmanager.data.repository.JdbcUserRepository;
import ua.edu.praktika.taskmanager.data.repository.RepositoryTestSupport;
import ua.edu.praktika.taskmanager.service.SessionManager;
import ua.edu.praktika.taskmanager.service.dto.RegistrationRequestDto;
import ua.edu.praktika.taskmanager.service.validation.AppValidator;

/**
 * Інтеграційні тести сервісу аутентифікації.
 */
class DefaultAuthServiceIntegrationTest extends RepositoryTestSupport {
  private DefaultAuthService authService;

  @BeforeEach
  void setUp() {
    SessionManager.getInstance().clear();
    DataSource dataSource = createDataSource();
    authService =
        new DefaultAuthService(
            new JdbcUserRepository(dataSource),
            new JdbcRoleRepository(dataSource),
            new BCryptPasswordEncoder(),
            new AppValidator());
  }

  @Test
  void shouldLoginWithSeededDemoAccount() {
    var result = authService.login("demo", "demo123");

    assertTrue(result.isSuccess());
    assertEquals("demo", result.getUser().getUsername());
  }

  @Test
  void shouldRegisterNewUser() {
    RegistrationRequestDto request = new RegistrationRequestDto();
    request.setUsername("student");
    request.setDisplayName("Student User");
    request.setEmail("student@local");
    request.setPassword("secret12");
    request.setConfirmPassword("secret12");

    var result = authService.register(request);

    assertTrue(result.isSuccess());
    assertEquals("student", result.getUser().getUsername());
  }
}
