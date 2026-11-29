-- Revoke device-bound digital skin access after provider-confirmed refunds or chargebacks.
-- A skin is an indivisible digital license: any confirmed full/partial refund or chargeback
-- revokes the entitlement. Provider payloads preserve the exact provider status and amounts.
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
as $function$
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

  -- Lock in the same order as skin_mark_paid: order first, then payment.
  select order_id into v_order_id
  from private.skin_payments
  where provider = p_provider
    and provider_order_id = p_provider_order_id;
  if not found then return false; end if;

  select * into v_order
  from private.skin_orders
  where id = v_order_id
  for update;
  if not found then return false; end if;

  select * into v_payment
  from private.skin_payments
  where order_id = v_order_id
    and provider = p_provider
    and provider_order_id = p_provider_order_id
  for update;
  if not found then return false; end if;

  -- Do not let a stale or forged provider event affect a different transaction.
  if p_amount <> v_order.amount or upper(p_currency) <> upper(v_order.currency) then
    return false;
  end if;
  if p_provider_payment_id is null or p_provider_payment_id = '' or
     (v_payment.provider_payment_id is not null and
      v_payment.provider_payment_id <> p_provider_payment_id) then
    return false;
  end if;

  -- Provider-confirmed reversal may arrive before the success notification was
  -- persisted locally. Make the order terminal even if it was still pending.
  if v_order.status not in ('pending','paid','refunded') or
     v_payment.status not in ('created','pending','approved','completed','refunded') then
    return false;
  end if;

  update private.skin_orders
  set status = 'refunded'
  where id = v_order.id and status in ('pending','paid','refunded');

  update private.skin_payments
  set status = 'refunded',
      provider_payment_id = coalesce(provider_payment_id,p_provider_payment_id),
      provider_payload = coalesce(p_payload,'{}'::jsonb),
      updated_at = now()
  where id = v_payment.id;

  -- A later repurchase may own the same device/skin pair. Never revoke that newer order.
  update private.skin_entitlements
  set status = 'revoked'
  where order_id = v_order.id
    and device_id = v_order.device_id
    and skin_id = v_order.skin_id
    and status = 'active';

  return true;
end;
$function$;

revoke all on function public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb)
  from public, anon, authenticated;
grant execute on function public.skin_revoke_entitlement(text,text,text,text,numeric,text,jsonb)
  to service_role;
