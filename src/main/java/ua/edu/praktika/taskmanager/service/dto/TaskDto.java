package ua.edu.praktika.taskmanager.service.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;

/**
 * Дані завдання для бізнес-шару та UI.
 */
public class TaskDto {
  private Long id;
  private String title;
  private String description;
  private LocalDate dueDate;
  private TaskPriority priority = TaskPriority.MEDIUM;
  private TaskStatus status = TaskStatus.PLANNED;
  private Long categoryId;
  private String categoryName;
  private List<Long> tagIds = new ArrayList<>();
  private List<String> tagNames = new ArrayList<>();

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public void setDueDate(LocalDate dueDate) {
    this.dueDate = dueDate;
  }

  public TaskPriority getPriority() {
    return priority;
  }

  public void setPriority(TaskPriority priority) {
    this.priority = priority;
  }

  public TaskStatus getStatus() {
    return status;
  }

  public void setStatus(TaskStatus status) {
    this.status = status;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public String getCategoryName() {
    return categoryName;
  }

  public void setCategoryName(String categoryName) {
    this.categoryName = categoryName;
  }

  public List<Long> getTagIds() {
    return tagIds;
  }

  public void setTagIds(List<Long> tagIds) {
    this.tagIds = tagIds;
  }

  public List<String> getTagNames() {
    return tagNames;
  }

  public void setTagNames(List<String> tagNames) {
    this.tagNames = tagNames;
  }
}
