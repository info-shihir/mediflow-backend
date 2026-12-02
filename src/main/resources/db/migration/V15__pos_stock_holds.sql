-- Soft stock holds for multi-customer POS open carts

create table pos_stock_holds (
    id                  bigserial primary key,
    hold_token          uuid         not null,
    batch_id            bigint       not null references batches (id),
    qty                 integer      not null check (qty > 0),
    branch              varchar(100) not null,
    customer_id         bigint       references customers (id),
    expires_at          timestamptz  not null,
    created_by          varchar(100),
    created_date        timestamptz,
    last_modified_by    varchar(100),
    last_modified_date  timestamptz,
    user_company_id     varchar(100),
    user_branch_id      varchar(100),
    user_building_id    varchar(100),
    enabled             boolean default true
);

create index idx_pos_holds_token on pos_stock_holds (hold_token);
create index idx_pos_holds_batch on pos_stock_holds (batch_id);
create index idx_pos_holds_expires on pos_stock_holds (expires_at);
create unique index uk_pos_holds_token_batch on pos_stock_holds (hold_token, batch_id);
