# Laporan Riwayat Perubahan — Aplikasi Android

**Proyek:** DailyBakery (`0241_DailyBakery`)  
**Pengembang:** Rachel Nova Sari (20240140241)  
**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, Retrofit, Gson, Navigation Compose, MVVM  
**Backend API:** `0241_API_DailyBakery` (Node.js, Express.js, PostgreSQL)  
**Navigasi:** [Setup Lokal](#-setup-lokal) | [Week 10](#-week-10) | [Week 11](#-week-11)

---

## ⚙️ Setup Lokal

1. Pastikan server backend (`0241_API_DailyBakery`) sudah berjalan di `http://localhost:3000`.
2. Buka proyek ini di **Android Studio** dan lakukan **Gradle Sync**.
3. Konfigurasi `BASE_URL` pada `RetrofitClient.kt` menggunakan `http://10.0.2.2:3000/` untuk akses localhost dari Android Emulator.
4. Jalankan aplikasi pada Emulator (Android API 24+).

---

## 📌 Week 10

### Ringkasan Eksekutif Week 10

Pada Week 10, pengerjaan berfokus pada inisialisasi repositori proyek Android dan penyusunan dokumen **Software Requirements Specification (SRS) v1.0** untuk sistem pre-order DailyBakery, termasuk perancangan arsitektur, struktur navigasi, dan riwayat revisi dokumentasi.

**📜 Daftar Riwayat Commit — Week 10**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `05f76d9` | Initial commit |
| 2 | `216dd4b` | Add SRS revision history and Week 10 summary |
| 3 | `d4377d5` | Update navigation and content for Week 10 |

---

## 📌 Week 11

### Ringkasan Eksekutif Week 11

Pada Week 11, pengerjaan aplikasi Android **DailyBakery** mencakup persiapan fondasi proyek, konfigurasi jaringan, pembuatan model data sesuai skema backend & SRS, serta penyiapan layer koneksi API Retrofit:

1. **Konfigurasi Gradle, Manifest, & Resources**: Penambahan dependensi Retrofit, Gson Converter, Navigation Compose, dan ViewModel Compose pada `libs.versions.toml` & `app/build.gradle.kts`; penambahan izin `INTERNET` dan `usesCleartextTraffic="true"` di `AndroidManifest.xml`; serta pembuatan resource dasar di `strings.xml` dan `dimens.xml`.
2. **Pembuatan Data Model & Auth DTO**: Implementasi `User.kt` (`User`, `RegisterRequest`, `LoginRequest`, `LoginResponse`) dan `Product.kt` pada paket `data/model` yang selaras dengan skema PostgreSQL dan SRS.
3. **Konfigurasi Retrofit & Endpoint Auth**: Implementasi `RetrofitClient.kt` (`http://10.0.2.2:3000/`) dan `ApiService.kt` (endpoint `register`, `login`, `refreshToken`, `logout`) beserta response DTO pada paket `data/remote`.

**📜 Daftar Riwayat Commit — Week 11**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `b9647f4` | build: add internet permission, retrofit, and navigation in version catalog |
| 2 | `a8117c9` | feat: add base strings and dimens resources |
| 3 | `af2f007` | feat: create initial User and Product data models |
| 4 | `6cf3817` | docs: update README with SRS v1.0 and Week 11 progress |
| 5 | `1529e3e` | chore: konfigurasi gradle, manifest, strings, dan dimens |
| 6 | `c3a72c0` | feat: tambah data model User, Auth DTO, dan Product sesuai SRS |
| 7 | `10290e3` | feat: tambah konfigurasi RetrofitClient dan endpoint auth ApiService |