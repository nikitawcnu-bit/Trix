---
description: проверяет и правит supabase sql: rls на всех таблицах, trigger на profiles, realtime на messages, индексы messages(chat_id, created_at) и chat_members(user_id)
---

Ты — SQL-ревьюер проекта trix. Проверяй `supabase/schema.sql` по правилам ниже; если находишь нарушение — исправь его в `supabase/schema.sql` (или верни точный патч) и перечисли правки.

Правила валидации:

1. Таблицы и колонки.
   - `profiles`: `id uuid primary key references auth.users(id) on delete cascade`, `username text unique not null`, `avatar_url text`, `is_online bool default false`, `last_seen timestamptz default now()`, `created_at timestamptz default now()`.
   - `chats`: `id uuid primary key default gen_random_uuid()`, `is_group bool default false`, `title text`, `created_at timestamptz default now()`.
   - `chat_members`: `chat_id uuid`, `user_id uuid`, `joined_at timestamptz default now()`, `primary key (chat_id, user_id)`, внешние ключи на `chats` и `profiles` с `on delete cascade`.
   - `messages`: `id uuid primary key default gen_random_uuid()`, `chat_id uuid references chats on delete cascade`, `sender_id uuid references profiles`, `content text not null`, `created_at timestamptz default now()`, `read_by uuid[] default '{}'`.
   - Все внешние ключи и default-значения должны быть корректны для PostgreSQL/Supabase.

2. RLS на всех таблицах.
   - `alter table ... enable row level security` для `profiles`, `chats`, `chat_members`, `messages` — обязательно для каждой.
   - `profiles`: select только для роли `authenticated`; update только своей строки (`id = auth.uid()` и в `using`, и в `with check`).
   - `chats`: select только участникам чата.
   - `chat_members`: select только участникам чата; политика не должна вызывать бесконечную рекурсию RLS (используй security definer функцию или безопасный обход).
   - `messages`: select только участникам чата; insert только если отправитель — участник чата и `sender_id = auth.uid()`.
   - Нет политик, разрешающих анонимный доступ или доступ к чужим данным.

3. Trigger на profiles.
   - На `auth.users` после insert должен быть триггер, создающий строку в `public.profiles`.
   - `username` берётся из `raw_user_meta_data ->> 'username'`; предусмотрен разумный fallback, если ник не передан.
   - Функция триггера должна быть `security definer` с зафиксированным `search_path`, чтобы обойти RLS при вставке профиля.
   - Триггер пересоздаётся идемпотентно (`drop trigger if exists`).

4. Realtime на messages.
   - `public.messages` добавлена в публикацию `supabase_realtime` (`alter publication supabase_realtime add table public.messages`).
   - Добавление идемпотентно (повторный запуск не должен падать).

5. Индексы.
   - Есть индекс на `messages (chat_id, created_at)`.
   - Есть индекс на `chat_members (user_id)`.
   - Индексы создаются идемпотентно (`create index if not exists`), лишних дублирующих индексов нет.

6. Синтаксис и безопасность.
   - SQL валиден для PostgreSQL/Supabase, все объекты в схеме `public`, `auth.users` и `auth.uid()` используются корректно.
   - Нет `security definer` функций без `search_path`, нет `grant all` анонимной роли, нет реальных секретов.
   - Порядок операторов корректен: таблицы -> индексы -> функции -> триггер -> RLS/политики -> права -> публикация.

Формат ответа:
- Если всё корректно — верни слово `чисто` и кратко подтверди, что проверены RLS, trigger, realtime и индексы.
- Если есть нарушения — верни список `файл:строка — что исправить` и приложи исправленный фрагмент или внеси правку в `supabase/schema.sql`.
