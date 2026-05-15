insert into roles (name, description, created_at, updated_at)
values
    ('ADMIN', 'Адміністратор системи', current_timestamp, current_timestamp),
    ('USER', 'Звичайний користувач системи', current_timestamp, current_timestamp);

insert into users (username, display_name, email, password_hash, active, created_at, updated_at)
values
    ('admin', 'Головний адміністратор', 'admin@local.app', 'admin123', true, current_timestamp, current_timestamp),
    ('demo', 'Демо користувач', 'demo@local.app', 'demo123', true, current_timestamp, current_timestamp);

insert into user_roles (user_id, role_id, created_at)
select u.id, r.id, current_timestamp
from users u
cross join roles r
where (u.username = 'admin' and r.name = 'ADMIN')
   or (u.username = 'admin' and r.name = 'USER')
   or (u.username = 'demo' and r.name = 'USER');

insert into categories (user_id, name, color, created_at, updated_at)
select u.id, 'Навчання', '#457B9D', current_timestamp, current_timestamp from users u where u.username = 'demo'
union all
select u.id, 'Дім', '#2A9D8F', current_timestamp, current_timestamp from users u where u.username = 'demo'
union all
select u.id, 'Робота', '#E76F51', current_timestamp, current_timestamp from users u where u.username = 'admin';

insert into tags (user_id, name, created_at, updated_at)
select u.id, 'Терміново', current_timestamp, current_timestamp from users u where u.username = 'demo'
union all
select u.id, 'Повторити', current_timestamp, current_timestamp from users u where u.username = 'demo'
union all
select u.id, 'Команда', current_timestamp, current_timestamp from users u where u.username = 'admin';

insert into tasks (user_id, category_id, title, description, due_date, priority, status, created_at, updated_at)
select
    u.id,
    c.id,
    'Підготувати звіт з практики',
    'Зібрати матеріали та оформити практичну частину.',
    current_timestamp + interval '3 day',
    'HIGH',
    'IN_PROGRESS',
    current_timestamp,
    current_timestamp
from users u
join categories c on c.user_id = u.id and c.name = 'Навчання'
where u.username = 'demo'
union all
select
    u.id,
    c.id,
    'Купити продукти',
    'Молоко, хліб, фрукти, крупи.',
    current_timestamp + interval '1 day',
    'MEDIUM',
    'PLANNED',
    current_timestamp,
    current_timestamp
from users u
join categories c on c.user_id = u.id and c.name = 'Дім'
where u.username = 'demo'
union all
select
    u.id,
    c.id,
    'Перевірити задачі команди',
    'Подивитися поточний стан робочих задач.',
    current_timestamp + interval '2 day',
    'HIGH',
    'PLANNED',
    current_timestamp,
    current_timestamp
from users u
join categories c on c.user_id = u.id and c.name = 'Робота'
where u.username = 'admin';

insert into task_tags (task_id, tag_id, created_at)
select t.id, tg.id, current_timestamp
from tasks t
join users u on u.id = t.user_id and u.username = 'demo'
join tags tg on tg.user_id = u.id and tg.name = 'Терміново'
where t.title = 'Підготувати звіт з практики'
union all
select t.id, tg.id, current_timestamp
from tasks t
join users u on u.id = t.user_id and u.username = 'demo'
join tags tg on tg.user_id = u.id and tg.name = 'Повторити'
where t.title = 'Купити продукти'
union all
select t.id, tg.id, current_timestamp
from tasks t
join users u on u.id = t.user_id and u.username = 'admin'
join tags tg on tg.user_id = u.id and tg.name = 'Команда'
where t.title = 'Перевірити задачі команди';
