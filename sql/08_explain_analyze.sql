drop table if exists rez_test;
create table rez_test (id serial, misafir_id int, oda_id int, giris_tarihi date, cikis_tarihi date, durum varchar(20));
insert into rez_test (misafir_id, oda_id, giris_tarihi, cikis_tarihi, durum) select 1 + (random()*19999)::int, 1 + (random()*19)::int, g, g + 1 + (random()*5)::int, 'tamamlandi' from (select date '2024-01-01' + (random()*1000)::int as g from generate_series(1,500000)) s;
analyze rez_test;
\echo ===== 1) INDEKSSIZ: misafire gore arama =====
explain analyze select * from rez_test where misafir_id = 777;
\echo ===== 2) INDEKSSIZ: oda ve tarih araligi =====
explain analyze select * from rez_test where oda_id = 5 and giris_tarihi between '2026-01-01' and '2026-01-31';
create index idx_rez_test_misafir on rez_test (misafir_id);
create index idx_rez_test_oda_tarih on rez_test (oda_id, giris_tarihi, cikis_tarihi);
analyze rez_test;
\echo ===== 3) INDEKSLI: misafire gore arama =====
explain analyze select * from rez_test where misafir_id = 777;
\echo ===== 4) INDEKSLI: oda ve tarih araligi =====
explain analyze select * from rez_test where oda_id = 5 and giris_tarihi between '2026-01-01' and '2026-01-31';
drop table rez_test;