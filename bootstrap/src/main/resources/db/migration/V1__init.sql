create table orders (
  id uuid primary key,
  customer_id varchar(128) not null,
  currency varchar(16) not null,
  total_amount numeric(19,2) not null,
  created_at timestamptz not null
);

create table order_items (
  order_id uuid not null references orders(id) on delete cascade,
  sku varchar(128) not null,
  quantity int not null,
  primary key (order_id, sku)
);

create table outbox (
  id uuid primary key,
  aggregate_type varchar(64) not null,
  aggregate_id uuid not null,
  event_type varchar(128) not null,
  payload jsonb not null,
  created_at timestamptz not null,
  published_at timestamptz null,
  publish_attempts int not null default 0,
  last_error text null
);

create index outbox_unpublished_idx on outbox (published_at) where published_at is null;
