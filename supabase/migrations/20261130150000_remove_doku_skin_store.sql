-- Retire DOKU checkout while preserving historical payment records.
-- Close only attempts that never received a checkout URL.
update private.skin_payments
set status = 'failed',
    provider_payload = coalesce(provider_payload, '{}'::jsonb)
      || jsonb_build_object('nekos_cleanup_reason', 'doku_integration_removed_without_checkout_url'),
    updated_at = now()
where provider = 'doku'
  and status in ('created', 'pending', 'approved')
  and checkout_url is null;

update private.skin_orders o
set status = 'failed'
where o.status = 'pending'
  and exists (
    select 1 from private.skin_payments p
    where p.order_id = o.id and p.provider = 'doku'
      and p.status = 'failed' and p.checkout_url is null
  )
  and not exists (
    select 1 from private.skin_payments p
    where p.order_id = o.id and p.provider <> 'doku'
      and p.status in ('created', 'pending', 'approved', 'completed')
  );

-- Keep legacy DOKU rows for audit, but allow only terminal historical records.
alter table private.skin_payments
  drop constraint if exists skin_payments_provider_supported_check;
alter table private.skin_payments
  add constraint skin_payments_provider_supported_check
  check (
    provider = any (array['midtrans','paypal']::text[])
    or (provider = 'doku' and status = any (array['failed','cancelled','completed','refunded']::text[]))
  );

create or replace function public.skin_attach_payment(
  p_order_id uuid,
  p_provider_order_id text,
  p_checkout_url text,
  p_provider text default 'midtrans'
)
returns void
language plpgsql
security definer
set search_path = pg_catalog, private
as $$
begin
  if p_provider not in ('midtrans','paypal') then
    raise exception 'unsupported_payment_provider';
  end if;
  if not exists (
    select 1 from private.skin_orders
    where id = p_order_id and status = 'pending'
  ) then
    raise exception 'order_not_pending';
  end if;

  insert into private.skin_payments(
    order_id, provider, provider_order_id, checkout_url, status
  )
  values (p_order_id, p_provider, p_provider_order_id, p_checkout_url, 'pending')
  on conflict (provider, provider_order_id)
    where provider_order_id is not null
  do update set checkout_url = excluded.checkout_url, updated_at = now()
  where private.skin_payments.order_id = excluded.order_id;

  if not found then raise exception 'payment_order_conflict'; end if;
end;
$$;
revoke all on function public.skin_attach_payment(uuid,text,text,text) from public, anon, authenticated;
grant execute on function public.skin_attach_payment(uuid,text,text,text) to service_role;

create or replace function public.skin_mark_paid(
  p_provider text,
  p_provider_order_id text,
  p_provider_payment_id text,
  p_payload jsonb default '{}'::jsonb
)
returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private
as $$
declare
  v_order_id uuid;
  v_order private.skin_orders%rowtype;
  v_payment private.skin_payments%rowtype;
  v_remote_amount numeric;
  v_remote_currency text;
begin
  if p_provider not in ('midtrans','paypal') then return false; end if;
  select order_id into v_order_id from private.skin_payments
    where provider=p_provider and provider_order_id=p_provider_order_id;
  if not found then return false; end if;
  select * into v_order from private.skin_orders where id=v_order_id for update;
  if not found then return false; end if;
  select * into v_payment from private.skin_payments
    where order_id=v_order_id and provider=p_provider and provider_order_id=p_provider_order_id for update;
  if not found then return false; end if;
  if v_order.status='refunded' or v_payment.status='refunded' then return true; end if;
  if v_payment.status not in ('created','pending','approved','completed') then return false; end if;
  if coalesce(p_payload->>'gross_amount','') !~ '^[0-9]+([.][0-9]+)?$' then return false; end if;
  v_remote_amount := (p_payload->>'gross_amount')::numeric;
  v_remote_currency := upper(coalesce(p_payload->>'currency',''));
  if v_remote_amount<>v_order.amount or v_remote_currency<>upper(v_order.currency) then return false; end if;
  if (p_provider='paypal' and v_order.currency<>'USD')
     or (p_provider='midtrans' and v_order.currency<>'IDR') then return false; end if;
  if v_order.status='paid' then
    update private.skin_payments set status='completed',
      provider_payment_id=coalesce(p_provider_payment_id,provider_payment_id),
      provider_payload=coalesce(p_payload,'{}'::jsonb),updated_at=now()
      where id=v_payment.id;
    return true;
  end if;
  if v_order.status<>'pending' then return false; end if;
  update private.skin_orders set status='paid',paid_at=now() where id=v_order_id;
  update private.skin_payments set status='completed',
    provider_payment_id=coalesce(p_provider_payment_id,provider_payment_id),
    provider_payload=coalesce(p_payload,'{}'::jsonb),updated_at=now()
    where id=v_payment.id;
  insert into private.skin_entitlements(device_id,skin_id,order_id,status)
    values(v_order.device_id,v_order.skin_id,v_order.id,'active')
    on conflict(device_id,skin_id) do update
      set status='active',order_id=excluded.order_id,granted_at=now();
  return true;
end;
$$;

create or replace function public.skin_update_payment_status(
  p_provider text,
  p_provider_order_id text,
  p_status text,
  p_payload jsonb default '{}'::jsonb
)
returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private
as $$
declare v_payment_status text;
begin
  if p_provider not in ('midtrans','paypal') then return false; end if;
  v_payment_status := case lower(p_status)
    when 'expire' then 'failed'
    when 'expired' then 'failed'
    when 'deny' then 'failed'
    when 'failed' then 'failed'
    when 'cancel' then 'cancelled'
    when 'cancelled' then 'cancelled'
    when '02' then 'failed'
    else null
  end;
  if v_payment_status is null then return false; end if;
  update private.skin_payments set status=v_payment_status,
    provider_payload=coalesce(p_payload,'{}'::jsonb),updated_at=now()
    where provider=p_provider and provider_order_id=p_provider_order_id
      and status in ('created','pending','approved');
  return found;
end;
$$;

revoke all on function public.skin_mark_paid(text,text,text,jsonb) from public,anon,authenticated;
revoke all on function public.skin_update_payment_status(text,text,text,jsonb) from public,anon,authenticated;
grant execute on function public.skin_mark_paid(text,text,text,jsonb) to service_role;
grant execute on function public.skin_update_payment_status(text,text,text,jsonb) to service_role;

create or replace function public.skin_revoke_entitlement(
  p_provider text,
  p_provider_order_id text,
  p_provider_payment_id text,
  p_status text,
  p_amount numeric,
  p_currency text,
  p_payload jsonb default '{}'::jsonb
)
returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private
as $$
declare
  v_order_id uuid;
  v_order private.skin_orders%rowtype;
  v_payment private.skin_payments%rowtype;
begin
  if p_provider not in ('midtrans','paypal') then return false; end if;
  if lower(coalesce(p_status,'')) not in
     ('refund','partial_refund','chargeback','partial_chargeback','reversed') then
    return false;
  end if;
  if p_amount is null or p_amount <= 0 or upper(coalesce(p_currency,'')) not in ('IDR','USD') then
    return false;
  end if;
  select order_id into v_order_id from private.skin_payments
    where provider=p_provider and provider_order_id=p_provider_order_id;
  if not found then return false; end if;
  select * into v_order from private.skin_orders where id=v_order_id for update;
  if not found then return false; end if;
  select * into v_payment from private.skin_payments
    where order_id=v_order_id and provider=p_provider and provider_order_id=p_provider_order_id for update;
  if not found then return false; end if;
  if p_amount<>v_order.amount or upper(p_currency)<>upper(v_order.currency) then return false; end if;
  if p_provider_payment_id is null or p_provider_payment_id='' or
     (v_payment.provider_payment_id is not null and v_payment.provider_payment_id<>p_provider_payment_id) then
    return false;
  end if;
  if v_order.status not in ('pending','paid','refunded') or
     v_payment.status not in ('created','pending','approved','completed','refunded') then
    return false;
  end if;
  update private.skin_orders set status='refunded'
    where id=v_order.id and status in ('pending','paid','refunded');
  update private.skin_payments set status='refunded',
    provider_payment_id=coalesce(provider_payment_id,p_provider_payment_id),
    provider_payload=coalesce(p_payload,'{}'::jsonb),updated_at=now()
    where id=v_payment.id;
  update private.skin_entitlements set status='revoked'
    where order_id=v_order.id and device_id=v_order.device_id and skin_id=v_order.skin_id and status='active';
  return true;
end;
$$;
revoke all on function public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb) from public,anon,authenticated;
grant execute on function public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb) to service_role;
