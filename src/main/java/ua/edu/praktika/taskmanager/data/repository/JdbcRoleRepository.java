package ua.edu.praktika.taskmanager.data.repository;

import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;
import ua.edu.praktika.taskmanager.data.entity.RoleEntity;
import ua.edu.praktika.taskmanager.data.mapper.RoleMapper;

/**
 * JDBC-реалізація репозиторію ролей.
 */
@Repository
public class JdbcRoleRepository extends JdbcRepositorySupport implements RoleRepository {
  private final RoleMapper roleMapper = new RoleMapper();

  public JdbcRoleRepository(DataSource dataSource) {
    super(dataSource);
  }

  @Override
  public Optional<RoleEntity> findByName(String name) {
    return queryOne("select * from roles where name = ?", statement -> statement.setString(1, name), roleMapper);
  }

  @Override
  public List<RoleEntity> findAll() {
    return query("select * from roles order by id", null, roleMapper);
  }

  @Override
  public List<RoleEntity> findByUserId(long userId) {
    return query(
        """
        select r.*
        from roles r
        inner join user_roles ur on ur.role_id = r.id
        where ur.user_id = ?
        order by r.id
        """,
        statement -> statement.setLong(1, userId),
        roleMapper);
  }
}
