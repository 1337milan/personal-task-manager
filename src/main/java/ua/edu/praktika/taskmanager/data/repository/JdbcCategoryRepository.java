package ua.edu.praktika.taskmanager.data.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import ua.edu.praktika.taskmanager.data.entity.CategoryEntity;
import ua.edu.praktika.taskmanager.data.mapper.CategoryMapper;

/**
 * JDBC-реалізація репозиторію категорій.
 */
@Repository
public class JdbcCategoryRepository extends JdbcRepositorySupport implements CategoryRepository {
  private final CategoryMapper categoryMapper = new CategoryMapper();

  public JdbcCategoryRepository(DataSource dataSource) {
    super(dataSource);
  }

  @Override
  public Optional<CategoryEntity> findById(long id) {
    return queryOne(
        "select * from categories where id = ?", statement -> statement.setLong(1, id), categoryMapper);
  }

  @Override
  public List<CategoryEntity> findByUserId(long userId) {
    return query(
        "select * from categories where user_id = ? order by name",
        statement -> statement.setLong(1, userId),
        categoryMapper);
  }

  @Override
  public CategoryEntity save(CategoryEntity entity) {
    if (entity.getId() == null) {
      long newId =
          insert(
              """
              insert into categories (user_id, name, color, created_at, updated_at)
              values (?, ?, ?, ?, ?)
              """,
              statement -> {
                LocalDateTime now = LocalDateTime.now();
                statement.setLong(1, entity.getUserId());
                statement.setString(2, entity.getName());
                statement.setString(3, entity.getColor());
                statement.setTimestamp(4, Timestamp.valueOf(now));
                statement.setTimestamp(5, Timestamp.valueOf(now));
              });
      return findById(newId).orElseThrow();
    }

    update(
        """
        update categories
        set name = ?, color = ?, updated_at = ?
        where id = ? and user_id = ?
        """,
        statement -> {
          statement.setString(1, entity.getName());
          statement.setString(2, entity.getColor());
          statement.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
          statement.setLong(4, entity.getId());
          statement.setLong(5, entity.getUserId());
        });
    return findById(entity.getId()).orElseThrow();
  }

  @Override
  public void deleteById(long id, long userId) {
    update("delete from categories where id = ? and user_id = ?", statement -> {
      statement.setLong(1, id);
      statement.setLong(2, userId);
    });
  }
}
