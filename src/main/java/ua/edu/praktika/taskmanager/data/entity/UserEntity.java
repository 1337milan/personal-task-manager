package ua.edu.praktika.taskmanager.data.entity;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Користувач системи.
 */
public class UserEntity extends BaseEntity {
  private String username;
  private String displayName;
  private String email;
  private String passwordHash;
  private boolean active;
  private Set<RoleEntity> roles = new LinkedHashSet<>();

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

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public Set<RoleEntity> getRoles() {
    return roles;
  }

  public void setRoles(Set<RoleEntity> roles) {
    this.roles = roles;
  }
}
