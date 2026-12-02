-- Customer master for multi-customer POS checkout

create table customers (
    id                  bigserial primary key,
    customer_code       varchar(32)  not null unique,
    full_name           varchar(150) not null,
    phone               varchar(40),
    email               varchar(150),
    address             varchar(500),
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

create index idx_customers_full_name on customers (full_name);
create index idx_customers_phone on customers (phone);
create index idx_customers_status on customers (status);
create index idx_customers_enabled on customers (enabled);

alter table sales
    add column if not exists customer_id bigint references customers (id);

create index if not exists idx_sales_customer_id on sales (customer_id);

insert into pharmacy_sequences (name, next_value) values ('customer', 1);

insert into permissions (name, description) values
  ('customer:read', 'View customer records'),
  ('customer:create', 'Create customer records'),
  ('customer:update', 'Update customer records');

insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
cross join permissions p
where r.name = 'ADMIN'
  and p.name in ('customer:read', 'customer:create', 'customer:update')
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );

insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
join permissions p on p.name in ('customer:read', 'customer:create', 'customer:update')
where r.name in ('BRANCH_MANAGER', 'PHARMACIST', 'CASHIER')
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );

insert into customers (customer_code, full_name, phone, email, status, notes, created_by, created_date, enabled)
values
  ('CUS-0001', 'Farhana Rahman', '+8801711001001', 'farhana@example.com', 'Active', 'Regular retail customer', 'system', now(), true),
  ('CUS-0002', 'Imran Hossain', '+8801711001002', null, 'Active', null, 'system', now(), true),
  ('CUS-0003', 'Nusrat Jahan', '+8801711001003', 'nusrat@example.com', 'Active', null, 'system', now(), true);

update pharmacy_sequences set next_value = 4 where name = 'customer';
