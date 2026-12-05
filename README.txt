SISTEM INFORMASI PEMASANGAN IKLAN KORAN - PBO 2 (Java Swing / NetBeans)
=======================================================================
Database : db_iklan_koran  (MySQL Laragon, localhost:3306, user root, password kosong)
Package  : frame, konfigdb, praktekpbo2   |  Class utama: praktekpbo2.Praktekpbo2

CARA MENJALANKAN
1. Jalankan Laragon, klik "Start All" sampai MySQL berstatus berjalan.
2. Buka phpMyAdmin (Laragon > Database > phpMyAdmin), tab "Import",
   pilih file db_iklan_koran.sql, lalu klik "Import".
   (File ini membuat database db_iklan_koran, 4 tabel, view v_detail_transaksi, dan data dummy.
    Mengimpor ulang akan mereset isi 4 tabel tersebut saja.)
3. Ekstrak iklankoran_2410010101.zip ke folder bebas (mis. C:\ProjectJava\).
4. NetBeans > File > Open Project > pilih folder iklankoran_2410010101.
   Library JDBC ada di folder lib/ dan dirujuk secara relatif (tidak perlu diatur ulang).
   Jika NetBeans bertanya soal build script, pilih regenerate/OK.
5. Klik kanan proyek > Run (F6). Menu utama muncul; buka halaman admin / client / iklan / transaksi.

CATATAN
- Library: MariaDB Connector/J 2.7.6 (lib/mariadb-java-client-2.7.6.jar), kompatibel dengan MySQL 8
  dan tidak bermasalah dengan autentikasi MySQL 8. Driver ada di konfigdb/crud.java (jdbcurl).
- grand_total_iklan dihitung otomatis oleh MySQL (frekuensi x total_ukuran x harga_satuan);
  isi "Frekuensi" dengan angka saja (jumlah hari tayang).
- Urutan mengisi data baru: admin -> client -> iklan -> transaksi (karena saling merujuk ID).
- Tanggal transaksi memakai format yyyy-mm-dd, contoh 2026-09-01.
- Data yang masih dipakai tabel lain tidak bisa dihapus; aplikasi menampilkan pesannya.
- Akun dummy admin: admin / admin123 (data tabel admin).
