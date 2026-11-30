create table employees (
    id                  bigserial primary key,
    employee_code       varchar(32)  not null unique,
    full_name           varchar(150) not null,
    email               varchar(150),
    phone               varchar(40),
    designation         varchar(80)  not null,
    department          varchar(80),
    branch              varchar(100) not null,
    join_date           date,
    status              varchar(32)  not null default 'Active',
    linked_username     varchar(100),
    notes               varchar(500),
    created_by          varchar(100),
    created_date        timestamptz,
    last_modified_by    varchar(100),
    last_modified_date  timestamptz,
    user_company_id     varchar(100),
    user_branch_id      varchar(100),
    user_building_id    varchar(100),
    enabled             boolean default true
);

create index idx_employees_branch on employees (branch);
create index idx_employees_status on employees (status);
create index idx_employees_full_name on employees (full_name);

insert into pharmacy_sequences (name, next_value) values ('employee', 1);

insert into permissions (name, description) values
  ('employee:read', 'View employee records'),
  ('employee:create', 'Create employee records'),
  ('employee:update', 'Update employee records');

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p
  on p.name in ('employee:read', 'employee:create', 'employee:update')
where r.name = 'ADMIN';

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p
  on p.name in ('employee:read', 'employee:create', 'employee:update')
where r.name = 'BRANCH_MANAGER';
