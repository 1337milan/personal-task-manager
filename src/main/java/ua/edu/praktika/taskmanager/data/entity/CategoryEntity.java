package ua.edu.praktika.taskmanager.data.entity;

/**
 * Категорія завдань.
 */
public class CategoryEntity extends BaseEntity {
  private Long userId;
  private String name;
  private String color;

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

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }
}
