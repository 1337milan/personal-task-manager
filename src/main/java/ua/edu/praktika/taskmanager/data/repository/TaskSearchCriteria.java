package ua.edu.praktika.taskmanager.data.repository;

import ua.edu.praktika.taskmanager.data.entity.TaskPriority;
import ua.edu.praktika.taskmanager.data.entity.TaskStatus;

/**
 * Набір фільтрів для пошуку завдань.
 */
public class TaskSearchCriteria {
  private String searchText;
  private Long categoryId;
  private TaskPriority priority;
  private TaskStatus status;
  private boolean showAllTasks;

  public String getSearchText() {
    return searchText;
  }

  public void setSearchText(String searchText) {
    this.searchText = searchText;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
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

  public boolean isShowAllTasks() {
    return showAllTasks;
  }

  public void setShowAllTasks(boolean showAllTasks) {
    this.showAllTasks = showAllTasks;
  }
}
