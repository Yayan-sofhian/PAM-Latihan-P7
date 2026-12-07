# P7 - Local Data Storage (Latihan Mandiri)

Project latihan untuk Pertemuan 7 (Modul 07 - Penyimpanan Lokal dan
Offline-first). Isinya hasil mengerjakan Hands-on 1-3 beserta tantangannya:
mengubah driver desktop dari in-memory menjadi berkas SQLite supaya datanya
tetap ada setelah aplikasi ditutup.

## Isi latihan

| File | Isi |
|---|---|
| `composeApp/.../latihan/Handson1Preferensi.kt` | **Hands-on 1**: menyimpan "jumlah aplikasi dibuka" dengan pola read-modify-write. Nilai dibaca lewat `selectByKey(...).executeAsOneOrNull()`, ditambah satu, lalu ditulis balik dengan `INSERT OR REPLACE` (upsert), sehingga nilainya tetap ada lintas restart. |
| `composeApp/.../latihan/Handson2Repository.kt` | **Hands-on 2**: `CatatanRepository` yang membungkus query SQLDelight. `getAll()` mengembalikan `Flow<List<Catatan>>` lewat `asFlow().mapToList(Dispatchers.Default)`, `tambah()` memanggil `insertCatatan`, dan `hapus()` memanggil `deleteById`. |
| `composeApp/.../latihan/Handson3OfflineNotes.kt` | **Hands-on 3**: layar offline-first yang menampilkan daftar catatan (`LazyColumn`), form tambah, dan tombol hapus per item. Datanya dibaca dari database lokal, jadi tetap tampil tanpa internet. |
| `composeApp/.../db/DatabaseDriverFactory.desktop.kt` | **Tantangan**: driver desktop diganti dari `JdbcSqliteDriver.IN_MEMORY` menjadi `JdbcSqliteDriver("jdbc:sqlite:catatan.db", Properties(), AppDatabase.Schema)` supaya data tersimpan di berkas. |

Skema database ada di `composeApp/src/commonMain/sqldelight/com/itera/pam/p7/db/`:

- `Preferensi.sq` - tabel key-value (`key`, `prefValue`) + `selectByKey` dan `upsert`.
- `Catatan.sq` - tabel catatan (`id`, `judul`, `isi`) + `selectAll`, `insertCatatan`, `deleteById`.

Pembukaan database per platform memakai `expect`/`actual DatabaseDriverFactory`:
`AndroidSqliteDriver` di Android, `NativeSqliteDriver` di iOS, dan
`JdbcSqliteDriver` di desktop.

Menu di `composeApp/.../App.kt` hanya untuk memilih latihan yang dibuka.

## Cara menjalankan

Desktop (paling cepat, tanpa emulator):

```powershell
.\gradlew.bat :composeApp:run
```

Android:

```powershell
.\gradlew.bat :composeApp:installDebug
```

atau buka project ini di Android Studio lalu Run.

## Catatan

- **Hands-on 1** sengaja memakai tabel `Preferensi` di SQLDelight, bukan
  DataStore Preferences multiplatform. Alasannya DataStore butuh setup okio
  dan path provider per platform; polanya sama persis (satu nilai key-value
  yang persisten), jadi konsepnya tetap tersampaikan.
- **Hands-on 2**: setelah `tambah()` atau `hapus()`, daftar tidak perlu
  di-refresh manual. Query `selectAll()` sudah diubah menjadi `Flow`, jadi
  layar otomatis menerima data terbaru.
- **Tantangan**: dengan `IN_MEMORY`, data hilang setiap proses desktop
  dimatikan. Setelah diganti ke `jdbc:sqlite:catatan.db`, catatan tetap ada
  saat aplikasi dibuka lagi. Schema harus diberikan sebagai parameter karena
  `JdbcSqliteDriver` tidak membuat tabel otomatis seperti driver Android/iOS.
