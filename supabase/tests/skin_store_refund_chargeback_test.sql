-- Isolated PostgreSQL regression tests for the provider reversal RPC.
drop schema if exists private cascade;
create schema private;

do $$
declare
  role_name text;
begin
  foreach role_name in array array['anon','authenticated','service_role'] loop
    if not exists (select 1 from pg_roles where rolname = role_name) then
      execute format('create role %I', role_name);
    end if;
  end loop;
end
$$;

create table private.skin_orders (
  id uuid primary key,
  device_id uuid not null,
  skin_id uuid not null,
  amount numeric not null,
  currency text not null,
  status text not null,
  paid_at timestamptz
);
create table private.skin_payments (
  id uuid primary key,
  order_id uuid not null,
  provider text not null,
  provider_order_id text not null,
  provider_payment_id text,
  status text not null,
  provider_payload jsonb,
  updated_at timestamptz not null default now()
);
create table private.skin_entitlements (
  device_id uuid not null,
  skin_id uuid not null,
  order_id uuid not null unique,
  status text not null,
  granted_at timestamptz not null default now(),
  unique(device_id,skin_id)
);

\ir ../migrations/20261129044836_skin_store_refund_chargeback.sql
\ir ../migrations/20261130120000_skin_store_doku_provider.sql

insert into private.skin_orders(id,device_id,skin_id,amount,currency,status) values
('00000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001',100,'IDR','paid'),
('00000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001',9.99,'USD','paid'),
('00000000-0000-0000-0000-000000000003','10000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000002',19.99,'USD','pending'),\n('00000000-0000-0000-0000-000000000004','10000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000003',30000,'IDR','pending');

insert into private.skin_payments(id,order_id,provider,provider_order_id,provider_payment_id,status) values
('30000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-000000000001','midtrans','MT-ORDER-1','MT-TX-1','completed'),
('30000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-000000000002','paypal','PP-ORDER-2','PP-CAPTURE-2','completed'),
('30000000-0000-0000-0000-000000000003','00000000-0000-0000-0000-000000000003','paypal','PP-ORDER-3',null,'pending'),\n('30000000-0000-0000-0000-000000000004','00000000-0000-0000-0000-000000000004','doku','DOKU-ORDER-4',null,'pending');

insert into private.skin_entitlements(device_id,skin_id,order_id,status) values
('10000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','00000000-0000-0000-0000-000000000001','active');

do $$
begin
  if not public.skin_revoke_entitlement(
    'midtrans','MT-ORDER-1','MT-TX-1','partial_refund',100,'IDR','{"refund_amount":"25"}'::jsonb
  ) then raise exception 'valid partial refund was not accepted'; end if;

  if (select status from private.skin_orders where id='00000000-0000-0000-0000-000000000001') <> 'refunded'
     or (select status from private.skin_payments where id='30000000-0000-0000-0000-000000000001') <> 'refunded'
     or (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000001') <> 'revoked' then
    raise exception 'refund did not atomically revoke the original entitlement';
  end if;

  -- Duplicate webhook delivery must be idempotent.
  if not public.skin_revoke_entitlement(
    'midtrans','MT-ORDER-1','MT-TX-1','chargeback',100,'IDR','{"duplicate":true}'::jsonb
  ) then raise exception 'duplicate reversal was not idempotent'; end if;

  -- A newer purchase of the same skin on the same device must remain active
  -- when an old order receives a delayed duplicate reversal.
  update private.skin_entitlements
  set order_id='00000000-0000-0000-0000-000000000002',status='active',granted_at=now()
  where device_id='10000000-0000-0000-0000-000000000001'
    and skin_id='20000000-0000-0000-0000-000000000001';

  if not public.skin_revoke_entitlement(
    'midtrans','MT-ORDER-1','MT-TX-1','refund',100,'IDR','{"late_duplicate":true}'::jsonb
  ) then raise exception 'late duplicate was not accepted idempotently'; end if;

  if (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000002') <> 'active' then
    raise exception 'old reversal incorrectly revoked a newer purchase';
  end if;

  -- Amount, currency, and provider payment ID are all bound to the original order.
  if public.skin_revoke_entitlement(
    'paypal','PP-ORDER-2','PP-CAPTURE-2','refund',8.99,'USD','{}'::jsonb
  ) then raise exception 'mismatched amount was accepted'; end if;
  if public.skin_revoke_entitlement(
    'paypal','PP-ORDER-2','WRONG-CAPTURE','chargeback',9.99,'USD','{}'::jsonb
  ) then raise exception 'mismatched capture ID was accepted'; end if;
  if (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000002') <> 'active' then
    raise exception 'invalid reversal changed entitlement';
  end if;

  if not public.skin_revoke_entitlement(
    'paypal','PP-ORDER-2','PP-CAPTURE-2','chargeback',9.99,'USD','{"event":"reversed"}'::jsonb
  ) then raise exception 'valid PayPal chargeback was not accepted'; end if;
  if (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000002') <> 'revoked' then
    raise exception 'PayPal chargeback did not revoke entitlement';
  end if;

  -- A reversal may arrive before the payment-success webhook. It must make the
  -- pending order terminal and bind the provider payment ID so a late success
  -- notification cannot subsequently grant the skin.
  if not public.skin_revoke_entitlement(
    'paypal','PP-ORDER-3','PP-CAPTURE-3','chargeback',19.99,'USD','{"event":"reversed_before_success"}'::jsonb
  ) then raise exception 'reversal before local success persistence was rejected'; end if;
  if (select status from private.skin_orders where id='00000000-0000-0000-0000-000000000003') <> 'refunded'
     or (select status from private.skin_payments where id='30000000-0000-0000-0000-000000000003') <> 'refunded'
     or (select provider_payment_id from private.skin_payments where id='30000000-0000-0000-0000-000000000003') <> 'PP-CAPTURE-3' then
    raise exception 'pending-order reversal did not block later payment fulfillment';
  end if;
  if not public.skin_mark_paid(
    'paypal','PP-ORDER-3','PP-CAPTURE-3','{"gross_amount":"19.99","currency":"USD"}'::jsonb
  ) then raise exception 'late success notification was not acknowledged idempotently'; end if;
  if exists(select 1 from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000003') then
    raise exception 'late success notification resurrected a refunded entitlement';
  end if;

  -- DOKU is accepted as an IDR provider and uses the same idempotent grant/reversal flow.
  if not public.skin_mark_paid(
    'doku','DOKU-ORDER-4','DOKU-REQ-4','{"gross_amount":"30000","currency":"IDR"}'::jsonb
  ) then raise exception 'DOKU paid notification was not accepted'; end if;
  if (select status from private.skin_orders where id='00000000-0000-0000-0000-000000000004') <> 'paid'
     or (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000004') <> 'active' then
    raise exception 'DOKU payment did not grant the entitlement';
  end if;
  if not public.skin_revoke_entitlement(
    'doku','DOKU-ORDER-4','DOKU-REQ-4','refund',30000,'IDR','{"event":"refund"}'::jsonb
  ) then raise exception 'DOKU refund was not accepted'; end if;
  if (select status from private.skin_orders where id='00000000-0000-0000-0000-000000000004') <> 'refunded'
     or (select status from private.skin_entitlements where order_id='00000000-0000-0000-0000-000000000004') <> 'revoked' then
    raise exception 'DOKU refund did not revoke entitlement';
  end if;

  if has_function_privilege('anon','public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb)','EXECUTE')
     or has_function_privilege('authenticated','public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb)','EXECUTE')
     or not has_function_privilege('service_role','public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb)','EXECUTE') then
    raise exception 'RPC execution grants are not restricted to service_role';
  end if;
end
$$;

select 'skin_store_refund_chargeback_test: PASS' as result;
