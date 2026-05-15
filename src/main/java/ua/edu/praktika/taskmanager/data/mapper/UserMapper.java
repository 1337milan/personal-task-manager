package ua.edu.praktika.taskmanager.data.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import ua.edu.praktika.taskmanager.data.entity.UserEntity;

/**
 * Мапер користувачів.
 */
public class UserMapper implements RowMapper<UserEntity> {
  @Override
  public UserEntity map(ResultSet resultSet) throws SQLException {
    UserEntity entity = new UserEntity();
    entity.setId(resultSet.getLong("id"));
    entity.setUsername(resultSet.getString("username"));
    entity.setDisplayName(resultSet.getString("display_name"));
    entity.setEmail(resultSet.getString("email"));
    entity.setPasswordHash(resultSet.getString("password_hash"));
    entity.setActive(resultSet.getBoolean("active"));
    entity.setCreatedAt(resultSet.getTimestamp("created_at").toLocalDateTime());
    entity.setUpdatedAt(resultSet.getTimestamp("updated_at").toLocalDateTime());
    return entity;
  }
}
