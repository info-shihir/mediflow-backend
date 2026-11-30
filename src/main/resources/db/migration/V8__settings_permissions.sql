-- Settings menu permissions: Pharmacy Setting + Lookup Setting

insert into permissions (name, description) values
  ('pharmacy_setting:read', 'View pharmacy workspace settings'),
  ('pharmacy_setting:update', 'Update pharmacy workspace settings'),
  ('lookup_setting:read', 'View lookup / reference data settings'),
  ('lookup_setting:update', 'Create and update lookup / reference data');

-- ADMIN receives every new settings permission
insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
cross join permissions p
where r.name = 'ADMIN'
  and p.name in (
    'pharmacy_setting:read',
    'pharmacy_setting:update',
    'lookup_setting:read',
    'lookup_setting:update'
  )
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );

-- Branch managers can view/update pharmacy settings and view lookups
insert into role_permissions (role_id, permission_id)
select r.id, p.id
from roles r
join permissions p on p.name in (
  'pharmacy_setting:read',
  'pharmacy_setting:update',
  'lookup_setting:read'
)
where r.name = 'BRANCH_MANAGER'
  and not exists (
    select 1 from role_permissions rp
    where rp.role_id = r.id and rp.permission_id = p.id
  );
