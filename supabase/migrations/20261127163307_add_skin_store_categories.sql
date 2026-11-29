alter table public.skins
  add column category text not null default 'Basic';

alter table public.skins
  add constraint skins_category_check
  check (category in ('Free', 'Basic', 'Premium', 'Exclusive'));
