insert into roles (id, name, description, created_at, updated_at) values
    (1, 'ADMIN', 'Адміністратор', current_timestamp, current_timestamp),
    (2, 'USER', 'Користувач', current_timestamp, current_timestamp);

insert into users (id, username, display_name, email, password_hash, active, created_at, updated_at) values
    (1, 'admin', 'Головний адміністратор', 'admin@local', 'admin123', true, current_timestamp, current_timestamp),
    (2, 'demo', 'Демо користувач', 'demo@local', 'demo123', true, current_timestamp, current_timestamp);

insert into user_roles (user_id, role_id, created_at) values
    (1, 1, current_timestamp),
    (1, 2, current_timestamp),
    (2, 2, current_timestamp);

insert into categories (id, user_id, name, color, created_at, updated_at) values
    (1, 2, 'Навчання', '#457B9D', current_timestamp, current_timestamp),
    (2, 2, 'Дім', '#2A9D8F', current_timestamp, current_timestamp),
    (3, 1, 'Робота', '#E76F51', current_timestamp, current_timestamp);

insert into tags (id, user_id, name, created_at, updated_at) values
    (1, 2, 'Терміново', current_timestamp, current_timestamp),
    (2, 2, 'Повторити', current_timestamp, current_timestamp),
    (3, 1, 'Команда', current_timestamp, current_timestamp);

insert into tasks (id, user_id, category_id, title, description, due_date, priority, status, created_at, updated_at) values
    (1, 2, 1, 'Підготувати звіт з практики', 'Зібрати матеріали та оформити практичну частину.', current_timestamp, 'HIGH', 'IN_PROGRESS', current_timestamp, current_timestamp),
    (2, 2, 2, 'Купити продукти', 'Молоко, хліб, фрукти.', current_timestamp, 'MEDIUM', 'PLANNED', current_timestamp, current_timestamp),
    (3, 1, 3, 'Перевірити задачі команди', 'Подивитися стан робочих задач.', current_timestamp, 'HIGH', 'PLANNED', current_timestamp, current_timestamp);

insert into task_tags (task_id, tag_id, created_at) values
    (1, 1, current_timestamp),
    (2, 2, current_timestamp),
    (3, 3, current_timestamp);

alter table roles alter column id restart with 3;
alter table users alter column id restart with 3;
alter table categories alter column id restart with 4;
alter table tags alter column id restart with 4;
alter table tasks alter column id restart with 4;
