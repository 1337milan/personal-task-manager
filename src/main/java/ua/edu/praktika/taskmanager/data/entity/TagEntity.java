package ua.edu.praktika.taskmanager.data.entity;

/**
 * Мітка завдання.
 */
public class TagEntity extends BaseEntity {
  private Long userId;
  private String name;

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
