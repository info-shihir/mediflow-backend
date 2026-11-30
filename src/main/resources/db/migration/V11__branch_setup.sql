-- Branch Setup (settings): pharmacy outlet master data

create table branches (
    id                  bigserial primary key,
    branch_code         varchar(32)  not null unique,
    name                varchar(150) not null,
    address             varchar(500),
    contact_number      varchar(40),
    email               varchar(150),
    manager_name        varchar(150),
    status              varchar(32)  not null default 'Active',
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

create index idx_branches_name on branches (name);
create index idx_branches_status on branches (status);
create index idx_branches_enabled on branches (enabled);

insert into pharmacy_sequences (name, next_value) values ('branch', 1);

insert into permissions (name, description) values
  ('branch_setting:read', 'View branch setup records'),
  ('branch_setting:create', 'Create branch setup records'),
  ('branch_setting:update', 'Update branch setup records');

insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
cross join permissions p
where r.name = 'ADMIN'
  and p.name in ('branch_setting:read', 'branch_setting:create', 'branch_setting:update')
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );

insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
join permissions p on p.name in (
  'branch_setting:read',
  'branch_setting:create',
  'branch_setting:update'
)
where r.name = 'BRANCH_MANAGER'
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );

insert into branches (branch_code, name, address, contact_number, status, created_by, created_date, enabled)
values
  ('BR-0001', 'Dhanmondi', 'Dhanmondi, Dhaka', '+8801711000001', 'Active', 'system', now(), true),
  ('BR-0002', 'Uttara', 'Uttara, Dhaka', '+8801711000002', 'Active', 'system', now(), true),
  ('BR-0003', 'Mirpur', 'Mirpur, Dhaka', '+8801711000003', 'Active', 'system', now(), true);

update pharmacy_sequences set next_value = 4 where name = 'branch';
