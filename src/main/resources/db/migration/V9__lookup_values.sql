-- Lookup reference values mapped to backend LookupType enum (STRING)

create table lookup_values (
    id                  bigserial primary key,
    lookup_type         varchar(40)  not null,
    value               varchar(150) not null,
    sort_order          integer      not null default 1,
    created_by          varchar(100),
    created_date        timestamptz,
    last_modified_by    varchar(100),
    last_modified_date  timestamptz,
    user_company_id     varchar(100),
    user_branch_id      varchar(100),
    user_building_id    varchar(100),
    enabled             boolean default true,
    constraint uk_lookup_values_type_value unique (lookup_type, value)
);

create index idx_lookup_values_type on lookup_values (lookup_type);
create index idx_lookup_values_enabled on lookup_values (enabled);

-- Seed defaults aligned with previous frontend in-memory lists
insert into lookup_values (lookup_type, value, sort_order, created_by, created_date, enabled) values
  ('BRANCHES', 'Dhanmondi', 1, 'system', now(), true),
  ('BRANCHES', 'Uttara', 2, 'system', now(), true),
  ('BRANCHES', 'Mirpur', 3, 'system', now(), true),
  ('CATEGORIES', 'Analgesic', 1, 'system', now(), true),
  ('CATEGORIES', 'Antibiotic', 2, 'system', now(), true),
  ('CATEGORIES', 'Gastrointestinal', 3, 'system', now(), true),
  ('CATEGORIES', 'Vitamin', 4, 'system', now(), true),
  ('CATEGORIES', 'Rehydration', 5, 'system', now(), true),
  ('CATEGORIES', 'General', 6, 'system', now(), true),
  ('SUPPLIERS', 'MedSupply Ltd.', 1, 'system', now(), true),
  ('SUPPLIERS', 'Popular Pharma Trading', 2, 'system', now(), true),
  ('SUPPLIERS', 'HealthCare Distributors', 3, 'system', now(), true),
  ('SUPPLIERS', 'Square Pharmaceuticals', 4, 'system', now(), true),
  ('SUPPLIERS', 'Beximco Pharma Trading', 5, 'system', now(), true),
  ('PAYMENT_METHODS', 'Cash', 1, 'system', now(), true),
  ('PAYMENT_METHODS', 'Card', 2, 'system', now(), true),
  ('PAYMENT_METHODS', 'bKash', 3, 'system', now(), true),
  ('PAYMENT_METHODS', 'Nagad', 4, 'system', now(), true),
  ('PAYMENT_METHODS', 'Bank Transfer', 5, 'system', now(), true);

-- Branch managers may update lookups (create/remove values)
insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
join permissions p on p.name = 'lookup_setting:update'
where r.name = 'BRANCH_MANAGER'
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );
