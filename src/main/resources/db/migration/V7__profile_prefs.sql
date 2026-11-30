alter table users add column if not exists pin varchar(4);
alter table users add column if not exists two_factor_enabled boolean not null default false;
alter table users add column if not exists avatar_bg varchar(20);
alter table users add column if not exists shift varchar(120);
