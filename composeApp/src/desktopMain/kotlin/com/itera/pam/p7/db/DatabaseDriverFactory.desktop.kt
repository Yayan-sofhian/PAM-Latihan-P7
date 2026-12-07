package com.itera.pam.p7.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.util.Properties

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Tantangan Latihan 3: driver desktop memakai BERKAS (bukan IN_MEMORY),
        // supaya data tetap ada setelah aplikasi desktop ditutup.
        // Schema diberikan sebagai parameter agar tabel dibuat otomatis saat
        // berkas database belum ada (JdbcSqliteDriver tidak melakukannya
        // sendiri seperti AndroidSqliteDriver/NativeSqliteDriver).
        return JdbcSqliteDriver("jdbc:sqlite:catatan.db", Properties(), AppDatabase.Schema)
    }
}
