package ua.edu.praktika.taskmanager.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import ua.edu.praktika.taskmanager.service.dto.AuthResultDto;
import ua.edu.praktika.taskmanager.service.dto.CategoryDto;
import ua.edu.praktika.taskmanager.service.dto.RegistrationRequestDto;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.service.dto.TaskFilterDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;

/**
 * Фасад, який дає UI один простий вхід до основних сценаріїв програми.
 */
@Service
public class TaskManagerFacade {
  private final AuthService authService;
  private final TaskManagementService taskManagementService;

  public TaskManagerFacade(AuthService authService, TaskManagementService taskManagementService) {
    this.authService = authService;
    this.taskManagementService = taskManagementService;
  }

  public AuthResultDto login(String username, String password) {
    return authService.login(username, password);
  }

  public AuthResultDto register(RegistrationRequestDto request) {
    return authService.register(request);
  }

  public void logout() {
    authService.logout();
  }

  public Optional<UserDto> getCurrentUser() {
    return authService.getCurrentUser();
  }

  public List<TaskDto> findTasks(TaskFilterDto filter) {
    return taskManagementService.findTasks(filter);
  }

  public TaskDto saveTask(TaskDto taskDto) {
    return taskManagementService.saveTask(taskDto);
  }

  public void deleteTask(long taskId) {
    taskManagementService.deleteTask(taskId);
  }

  public List<CategoryDto> getCategories() {
    return taskManagementService.getCategories();
  }

  public CategoryDto saveCategory(CategoryDto categoryDto) {
    return taskManagementService.saveCategory(categoryDto);
  }

  public void deleteCategory(long categoryId) {
    taskManagementService.deleteCategory(categoryId);
  }

  public List<TagDto> getTags() {
    return taskManagementService.getTags();
  }

  public TagDto saveTag(TagDto tagDto) {
    return taskManagementService.saveTag(tagDto);
  }

  public void deleteTag(long tagId) {
    taskManagementService.deleteTag(tagId);
  }
}
