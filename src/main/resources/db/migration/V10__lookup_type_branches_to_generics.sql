-- LookupType.BRANCHES was renamed to GENERICS in code; align persisted rows.

delete from lookup_values where lookup_type = 'BRANCHES';

insert into lookup_values (lookup_type, value, sort_order, created_by, created_date, enabled)
select v.lookup_type, v.value, v.sort_order, 'system', now(), true
from (values
  ('GENERICS', 'Paracetamol', 1),
  ('GENERICS', 'Amoxicillin', 2),
  ('GENERICS', 'Omeprazole', 3),
  ('GENERICS', 'Metformin', 4),
  ('GENERICS', 'Ibuprofen', 5)
) as v(lookup_type, value, sort_order)
where not exists (
  select 1 from lookup_values lv
  where lv.lookup_type = v.lookup_type and lower(lv.value) = lower(v.value)
);
