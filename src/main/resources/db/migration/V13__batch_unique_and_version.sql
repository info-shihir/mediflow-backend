-- Unique identity for a physical lot at a branch (prevents transfer lookup NonUniqueResultException)
create unique index if not exists uk_batches_sku_batch_branch on batches (sku, batch_no, branch);

-- Optimistic locking for concurrent stock updates / transfer receives
alter table batches add column if not exists version bigint not null default 0;
alter table stock_transfers add column if not exists version bigint not null default 0;
