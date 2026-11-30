alter table users
    add column if not exists employee_id bigint references employees (id);

create unique index if not exists ux_users_employee_id
    on users (employee_id)
    where employee_id is not null;
