create table if not exists products (
  id uuid primary key,
  sku varchar(64) not null unique,
  name varchar(160) not null,
  description varchar(500) not null,
  price numeric(12, 2) not null,
  inventory_count integer not null,
  active boolean not null,
  created_at timestamp with time zone not null,
  updated_at timestamp with time zone not null
);

create table if not exists customers (
  id uuid primary key,
  email varchar(160) not null unique,
  full_name varchar(160) not null,
  tier varchar(32) not null,
  created_at timestamp with time zone not null,
  updated_at timestamp with time zone not null
);

create table if not exists purchase_orders (
  id uuid primary key,
  order_number varchar(40) not null unique,
  customer_id uuid not null references customers(id),
  status varchar(32) not null,
  total_amount numeric(12, 2) not null,
  notes varchar(500),
  placed_at timestamp with time zone not null
);

create table if not exists purchase_order_items (
  id uuid primary key,
  order_id uuid not null references purchase_orders(id) on delete cascade,
  product_sku varchar(64) not null,
  product_name varchar(160) not null,
  quantity integer not null,
  unit_price numeric(12, 2) not null,
  line_total numeric(12, 2) not null
);

create index if not exists idx_products_active on products(active);
create index if not exists idx_orders_status on purchase_orders(status);
create index if not exists idx_orders_customer_id on purchase_orders(customer_id);
