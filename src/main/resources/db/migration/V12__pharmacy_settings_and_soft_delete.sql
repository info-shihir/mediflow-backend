-- Pharmacy workspace settings (singleton) + soft-delete support notes

create table pharmacy_settings (
    id                  bigserial primary key,
    name                varchar(150) not null,
    phone               varchar(40),
    address             varchar(500),
    currency            varchar(40)  not null default 'BDT (৳)',
    low_stock_alerts    boolean      not null default true,
    expiry_alerts       boolean      not null default true,
    rx_verification_required boolean not null default true,
    created_by          varchar(100),
    created_date        timestamptz,
    last_modified_by    varchar(100),
    last_modified_date  timestamptz,
    user_company_id     varchar(100),
    user_branch_id      varchar(100),
    user_building_id    varchar(100),
    enabled             boolean default true
);

insert into pharmacy_settings (
    name, phone, address, currency,
    low_stock_alerts, expiry_alerts, rx_verification_required,
    created_by, created_date, enabled
) values (
    'MediFlow Pharmacy',
    '+880 1XXX-XXXXXX',
    'Dhanmondi, Dhaka, Bangladesh',
    'BDT (৳)',
    true, true, true,
    'system', now(), true
);
