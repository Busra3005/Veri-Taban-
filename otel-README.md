# Otel Rezervasyon Sistemi

## Veritabanini kurma

1. PostgreSQL kur:

    sudo apt install -y postgresql postgresql-contrib

2. Kullanici ve veritabani olustur:

    sudo -u postgres psql

    create user otel_user with password 'SIFRENIZ';
    create database otel owner otel_user;
    \q

3. .env.example dosyasini .env olarak kopyala ve sifreni yaz.

4. SQL dosyalarini sirayla calistir:

    for f in sql/0*.sql; do psql -h localhost -U otel_user -d otel -f "$f"; done
