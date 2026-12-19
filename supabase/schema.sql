-- Wealth Academy: المخطط الأساسي (شغّله في Supabase SQL Editor)
create table profiles (id uuid primary key references auth.users on delete cascade, full_name text, avatar_url text,
  level int default 1, points int default 0, created_at timestamptz default now());
create table user_roles (user_id uuid references auth.users on delete cascade, role text check (role in ('student','teacher','admin')) default 'student', primary key(user_id, role));
create table categories (id uuid primary key default gen_random_uuid(), name text not null);
create table courses (id uuid primary key default gen_random_uuid(), category_id uuid references categories, title text not null,
  level int check (level between 1 and 4), description text, is_premium bool default false, published bool default false, created_at timestamptz default now());
create table modules (id uuid primary key default gen_random_uuid(), course_id uuid references courses on delete cascade, title text, position int);
create table lessons (id uuid primary key default gen_random_uuid(), module_id uuid references modules on delete cascade, title text, content text, video_url text, position int);
create table lesson_resources (id uuid primary key default gen_random_uuid(), lesson_id uuid references lessons on delete cascade, title text, file_url text);
create table strategies (id uuid primary key default gen_random_uuid(), name text, description text, difficulty int, goals text, requirements text, pros text, cons text, risks text, unsuitable_when text);
create table strategy_steps (id uuid primary key default gen_random_uuid(), strategy_id uuid references strategies on delete cascade, position int, body text);
create table enrollments (user_id uuid references auth.users on delete cascade, course_id uuid references courses on delete cascade, enrolled_at timestamptz default now(), primary key(user_id, course_id));
create table lesson_progress (user_id uuid references auth.users on delete cascade, lesson_id uuid references lessons on delete cascade, completed_at timestamptz default now(), primary key(user_id, lesson_id));
create table quizzes (id uuid primary key default gen_random_uuid(), lesson_id uuid references lessons on delete cascade, title text, pass_percent int default 70);
create table questions (id uuid primary key default gen_random_uuid(), quiz_id uuid references quizzes on delete cascade, kind text check (kind in ('mcq','true_false','numeric')), body text, explanation text);
create table answer_options (id uuid primary key default gen_random_uuid(), question_id uuid references questions on delete cascade, body text, is_correct bool default false);
create table quiz_attempts (id uuid primary key default gen_random_uuid(), user_id uuid references auth.users, quiz_id uuid references quizzes, score numeric, passed bool, created_at timestamptz default now());
create table certificates (id uuid primary key default gen_random_uuid(), user_id uuid references auth.users, course_id uuid references courses, issued_at timestamptz default now());
create table market_data (id bigserial primary key, symbol text, price numeric, as_of date not null, source text not null, is_sample bool default true);
create table simulation_accounts (id uuid primary key default gen_random_uuid(), user_id uuid references auth.users on delete cascade, cash numeric default 10000, created_at timestamptz default now());
create table simulation_transactions (id uuid primary key default gen_random_uuid(), account_id uuid references simulation_accounts on delete cascade, symbol text, side text check (side in ('buy','sell')), qty numeric check (qty>0), price numeric, created_at timestamptz default now());
create table plans (id uuid primary key default gen_random_uuid(), name text, price numeric, currency text, interval text);
create table subscriptions (id uuid primary key default gen_random_uuid(), user_id uuid references auth.users, plan_id uuid references plans, status text, current_period_end timestamptz);
create table activity_logs (id bigserial primary key, actor uuid, action text, details jsonb, created_at timestamptz default now());
create index on lessons(module_id); create index on lesson_progress(user_id); create index on simulation_transactions(account_id); create index on quiz_attempts(user_id);

create or replace function is_admin() returns bool language sql stable security definer as
$$ select exists(select 1 from user_roles where user_id = auth.uid() and role = 'admin') $$;

-- RLS
alter table profiles enable row level security; alter table courses enable row level security;
alter table lesson_progress enable row level security; alter table simulation_accounts enable row level security;
alter table simulation_transactions enable row level security; alter table user_roles enable row level security;
alter table market_data enable row level security; alter table subscriptions enable row level security;
create policy "own profile" on profiles for all using (id = auth.uid() or is_admin());
create policy "read published" on courses for select using (published or is_admin());
create policy "admin manage courses" on courses for all using (is_admin());
create policy "own progress" on lesson_progress for all using (user_id = auth.uid());
create policy "own sim account" on simulation_accounts for select using (user_id = auth.uid());
create policy "own sim tx" on simulation_transactions for select using (account_id in (select id from simulation_accounts where user_id = auth.uid()));
create policy "read roles self" on user_roles for select using (user_id = auth.uid() or is_admin());
create policy "read market" on market_data for select using (true);
create policy "own subs" on subscriptions for select using (user_id = auth.uid());
-- لا توجد سياسة كتابة على simulation_*: الشراء/البيع يتم فقط عبر دالة خادم (security definer) تتحقق من الرصيد.

-- إنشاء ملف شخصي تلقائياً عند التسجيل
create or replace function handle_new_user() returns trigger language plpgsql security definer as
$$ begin insert into profiles(id) values (new.id); insert into user_roles(user_id) values (new.id); return new; end $$;
create trigger on_auth_user_created after insert on auth.users for each row execute function handle_new_user();

insert into courses(title, level, description, published) values
 ('أساسيات المال', 1, 'محتوى تعليمي تجريبي', true), ('الفائدة المركبة', 1, 'محتوى تعليمي تجريبي', true);
