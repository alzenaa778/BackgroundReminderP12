# Background Reminder P12 — Sinkronisasi Daftar Buku

Tugas Pertemuan 12, Pemrograman Bergerak (3 SKS).
Nama: Aliza Alfaleri · NIM: 0101525003 · Variasi digit akhir 2–3: **Sinkronisasi daftar buku**

Fitur "Background Reminder" untuk project Kotlin + Jetpack Compose (kelanjutan P11).
Pengguna menekan **Jadwalkan**, WorkManager menjalankan pekerjaan tertunda (simulasi sinkronisasi
daftar buku ke data lokal), status proses tampil di aplikasi, dan notifikasi lokal muncul jika izin diberikan.

> Bukan Firebase push notification dan bukan alarm presisi.

## Fitur
- Destination **Background Reminder** (Navigation Compose).
- `NotificationChannel` (API 26+) + deklarasi `POST_NOTIFICATIONS` di manifest.
- Runtime permission (API 33+) diminta **setelah tombol Jadwalkan ditekan**, tidak saat startup.
- Notifikasi lokal: ikon, judul "Daftar buku diperbarui", isi, dan `PendingIntent` yang membuka aplikasi.
- `CoroutineWorker` + `OneTimeWorkRequest` + unique work `ExistingWorkPolicy.KEEP`.
- Status `ENQUEUED / RUNNING / SUCCEEDED / FAILED / CANCELLED / BLOCKED` dari `WorkInfo` → `ViewModel` → `StateFlow` → Compose.
- Tombol **Jadwalkan** dan **Batalkan**, pilihan delay (10/30/60 detik), switch constraint jaringan.
- Data lokal: daftar buku (SharedPreferences) bertambah satu judul tiap sinkronisasi berhasil.
- Jika izin ditolak, pekerjaan tetap SUCCEEDED dan hasilnya terlihat di aplikasi (tanpa notifikasi).

## Struktur kode
```
MainActivity            -> NavHost (home, reminder), membuat NotificationChannel
ui/BackgroundReminderScreen  -> UI Compose + peminta izin
ui/ReminderViewModel         -> StateFlow ReminderUiState, memetakan WorkInfo
work/ReminderScheduler       -> enqueueUniqueWork(KEEP), cancel, Flow<WorkInfo>
work/BookSyncWorker          -> CoroutineWorker (simulasi 5 langkah x 2 detik)
notification/NotificationHelper -> channel, cek izin, notifikasi
data/BookRepository          -> data lokal daftar buku
```
`ui/HomeScreen.kt` hanya placeholder. Pada project P11 asli, pertahankan layar P11 dan tambahkan satu
destination `reminder` serta tombol menuju ke sana.

## Cara menjalankan
1. Buka folder project di Android Studio (Ladybug atau lebih baru, JDK 17), tunggu Gradle sync.
2. Jalankan pada emulator/perangkat API 24 ke atas. Untuk uji izin, gunakan API 33+.
3. Buka **Background Reminder**, pilih delay, tekan **Jadwalkan**.

Versi Android yang diuji: **[ISI: mis. Android 14 (API 34) emulator Pixel 7]**

## Cara mengaktifkan / mengubah izin notifikasi
- Tekan **Izinkan** pada dialog saat menekan Jadwalkan.
- Jika sudah ditolak: Settings → Apps → Background Reminder P12 → Notifications → aktifkan.
  Untuk uji deny, matikan kembali lewat menu yang sama.

## Pengujian
Skenario: izin diberikan, izin ditolak, aplikasi di-background, double tap, pembatalan, constraint jaringan ON/OFF.
Tabel hasil lengkap ada di laporan PDF.

## Keterbatasan
- Sinkronisasi hanya **simulasi** (delay + menambah judul buku lokal), tanpa server.
- `setInitialDelay` tidak menjamin waktu eksak; sistem dapat menunda karena Doze, baterai, atau constraint.
- Tidak ada penjadwalan berulang dan tidak ada alarm presisi.
- Jika aplikasi di-force-stop, WorkManager dapat berhenti sampai aplikasi dibuka lagi.
- Tidak ada password, token, data pribadi, atau koordinat yang disimpan atau dicatat di log.

## Deklarasi penggunaan AI
- Tool: Claude (Anthropic).
- Bagian yang dibantu: kerangka source Kotlin, README, draf laporan.
- Diverifikasi dan diubah sendiri: **[ISI sendiri setelah menjalankan dan memahami kode, mis. menjalankan semua skenario uji, mengubah teks notifikasi, dsb.]**

Repository: **[ISI URL repo]** · Video: **[ISI URL video]**
