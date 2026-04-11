--liquibase formatted sql
--changeset yourname:etoxto

create table orders (
    id uuid primary key,
    customer_id bigint not null,
    delivery_address varchar(50) not null,
    created_at timestamp
);