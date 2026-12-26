-- Ejecutar en Supabase > SQL Editor DESPUES del primer arranque de la app (ella crea las tablas).
-- Activa Row Level Security en todas las tablas de "public" para que la API publica de Supabase
-- no pueda leerlas. Usar un proyecto de Supabase dedicado solo a esta app.
do $$
declare t record;
begin
  for t in select tablename from pg_tables where schemaname = 'public' loop
    execute format('alter table public.%I enable row level security', t.tablename);
  end loop;
end $$;

-- Comprobacion: todas deben mostrar true
select tablename, rowsecurity from pg_tables where schemaname = 'public';
