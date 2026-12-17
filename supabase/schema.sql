-- SPDX-License-Identifier: Apache-2.0
-- Схема trix для Supabase (PostgreSQL).
-- Выполняется в SQL Editor проекта Supabase один раз.

create extension if not exists pgcrypto;

create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    username text unique not null,
    avatar_url text,
    is_online boolean not null default false,
    last_seen timestamptz not null default now(),
    created_at timestamptz not null default now()
);

create table if not exists public.chats (
    id uuid primary key default gen_random_uuid(),
    is_group boolean not null default false,
    title text,
    created_at timestamptz not null default now()
);

create table if not exists public.chat_members (
    chat_id uuid not null references public.chats (id) on delete cascade,
    user_id uuid not null references public.profiles (id) on delete cascade,
    joined_at timestamptz not null default now(),
    primary key (chat_id, user_id)
);

create table if not exists public.messages (
    id uuid primary key default gen_random_uuid(),
    chat_id uuid not null references public.chats (id) on delete cascade,
    sender_id uuid references public.profiles (id) on delete set null,
    content text not null,
    created_at timestamptz not null default now(),
    read_by uuid[] not null default '{}'
);

-- Индексы под выборку сообщений чата и список чатов пользователя.
create index if not exists messages_chat_id_created_at_idx
    on public.messages (chat_id, created_at);

create index if not exists chat_members_user_id_idx
    on public.chat_members (user_id);

-- Проверка участия без рекурсии RLS: функция выполняется от владельца схемы.
create or replace function public.is_chat_member(target_chat_id uuid)
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (
        select 1
        from public.chat_members cm
        where cm.chat_id = target_chat_id
          and cm.user_id = auth.uid()
    );
$$;

revoke all on function public.is_chat_member(uuid) from public;
grant execute on function public.is_chat_member(uuid) to authenticated;

-- Триггер: при регистрации в auth.users создаём профиль с ником из метаданных.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
    desired_username text;
begin
    desired_username := nullif(trim(new.raw_user_meta_data ->> 'username'), '');
    if desired_username is null then
        desired_username := nullif(trim(split_part(new.email, '@', 1)), '');
    end if;
    if desired_username is null then
        desired_username := 'user_' || substr(new.id::text, 1, 8);
    end if;

    insert into public.profiles (id, username)
    values (new.id, desired_username);

    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row
    execute function public.handle_new_user();

-- RLS включён на всех таблицах.
alter table public.profiles enable row level security;
alter table public.chats enable row level security;
alter table public.chat_members enable row level security;
alter table public.messages enable row level security;

-- profiles: чтение всем авторизованным, изменение только своей строки.
drop policy if exists "profiles_select_authenticated" on public.profiles;
create policy "profiles_select_authenticated"
    on public.profiles
    for select
    to authenticated
    using (true);

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own"
    on public.profiles
    for update
    to authenticated
    using (id = auth.uid())
    with check (id = auth.uid());

-- chats: чтение только участникам чата.
drop policy if exists "chats_select_members" on public.chats;
create policy "chats_select_members"
    on public.chats
    for select
    to authenticated
    using (public.is_chat_member(id));

-- chat_members: чтение только участникам того же чата.
drop policy if exists "chat_members_select_members" on public.chat_members;
create policy "chat_members_select_members"
    on public.chat_members
    for select
    to authenticated
    using (public.is_chat_member(chat_id));

-- messages: чтение участникам, отправка только участником от своего имени.
drop policy if exists "messages_select_members" on public.messages;
create policy "messages_select_members"
    on public.messages
    for select
    to authenticated
    using (public.is_chat_member(chat_id));

drop policy if exists "messages_insert_member_sender" on public.messages;
create policy "messages_insert_member_sender"
    on public.messages
    for insert
    to authenticated
    with check (sender_id = auth.uid() and public.is_chat_member(chat_id));

-- Явные права: анонимного доступа к таблицам нет.
grant select on public.profiles to authenticated;
grant update (username, avatar_url, is_online, last_seen) on public.profiles to authenticated;
grant select on public.chats to authenticated;
grant select on public.chat_members to authenticated;
grant select, insert on public.messages to authenticated;

-- Realtime: сообщения транслируются подписчикам (доступ ограничен RLS).
do $$
begin
    alter publication supabase_realtime add table public.messages;
exception
    when duplicate_object then null;
    when undefined_object then null;
end $$;
