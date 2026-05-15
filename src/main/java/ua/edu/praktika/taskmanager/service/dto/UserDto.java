package ua.edu.praktika.taskmanager.service.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Дані про користувача без пароля.
 */
public class UserDto {
  private Long id;
  private String username;
  private String displayName;
  private String email;
  private boolean active;
  private List<String> roles = new ArrayList<>();

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getDisplayName() {
    return displayName;
  }

  public void setDisplayName(String displayName) {
    this.displayName = displayName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public List<String> getRoles() {
    return roles;
  }

  public void setRoles(List<String> roles) {
    this.roles = roles;
  }

  public boolean isAdmin() {
    return roles.contains("ADMIN");
  }
}
