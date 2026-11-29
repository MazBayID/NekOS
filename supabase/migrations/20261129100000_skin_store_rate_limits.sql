-- Store endpoint rate limiting. Keys are SHA-256 hashes; raw device/IP identifiers are never persisted.
create table if not exists private.skin_store_rate_limit_buckets (
  route text not null,
  key_hash text not null check (key_hash ~ '^[0-9a-f]{64}$'),
  window_started_at timestamptz not null,
  request_count integer not null check (request_count > 0),
  updated_at timestamptz not null default now(),
  primary key (route, key_hash)
);
create index if not exists skin_store_rate_limit_updated_idx
  on private.skin_store_rate_limit_buckets(updated_at);

revoke all on private.skin_store_rate_limit_buckets from public, anon, authenticated, service_role;

create or replace function public.skin_store_rate_limit(
  p_route text,
  p_key_hash text,
  p_window_seconds integer,
  p_max_requests integer
) returns boolean
language plpgsql
security definer
set search_path = pg_catalog, private
as $$
declare
  v_started timestamptz;
  v_count integer;
begin
  if p_route not in ('catalog','purchase','cancel','switch','capture','status','download','public_catalog','ip_global') then
    raise exception 'invalid_rate_limit_route';
  end if;
  if p_key_hash is null or p_key_hash !~ '^[0-9a-f]{64}$' then
    raise exception 'invalid_rate_limit_key';
  end if;
  if p_window_seconds < 1 or p_window_seconds > 3600 or
     p_max_requests < 1 or p_max_requests > 1000 then
    raise exception 'invalid_rate_limit_parameters';
  end if;

  insert into private.skin_store_rate_limit_buckets(route,key_hash,window_started_at,request_count,updated_at)
  values(p_route,p_key_hash,clock_timestamp(),1,clock_timestamp())
  on conflict(route,key_hash) do update
    set window_started_at = case
          when private.skin_store_rate_limit_buckets.window_started_at <= clock_timestamp() - make_interval(secs => p_window_seconds)
          then clock_timestamp()
          else private.skin_store_rate_limit_buckets.window_started_at
        end,
        request_count = case
          when private.skin_store_rate_limit_buckets.window_started_at <= clock_timestamp() - make_interval(secs => p_window_seconds)
          then 1
          else private.skin_store_rate_limit_buckets.request_count + 1
        end,
        updated_at = clock_timestamp()
  returning window_started_at,request_count into v_started,v_count;

  -- Opportunistic retention cleanup; hashes and counters older than two days are disposable.
  delete from private.skin_store_rate_limit_buckets
  where updated_at < clock_timestamp() - interval '2 days';

  return v_count <= p_max_requests;
end;
$$;

revoke all on function public.skin_store_rate_limit(text,text,integer,integer) from public, anon, authenticated;
grant execute on function public.skin_store_rate_limit(text,text,integer,integer) to service_role;
