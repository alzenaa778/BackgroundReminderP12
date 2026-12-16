package id.ac.uai.p12.data

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data lokal sederhana (SharedPreferences) untuk varian digit NIM 2-3:
 * "Sinkronisasi daftar buku". Worker mensimulasikan sinkronisasi dengan
 * menambahkan satu judul dari katalog ke daftar buku lokal.
 *
 * Tidak ada data pribadi, token, atau koordinat yang disimpan.
 */
class BookRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getBooks(): List<String> {
        val raw = prefs.getString(KEY_BOOKS, null)
        if (raw.isNullOrBlank()) {
            prefs.edit().putString(KEY_BOOKS, INITIAL_BOOKS.joinToString(SEPARATOR)).apply()
            return INITIAL_BOOKS
        }
        return raw.split(SEPARATOR)
    }

    fun getLastSync(): String? = prefs.getString(KEY_LAST_SYNC, null)

    /** Simulasi sinkronisasi: tambah satu buku baru (jika masih ada di katalog). Mengembalikan total buku. */
    fun simulateSync(): Int {
        val current = getBooks()
        val next = CATALOG.firstOrNull { it !in current }
        val updated = if (next != null) current + next else current
        val time = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale("id", "ID")).format(Date())
        prefs.edit()
            .putString(KEY_BOOKS, updated.joinToString(SEPARATOR))
            .putString(KEY_LAST_SYNC, time)
            .apply()
        return updated.size
    }

    fun reset() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "books_prefs"
        const val KEY_BOOKS = "books"
        const val KEY_LAST_SYNC = "last_sync"
        const val SEPARATOR = "\n"

        val INITIAL_BOOKS = listOf(
            "Dasar Pemrograman Kotlin",
            "Pengantar Basis Data",
            "Struktur Data dan Algoritma"
        )

        val CATALOG = listOf(
            "Android Jetpack Compose",
            "Rekayasa Perangkat Lunak",
            "Jaringan Komputer",
            "Keamanan Aplikasi Mobile",
            "Interaksi Manusia dan Komputer",
            "Pemrograman Berorientasi Objek",
            "Sistem Operasi",
            "Kecerdasan Buatan Dasar"
        )
    }
}
