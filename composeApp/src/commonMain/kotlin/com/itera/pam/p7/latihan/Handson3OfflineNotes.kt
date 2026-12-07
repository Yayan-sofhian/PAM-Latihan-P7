package com.itera.pam.p7.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p7.db.AppDatabase

// Hands-on 3: Offline-First — Tampilkan & Hapus Catatan
// Gunakan CatatanRepository dari Handson2Repository.kt (yang sudah kamu
// lengkapi) untuk menampilkan daftar catatan dalam LazyColumn, form untuk
// menambah catatan baru, dan tombol hapus per item.
//
// Semua data dibaca dari database lokal, jadi layar ini tetap bekerja
// tanpa internet — itulah arti "offline-first".

@Composable
fun Handson3Screen(database: AppDatabase) {
    // 1. Repository dibuat sekali (remember) supaya Flow-nya tidak dibuat
    //    ulang di setiap recomposition.
    val repository = remember { CatatanRepository(database) }
    val aliranCatatan = remember { repository.getAll() }

    // 2. Flow dari database dijadikan state Compose. initial = emptyList()
    //    dipakai untuk pemunculan pertama sebelum query selesai.
    val catatanList by aliranCatatan.collectAsState(initial = emptyList())

    // State untuk dua kolom form tambah catatan.
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 3: Offline Notes", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = isi,
            onValueChange = { isi = it },
            label = { Text("Isi") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                // tambah() hanya menulis ke database. Daftar di bawah ikut
                // berubah sendiri karena Flow memancarkan ulang.
                repository.tambah(judul.trim(), isi.trim())
                judul = ""
                isi = ""
            },
            enabled = judul.isNotBlank() && isi.isNotBlank()
        ) {
            Text("Tambah")
        }

        // 3. Daftar catatan. key = id membantu Compose mengenali item.
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(catatanList, key = { it.id }) { catatan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(catatan.judul, style = MaterialTheme.typography.titleMedium)
                        Text(catatan.isi)
                        // 4. Tombol hapus per item.
                        TextButton(onClick = { repository.hapus(catatan.id) }) {
                            Text("Hapus")
                        }
                    }
                }
            }
        }
    }
}
