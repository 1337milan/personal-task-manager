package ua.edu.praktika.taskmanager.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import ua.edu.praktika.taskmanager.data.entity.CategoryEntity;
import ua.edu.praktika.taskmanager.data.entity.TagEntity;
import ua.edu.praktika.taskmanager.data.entity.TaskEntity;
import ua.edu.praktika.taskmanager.data.repository.CategoryRepository;
import ua.edu.praktika.taskmanager.data.repository.TagRepository;
import ua.edu.praktika.taskmanager.data.repository.TaskRepository;
import ua.edu.praktika.taskmanager.data.repository.TaskSearchCriteria;
import ua.edu.praktika.taskmanager.service.SessionManager;
import ua.edu.praktika.taskmanager.service.TaskManagementService;
import ua.edu.praktika.taskmanager.service.dto.CategoryDto;
import ua.edu.praktika.taskmanager.service.dto.TagDto;
import ua.edu.praktika.taskmanager.service.dto.TaskDto;
import ua.edu.praktika.taskmanager.service.dto.TaskFilterDto;
import ua.edu.praktika.taskmanager.service.dto.UserDto;
import ua.edu.praktika.taskmanager.service.exception.BusinessException;
import ua.edu.praktika.taskmanager.service.validation.AppValidator;

/**
 * Бізнес-логіка для основного екрана програми.
 */
@Service
public class DefaultTaskManagementService implements TaskManagementService {
  private final TaskRepository taskRepository;
  private final CategoryRepository categoryRepository;
  private final TagRepository tagRepository;
  private final AppValidator validator;
  private final SessionManager sessionManager = SessionManager.getInstance();

  public DefaultTaskManagementService(
      TaskRepository taskRepository,
      CategoryRepository categoryRepository,
      TagRepository tagRepository,
      AppValidator validator) {
    this.taskRepository = taskRepository;
    this.categoryRepository = categoryRepository;
    this.tagRepository = tagRepository;
    this.validator = validator;
  }

  @Override
  public List<TaskDto> findTasks(TaskFilterDto filter) {
    UserDto user = requireCurrentUser();
    TaskSearchCriteria criteria = new TaskSearchCriteria();
    criteria.setSearchText(filter.getSearchText());
    criteria.setCategoryId(filter.getCategoryId());
    criteria.setPriority(filter.getPriority());
    criteria.setStatus(filter.getStatus());
    criteria.setShowAllTasks(filter.isShowAllTasks());

    Map<Long, CategoryEntity> categories =
        categoryRepository.findByUserId(user.getId()).stream()
            .collect(Collectors.toMap(CategoryEntity::getId, Function.identity()));

    return taskRepository.findByCriteria(user.getId(), user.isAdmin(), criteria).stream()
        .map(task -> toDto(task, categories))
        .toList();
  }

  @Override
  public TaskDto saveTask(TaskDto taskDto) {
    UserDto user = requireCurrentUser();
    validator.requireText(taskDto.getTitle(), "Назва завдання");
    validator.requireDateNotTooOld(taskDto.getDueDate(), "Кінцева дата");
    validator.requireCollection(taskDto.getTagIds(), "Теги");

    TaskEntity entity = new TaskEntity();
    entity.setId(taskDto.getId());
    entity.setUserId(user.getId());
    entity.setCategoryId(taskDto.getCategoryId());
    entity.setTitle(taskDto.getTitle().trim());
    entity.setDescription(Objects.requireNonNullElse(taskDto.getDescription(), "").trim());
    entity.setDueDate(taskDto.getDueDate());
    entity.setPriority(taskDto.getPriority());
    entity.setStatus(taskDto.getStatus());

    TaskEntity savedTask = taskRepository.save(entity);
    tagRepository.replaceTaskTags(savedTask.getId(), taskDto.getTagIds());
    return toDto(savedTask, categoryMap(user.getId()));
  }

  @Override
  public void deleteTask(long taskId) {
    UserDto user = requireCurrentUser();
    taskRepository.deleteById(taskId, user.getId(), user.isAdmin());
  }

  @Override
  public List<CategoryDto> getCategories() {
    UserDto user = requireCurrentUser();
    return categoryRepository.findByUserId(user.getId()).stream().map(this::toDto).toList();
  }

  @Override
  public CategoryDto saveCategory(CategoryDto categoryDto) {
    UserDto user = requireCurrentUser();
    validator.requireText(categoryDto.getName(), "Назва категорії");

    CategoryEntity entity = new CategoryEntity();
    entity.setId(categoryDto.getId());
    entity.setUserId(user.getId());
    entity.setName(categoryDto.getName().trim());
    entity.setColor(
        categoryDto.getColor() == null || categoryDto.getColor().isBlank()
            ? "#4F8A8B"
            : categoryDto.getColor().trim());
    return toDto(categoryRepository.save(entity));
  }

  @Override
  public void deleteCategory(long categoryId) {
    UserDto user = requireCurrentUser();
    categoryRepository.deleteById(categoryId, user.getId());
  }

  @Override
  public List<TagDto> getTags() {
    UserDto user = requireCurrentUser();
    return tagRepository.findByUserId(user.getId()).stream().map(this::toDto).toList();
  }

  @Override
  public TagDto saveTag(TagDto tagDto) {
    UserDto user = requireCurrentUser();
    validator.requireText(tagDto.getName(), "Назва мітки");

    TagEntity entity = new TagEntity();
    entity.setId(tagDto.getId());
    entity.setUserId(user.getId());
    entity.setName(tagDto.getName().trim());
    return toDto(tagRepository.save(entity));
  }

  @Override
  public void deleteTag(long tagId) {
    UserDto user = requireCurrentUser();
    tagRepository.deleteById(tagId, user.getId());
  }

  private UserDto requireCurrentUser() {
    return sessionManager
        .getCurrentUser()
        .orElseThrow(() -> new BusinessException("Спочатку потрібно увійти в систему."));
  }

  private Map<Long, CategoryEntity> categoryMap(long userId) {
    return categoryRepository.findByUserId(userId).stream()
        .collect(Collectors.toMap(CategoryEntity::getId, Function.identity()));
  }

  private TaskDto toDto(TaskEntity entity, Map<Long, CategoryEntity> categories) {
    TaskDto dto = new TaskDto();
    dto.setId(entity.getId());
    dto.setTitle(entity.getTitle());
    dto.setDescription(entity.getDescription());
    dto.setDueDate(entity.getDueDate());
    dto.setPriority(entity.getPriority());
    dto.setStatus(entity.getStatus());
    dto.setCategoryId(entity.getCategoryId());

    if (entity.getCategoryId() != null && categories.containsKey(entity.getCategoryId())) {
      dto.setCategoryName(categories.get(entity.getCategoryId()).getName());
    } else if (entity.getCategoryId() != null) {
      categoryRepository.findById(entity.getCategoryId()).ifPresent(category -> dto.setCategoryName(category.getName()));
    }

    List<TagEntity> tags = tagRepository.findByTaskId(entity.getId());
    dto.setTagIds(tags.stream().map(TagEntity::getId).toList());
    dto.setTagNames(tags.stream().map(TagEntity::getName).toList());
    return dto;
  }

  private CategoryDto toDto(CategoryEntity entity) {
    CategoryDto dto = new CategoryDto();
    dto.setId(entity.getId());
    dto.setName(entity.getName());
    dto.setColor(entity.getColor());
    return dto;
  }

  private TagDto toDto(TagEntity entity) {
    TagDto dto = new TagDto();
    dto.setId(entity.getId());
    dto.setName(entity.getName());
    return dto;
  }
}
