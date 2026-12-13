# Aplikasi Pelayan Restoran (Kotlin + Jetpack Compose)

## Menjalankan
1. Android Studio > Open > pilih folder `Restoran`, tunggu Gradle Sync.
2. Pilih emulator/perangkat (Android 8.0 ke atas), build variant `debug`, lalu Run.
3. Masukkan akun uji dari dosen di layar masuk. Akun tidak disimpan.

APK debug: menu Build > Build APK(s).

## Alamat API
Diatur di `app/build.gradle.kts` (BASE_URL). HTTP hanya diizinkan pada varian debug
untuk host 203.194.114.244. Varian release memakai HTTPS (server harus mendukungnya).

## Statistik
Aplikasi mengambil pesanan dengan `tanggal_awal` = `tanggal_akhir` = tanggal pilihan
(server menyaring `dibuat_pada` dalam WIB), mengikuti `sebelum_berikutnya` sampai null,
menghitung tiap ID sekali, lalu menjumlah `total_rupiah` pesanan berstatus selesai.
Jika satu halaman gagal, hasil parsial tidak ditampilkan.
