-- Pharmacy operational domain (distinct from security audit_events)

create table batches (
    id            bigint primary key,
    medicine      varchar(200)  not null,
    generic       varchar(200)  not null default '',
    sku           varchar(50)   not null,
    barcode       varchar(50)   not null default '',
    batch_no      varchar(50)   not null,
    branch        varchar(100)  not null,
    expiry        date          not null,
    stock         integer       not null default 0,
    reorder_point integer       not null default 20,
    price         numeric(12,2) not null default 0,
    cost          numeric(12,2) not null default 0,
    category      varchar(100)  not null default 'General',
    supplier      varchar(200)  not null default '',
    emoji         varchar(16)   not null default '💊'
);
create index ix_batches_sku_branch on batches (sku, branch);
create index ix_batches_expiry on batches (expiry);

create table sales (
    id          varchar(20) primary key,
    sale_date   timestamptz   not null default now(),
    customer    varchar(200)  not null,
    payment     varchar(50)   not null,
    subtotal    numeric(14,2) not null,
    discount    numeric(14,2) not null default 0,
    total       numeric(14,2) not null,
    items_json  jsonb         not null
);
create index ix_sales_sale_date on sales (sale_date desc);

create table prescriptions (
    id              varchar(20) primary key,
    patient         varchar(200) not null,
    doctor          varchar(200) not null,
    rx_date         date         not null,
    items_count     integer      not null,
    status          varchar(50)  not null,
    notes           text         not null default '',
    check_identity  boolean      not null default false,
    check_legibility boolean     not null default false,
    check_allergy   boolean      not null default false,
    check_appropriateness boolean not null default false,
    medicines       text         not null default ''
);
create index ix_prescriptions_status on prescriptions (status);

create table purchase_orders (
    id          varchar(20) primary key,
    supplier    varchar(200)  not null,
    branch      varchar(100)  not null,
    items_count integer       not null,
    lines_json  jsonb         not null default '[]',
    total       numeric(14,2) not null,
    status      varchar(50)   not null
);

create table stock_transfers (
    id           varchar(20) primary key,
    medicine     varchar(300) not null,
    from_branch  varchar(100) not null,
    to_branch    varchar(100) not null,
    qty          integer      not null,
    status       varchar(50)  not null,
    batch_id     bigint       not null references batches (id),
    notes        text
);

create table return_records (
    id       varchar(20) primary key,
    sale_ref varchar(50)   not null,
    customer varchar(200)  not null,
    item     varchar(200)  not null,
    amount   numeric(14,2) not null,
    reason   varchar(300)  not null,
    status   varchar(50)   not null,
    notes    text
);

create table ops_audit_log (
    id          bigserial primary key,
    occurred_at timestamptz  not null default now(),
    username    varchar(100) not null,
    role_label  varchar(100) not null,
    event       varchar(100) not null,
    entity      varchar(200) not null,
    details     text         not null
);
create index ix_ops_audit_occurred on ops_audit_log (occurred_at desc);

create table pharmacy_sequences (
    name       varchar(30) primary key,
    next_value bigint not null
);

-- Seed batches (from pharmacy-data INITIAL_BATCHES)
insert into batches (id, medicine, generic, sku, barcode, batch_no, branch, expiry, stock, reorder_point, price, cost, category, supplier, emoji) values
 (1, 'Napa 500mg', 'Paracetamol', 'MED-001', '8901001', 'NP2608', 'Dhanmondi', '2027-08-30', 156, 30, 2.00, 1.35, 'Analgesic', 'MedSupply Ltd.', '💊'),
 (2, 'Azithromycin 500mg', 'Azithromycin', 'MED-002', '8901002', 'AZ2603', 'Dhanmondi', '2027-03-15', 8, 20, 28.00, 20.00, 'Antibiotic', 'Popular Pharma Trading', '💊'),
 (3, 'Seclo 20mg', 'Omeprazole', 'MED-003', '8901003', 'SC2611', 'Dhanmondi', '2027-11-10', 74, 25, 6.00, 4.20, 'Gastrointestinal', 'MedSupply Ltd.', '🧴'),
 (4, 'Vitamin C 500mg', 'Ascorbic acid', 'MED-004', '8901004', 'VC2601', 'Dhanmondi', '2027-01-25', 12, 25, 5.00, 3.20, 'Vitamin', 'HealthCare Distributors', '🍊'),
 (5, 'Napa Extra', 'Paracetamol + Caffeine', 'MED-005', '8901005', 'NE2609', 'Dhanmondi', '2027-09-05', 0, 20, 3.00, 2.00, 'Analgesic', 'MedSupply Ltd.', '💊'),
 (6, 'ORS Sachet', 'Oral rehydration salts', 'MED-006', '8901006', 'OR2602', 'Dhanmondi', '2027-02-28', 92, 30, 8.00, 5.50, 'Rehydration', 'HealthCare Distributors', '🧃'),
 (7, 'Napa 500mg', 'Paracetamol', 'MED-001', '8901001', 'NP2602', 'Dhanmondi', '2026-12-30', 34, 30, 2.00, 1.30, 'Analgesic', 'MedSupply Ltd.', '💊'),
 (8, 'Vitamin C 500mg', 'Ascorbic acid', 'MED-004', '8901004', 'VC2604', 'Uttara', '2028-04-15', 80, 25, 5.00, 3.10, 'Vitamin', 'HealthCare Distributors', '🍊'),
 (9, 'Seclo 20mg', 'Omeprazole', 'MED-003', '8901003', 'SC2606', 'Mirpur', '2027-06-01', 20, 25, 6.00, 4.10, 'Gastrointestinal', 'MedSupply Ltd.', '🧴'),
 (10, 'ORS Sachet', 'Oral rehydration salts', 'MED-006', '8901006', 'OR2608', 'Uttara', '2028-08-10', 44, 30, 8.00, 5.40, 'Rehydration', 'HealthCare Distributors', '🧃'),
 (11, 'Amoxicillin 500mg', 'Amoxicillin Trihydrate', 'MED-007', '8901007', 'AM2611', 'Dhanmondi', '2026-11-12', 45, 15, 14.00, 9.50, 'Antibiotic', 'Beximco Pharma Trading', '💊'),
 (12, 'Ciprofloxacin 500mg', 'Ciprofloxacin', 'MED-008', '8901008', 'CP2612', 'Dhanmondi', '2026-12-05', 26, 12, 22.00, 15.00, 'Antibiotic', 'Square Pharmaceuticals Ltd.', '💊');

insert into prescriptions (id, patient, doctor, rx_date, items_count, status, notes, check_identity, check_legibility, check_allergy, check_appropriateness, medicines) values
 ('RX-2048', 'Farhana Rahman', 'Dr. S. Ahmed', '2026-10-12', 3, 'Pending review', 'Prescription image not independently verified.', false, false, false, false, 'Paracetamol 500mg; Omeprazole 20mg'),
 ('RX-2047', 'Imran Hossain', 'Dr. N. Karim', '2026-10-12', 2, 'Reviewed', 'Clinical verification checks completed by pharmacist.', true, true, true, true, 'ORS Sachet; Vitamin C 500mg'),
 ('RX-2046', 'Nusrat Jahan', 'Dr. T. Islam', '2026-10-11', 4, 'On hold', 'Clarification required with prescriber regarding dosage interval.', true, false, true, false, 'Multiple antibiotics and analgesics');

insert into purchase_orders (id, supplier, branch, items_count, lines_json, total, status) values
 ('PO-1024', 'MedSupply Ltd.', 'Dhanmondi', 24, '[]', 18450, 'Submitted');

insert into stock_transfers (id, medicine, from_branch, to_branch, qty, status, batch_id) values
 ('TR-0051', 'Vitamin C 500mg · VC2604', 'Uttara', 'Mirpur', 10, 'In transit', 8);

insert into return_records (id, sale_ref, customer, item, amount, reason, status) values
 ('RT-0101', 'SL-1081', 'Walk-in customer', 'ORS Sachet', 16, 'Damaged packaging discovered', 'Pending approval');

insert into ops_audit_log (occurred_at, username, role_label, event, entity, details) values
 (now(), 'Alex Smith', 'Administrator', 'Security', 'Session Initialized', 'MediFlow Enterprise Pharmacy operational session started'),
 (now() - interval '5 minutes', 'Samira Ahmed', 'Pharmacist', 'Prescription', 'RX-2047', 'Pharmacist verified clinical checks for Imran Hossain'),
 (now() - interval '15 minutes', 'Rafi Hasan', 'Cashier', 'Sale', 'SL-1086', 'Sale completed ৳ 240.00 via Cash');

insert into pharmacy_sequences (name, next_value) values
 ('sale', 1087),
 ('rx', 2049),
 ('po', 1025),
 ('transfer', 52),
 ('return', 102),
 ('batch', 13);

insert into permissions (name, description) values
  ('batch:read', 'View pharmacy batches'),
  ('batch:create', 'Add pharmacy batches'),
  ('batch:update', 'Update pharmacy batches'),
  ('sale:read', 'View sales records'),
  ('sale:create', 'Complete point-of-sale transactions'),
  ('prescription:read', 'View prescriptions'),
  ('prescription:create', 'Register prescriptions'),
  ('prescription:update', 'Review and dispense prescriptions'),
  ('purchase:read', 'View purchase orders'),
  ('purchase:create', 'Create purchase orders'),
  ('purchase:update', 'Receive purchase orders'),
  ('transfer:read', 'View stock transfers'),
  ('transfer:create', 'Create stock transfers'),
  ('transfer:update', 'Receive stock transfers'),
  ('return:read', 'View return records'),
  ('return:create', 'Submit return requests'),
  ('return:update', 'Approve or reject returns'),
  ('ops_audit:read', 'View operational audit log'),
  ('copilot:use', 'Use pharmacy AI copilot');

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p
  on p.name in (
    'batch:read', 'batch:create', 'batch:update',
    'sale:read', 'sale:create',
    'prescription:read', 'prescription:create', 'prescription:update',
    'purchase:read', 'purchase:create', 'purchase:update',
    'transfer:read', 'transfer:create', 'transfer:update',
    'return:read', 'return:create', 'return:update',
    'ops_audit:read', 'copilot:use'
  )
where r.name = 'ADMIN';

insert into roles (name) values
  ('PHARMACIST'),
  ('CASHIER'),
  ('INVENTORY'),
  ('BRANCH_MANAGER');

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p on p.name in (
  'batch:read', 'sale:read', 'sale:create',
  'prescription:read', 'prescription:create', 'prescription:update',
  'return:read', 'return:create', 'return:update',
  'copilot:use'
) where r.name = 'PHARMACIST';

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p on p.name in (
  'batch:read', 'sale:read', 'sale:create',
  'return:read', 'return:create'
) where r.name = 'CASHIER';

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p on p.name in (
  'batch:read', 'batch:create', 'batch:update',
  'purchase:read', 'purchase:create', 'purchase:update',
  'transfer:read', 'transfer:create', 'transfer:update'
) where r.name = 'INVENTORY';

insert into role_permissions (role_id, permission_id)
select r.id, p.id from roles r join permissions p on p.name in (
  'batch:read', 'batch:create', 'batch:update',
  'sale:read', 'sale:create',
  'purchase:read', 'purchase:create', 'purchase:update',
  'transfer:read', 'transfer:create', 'transfer:update',
  'return:read', 'return:create', 'return:update',
  'ops_audit:read'
) where r.name = 'BRANCH_MANAGER';