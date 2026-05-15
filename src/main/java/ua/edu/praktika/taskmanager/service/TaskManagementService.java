package ua.edu.praktika.taskmanager.service;

import java.util.List;
import ua.edu.praktika.taskmanager.service.dto.CategoryDto;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.service.dto.TaskFilterDto;

/**
 * Робота із завданнями, категоріями та мітками.
 */
public interface TaskManagementService {
  List<TaskDto> findTasks(TaskFilterDto filter);

  TaskDto saveTask(TaskDto taskDto);

  void deleteTask(long taskId);

  List<CategoryDto> getCategories();

  CategoryDto saveCategory(CategoryDto categoryDto);

  void deleteCategory(long categoryId);

  List<TagDto> getTags();

  TagDto saveTag(TagDto tagDto);

  void deleteTag(long tagId);
}
