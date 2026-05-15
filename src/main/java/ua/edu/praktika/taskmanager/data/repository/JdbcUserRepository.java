package ua.edu.praktika.taskmanager.data.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import ua.edu.praktika.taskmanager.data.entity.UserEntity;
import ua.edu.praktika.taskmanager.data.mapper.UserMapper;

/**
 * JDBC-реалізація репозиторію користувачів.
 */
@Repository
public class JdbcUserRepository extends JdbcRepositorySupport implements UserRepository {
  private final UserMapper userMapper = new UserMapper();

  public JdbcUserRepository(DataSource dataSource) {
    super(dataSource);
  }

  @Override
  public Optional<UserEntity> findById(long id) {
    return queryOne("select * from users where id = ?", statement -> statement.setLong(1, id), userMapper);
  }

  @Override
  public Optional<UserEntity> findByUsername(String username) {
    return queryOne(
        "select * from users where lower(username) = lower(?)",
        statement -> statement.setString(1, username),
        userMapper);
  }

  @Override
  public Optional<UserEntity> findByEmail(String email) {
    return queryOne(
        "select * from users where lower(email) = lower(?)",
        statement -> statement.setString(1, email),
        userMapper);
  }

  @Override
  public List<UserEntity> findAll() {
    return query("select * from users order by id", null, userMapper);
  }

  @Override
  public UserEntity save(UserEntity entity) {
    if (entity.getId() == null) {
      long newId =
          insert(
              """
              insert into users (username, display_name, email, password_hash, active, created_at, updated_at)
              values (?, ?, ?, ?, ?, ?, ?)
              """,
              statement -> {
                LocalDateTime now = LocalDateTime.now();
                statement.setString(1, entity.getUsername());
                statement.setString(2, entity.getDisplayName());
                statement.setString(3, entity.getEmail());
                statement.setString(4, entity.getPasswordHash());
                statement.setBoolean(5, entity.isActive());
                statement.setTimestamp(6, Timestamp.valueOf(now));
                statement.setTimestamp(7, Timestamp.valueOf(now));
              });
      return findById(newId).orElseThrow();
    }

    update(
        """
        update users
        set username = ?, display_name = ?, email = ?, password_hash = ?, active = ?, updated_at = ?
        where id = ?
        """,
        statement -> {
          statement.setString(1, entity.getUsername());
          statement.setString(2, entity.getDisplayName());
          statement.setString(3, entity.getEmail());
          statement.setString(4, entity.getPasswordHash());
          statement.setBoolean(5, entity.isActive());
          statement.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
          statement.setLong(7, entity.getId());
        });
    return findById(entity.getId()).orElseThrow();
  }

  @Override
  public void assignRole(long userId, long roleId) {
    update(
        "delete from user_roles where user_id = ? and role_id = ?",
        statement -> {
          statement.setLong(1, userId);
          statement.setLong(2, roleId);
        });
    update(
        "insert into user_roles (user_id, role_id, created_at) values (?, ?, ?)",
        statement -> {
          statement.setLong(1, userId);
          statement.setLong(2, roleId);
          statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
        });
  }
}
