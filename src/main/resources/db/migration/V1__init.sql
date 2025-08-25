-- Flyway V1
create table if not exists clientes (
  id varchar(64) primary key,
  activo boolean not null default true
);

create table if not exists zonas (
  id varchar(64) primary key,
  soporte_refrigeracion boolean not null default false
);

create table if not exists pedidos (
  id uuid primary key,
  numero_pedido varchar(64) not null unique,
  cliente_id varchar(64) not null,
  zona_id varchar(64) not null,
  fecha_entrega date not null,
  estado varchar(16) not null check (estado in ('PENDIENTE','CONFIRMADO','ENTREGADO')),
  requiere_refrigeracion boolean not null,
  created_at timestamp not null default now(),
  updated_at timestamp not null default now()
);

create index if not exists idx_pedidos_estado_fecha on pedidos (estado, fecha_entrega);

create table if not exists cargas_idempotencia (
  id uuid primary key,
  idempotency_key varchar(128) not null,
  archivo_hash varchar(128) not null,
  created_at timestamp not null default now(),
  constraint uk_idem_key_hash unique (idempotency_key, archivo_hash)
);
