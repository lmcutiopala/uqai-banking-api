insert into customers (id, name, document_id, created_at) values
    (1, 'Ana Torres', 'DOC-1001', timestamp with time zone '2026-01-10 10:00:00+00'),
    (2, 'Carlos Ruiz', 'DOC-2001', timestamp with time zone '2026-01-11 11:00:00+00'),
    (3, 'Maria Lopez', 'DOC-3001', timestamp with time zone '2026-01-12 12:00:00+00');

insert into accounts (id, customer_id, account_number, account_type, balance, currency, version, created_at) values
    (1, 1, 'ACC-1001', 'AHORRO', 1500.0000, 'USD', 0, timestamp with time zone '2026-01-10 10:05:00+00'),
    (2, 1, 'ACC-1002', 'CORRIENTE', 2500.0000, 'USD', 0, timestamp with time zone '2026-01-10 10:10:00+00'),
    (3, 2, 'ACC-2001', 'AHORRO', 850.0000, 'USD', 0, timestamp with time zone '2026-01-11 11:05:00+00'),
    (4, 3, 'ACC-3001', 'AHORRO', 4200.0000, 'USD', 0, timestamp with time zone '2026-01-12 12:05:00+00');

insert into movements (account_id, movement_type, direction, amount, description, operation_id, related_account_id, created_at) values
    (1, 'DEPOSITO', 'CREDIT', 1200.0000, 'Saldo inicial', '11111111-1111-1111-1111-111111111111', null, timestamp with time zone '2026-01-10 10:06:00+00'),
    (1, 'DEPOSITO', 'CREDIT', 400.0000, 'Abono nomina', '11111111-1111-1111-1111-111111111112', null, timestamp with time zone '2026-01-15 08:00:00+00'),
    (1, 'RETIRO', 'DEBIT', 100.0000, 'Retiro ATM', '11111111-1111-1111-1111-111111111113', null, timestamp with time zone '2026-01-20 18:00:00+00'),
    (2, 'DEPOSITO', 'CREDIT', 2500.0000, 'Saldo inicial', '22222222-2222-2222-2222-222222222221', null, timestamp with time zone '2026-01-10 10:11:00+00'),
    (3, 'DEPOSITO', 'CREDIT', 900.0000, 'Saldo inicial', '33333333-3333-3333-3333-333333333331', null, timestamp with time zone '2026-01-11 11:06:00+00'),
    (3, 'RETIRO', 'DEBIT', 50.0000, 'Pago servicio', '33333333-3333-3333-3333-333333333332', null, timestamp with time zone '2026-01-18 09:30:00+00'),
    (4, 'DEPOSITO', 'CREDIT', 4200.0000, 'Saldo inicial', '44444444-4444-4444-4444-444444444441', null, timestamp with time zone '2026-01-12 12:06:00+00');

alter table customers alter column id restart with 100;
alter table accounts alter column id restart with 100;
alter table movements alter column id restart with 100;
alter table idempotency_records alter column id restart with 100;
