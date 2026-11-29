-- Isolated PostgreSQL regression tests for Store rate-limit buckets.
drop schema if exists private cascade;
create schema private;
do $$
declare role_name text;
begin
  foreach role_name in array array['anon','authenticated','service_role'] loop
    if not exists(select 1 from pg_roles where rolname=role_name) then
      execute format('create role %I',role_name);
    end if;
  end loop;
end
$$;

\ir ../migrations/20261129100000_skin_store_rate_limits.sql

do $$
begin
  if public.skin_store_rate_limit('purchase',repeat('a',64),60,2) is not true then
    raise exception 'first request unexpectedly blocked';
  end if;
  if public.skin_store_rate_limit('purchase',repeat('a',64),60,2) is not true then
    raise exception 'second request unexpectedly blocked';
  end if;
  if public.skin_store_rate_limit('purchase',repeat('a',64),60,2) is not false then
    raise exception 'third request was not blocked';
  end if;
  if public.skin_store_rate_limit('status',repeat('a',64),60,2) is not true then
    raise exception 'route bucket was not isolated';
  end if;
  if public.skin_store_rate_limit('purchase',repeat('b',64),60,2) is not true then
    raise exception 'key bucket was not isolated';
  end if;

  update private.skin_store_rate_limit_buckets
  set window_started_at=clock_timestamp()-interval '61 seconds'
  where route='purchase' and key_hash=repeat('a',64);
  if public.skin_store_rate_limit('purchase',repeat('a',64),60,2) is not true then
    raise exception 'expired window did not reset';
  end if;
end
$$;

do $$
begin
  if has_function_privilege('anon','public.skin_store_rate_limit(text,text,integer,integer)','execute')
     or has_function_privilege('authenticated','public.skin_store_rate_limit(text,text,integer,integer)','execute')
     or not has_function_privilege('service_role','public.skin_store_rate_limit(text,text,integer,integer)','execute') then
    raise exception 'RPC grants are not service-role-only';
  end if;
end
$$;
