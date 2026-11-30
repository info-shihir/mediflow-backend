-- Shared auditable columns for pharmacy domain tables

alter table batches
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table sales
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table prescriptions
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table purchase_orders
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table stock_transfers
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table return_records
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table ops_audit_log
    add column if not exists created_by varchar(100),
    add column if not exists created_date timestamptz,
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

alter table orders
    add column if not exists created_by varchar(100),
    add column if not exists last_modified_by varchar(100),
    add column if not exists last_modified_date timestamptz,
    add column if not exists user_company_id varchar(100),
    add column if not exists user_branch_id varchar(100),
    add column if not exists user_building_id varchar(100),
    add column if not exists enabled boolean default true;

update batches set enabled = true where enabled is null;
update sales set enabled = true where enabled is null;
update prescriptions set enabled = true where enabled is null;
update purchase_orders set enabled = true where enabled is null;
update stock_transfers set enabled = true where enabled is null;
update return_records set enabled = true where enabled is null;
update ops_audit_log set enabled = true where enabled is null;
update orders set enabled = true where enabled is null;
