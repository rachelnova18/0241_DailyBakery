# Laporan Riwayat Perubahan — Aplikasi Android

**Proyek:** DailyBakery (`0241_DailyBakery`)  
**Pengembang:** Rachel Nova Sari (20240140241)  
**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, Retrofit, Gson, Navigation Compose, MVVM  
**Backend API:** `0241_API_DailyBakery` (Node.js, Express.js, PostgreSQL)  
**Navigasi:** [Setup Lokal](#-setup-lokal) | [Week 9](#-week-9-8-14-november-2026) | [Week 10](#-week-10-15-21-november-2026) | [Week 11](#-week-11-22-28-november-2026) | [Week 12](#-week-12-29-november---5-desember-2026)

---

## ⚙️ Setup Lokal

1. Pastikan server backend (`0241_API_DailyBakery`) sudah berjalan di `http://localhost:3000`.
2. Buka proyek ini di **Android Studio** dan lakukan **Gradle Sync**.
3. Konfigurasi `BASE_URL` pada `RetrofitClient.kt` menggunakan `http://10.0.2.2:3000/` untuk akses localhost dari Android Emulator.
4. Jalankan aplikasi pada Emulator (Android API 24+).

---

## 📌 Week 9 (8-14 November 2026)

### Ringkasan Eksekutif Week 9

Pada Week 9, pengerjaan berfokus pada tahap inisiasi dan perancangan awal proyek **DailyBakery** (belum ada *commit* kode pada repositori), mencakup perumusan konsep sistem *Pre-Order* roti & pastry, pemetaan dua peran pengguna (Admin & Pembeli), perancangan awal 6 entitas basis data, serta persiapan draf awal dokumen SRS.

**📋 Progres SRS & Perancangan — Week 9**

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :---: | :---: | :--- | :--- |
| 08/11/2026 | 0.1-init | Perumusan konsep aplikasi *DailyBakery* (sistem Pre-Order roti & pastry) dan pemetaan aktor (Admin & Pembeli) | Rachel Nova Sari |
| 10/11/2026 | 0.1-init | Perancangan awal 6 entitas basis data (`users`, `products`, `po_schedules`, `orders`, `order_items`, `reviews`) dan relasinya | Rachel Nova Sari |
| 12/11/2026 | 0.1-init | Pemetaan daftar fitur utama (CRUDS, JWT Auth, & Local File Storage) serta alur *Role-Based UI* | Rachel Nova Sari |
| 14/11/2026 | 0.1-init | Persiapan template dokumen SRS (IEEE 830) dan lingkungan pengembangan (Android Studio, Node.js, PostgreSQL) | Rachel Nova Sari |

---

## 📌 Week 10 (15-21 November 2026)

### Ringkasan Eksekutif Week 10

Pada Week 10, pengerjaan berfokus pada inisialisasi repositori proyek Android dan penyusunan draf dokumen **Software Requirements Specification (SRS)** Bab 1 hingga Bab 3, mencakup ruang lingkup sistem, arsitektur, rancangan awal basis data, dan rincian 6 fitur utama (`REQ-1` s.d. `REQ-40`).

**📋 Progres SRS — Week 10**

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :---: | :---: | :--- | :--- |
| 18/11/2026 | 0.1 | Draft Version — penyusunan Bab 1 (*Introduction*) | Rachel Nova Sari |
| 19/11/2026 | 0.2 | Penyusunan Bab 2 (*Overall Description*), diagram arsitektur sistem, serta rancangan awal ERD & RAT | Rachel Nova Sari |
| 21/11/2026 | 0.3 | Penyusunan Bab 3 (*System Features*) — rincian 6 fitur utama dan kebutuhan fungsional (`REQ-1` s.d. `REQ-40`) | Rachel Nova Sari |

**📜 Daftar Riwayat Commit (Code) — Week 10**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `05f76d9` | Initial commit |
| 2 | `216dd4b` | Add SRS revision history and Week 10 summary |
| 3 | `d4377d5` | Update navigation and content for Week 10 |

---

## 📌 Week 11 (22-28 November 2026)

### Ringkasan Eksekutif Week 11

Pada Week 11, pengerjaan mencakup penyelesaian Bab 4–6 dan diagram UML pada dokumen **SRS**, serta persiapan fondasi proyek Android **DailyBakery**, konfigurasi jaringan, pembuatan model data sesuai skema backend, dan penyiapan layer koneksi API Retrofit:

1. **Konfigurasi Gradle, Manifest, & Resources**: Penambahan dependensi Retrofit, Gson Converter, Navigation Compose, dan ViewModel Compose pada `libs.versions.toml` & `app/build.gradle.kts`; penambahan izin `INTERNET` dan `usesCleartextTraffic="true"` di `AndroidManifest.xml`; serta pembuatan resource dasar di `strings.xml` dan `dimens.xml`.
2. **Pembuatan Data Model & Auth DTO**: Implementasi `User.kt` (`User`, `RegisterRequest`, `LoginRequest`, `LoginResponse`) dan `Product.kt` pada paket `data/model` yang selaras dengan skema PostgreSQL dan SRS.
3. **Konfigurasi Retrofit & Endpoint Auth**: Implementasi `RetrofitClient.kt` (`http://10.0.2.2:3000/`) dan `ApiService.kt` (endpoint `register`, `login`, `refreshToken`, `logout`) beserta response DTO pada paket `data/remote`.

**📋 Progres SRS — Week 11**

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :---: | :---: | :--- | :--- |
| 22/11/2026 | 0.4 | Penyusunan Bab 4 (*External Interface Requirements*), Bab 5 (*Nonfunctional Requirements*), Bab 6 (*Other Requirements*), dan Appendix A (*Glossary*) | Rachel Nova Sari |
| 24/11/2026 | 0.5 | Penyesuaian struktur dokumen sesuai template (pemindahan ERD & RAT ke Bab 6.1, format tabel Bab 3, dan kelengkapan singkatan Bab 1.6) | Rachel Nova Sari |
| 25/11/2026 | 0.6 | Penambahan Use Case Diagram (Bab 2.2) serta Flow Diagram dan Activity Diagram (Bab 3.1 s.d. 3.6) | Rachel Nova Sari |

**📜 Daftar Riwayat Commit (Code) — Week 11**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `b9647f4` | build: add internet permission, retrofit, and navigation in version catalog |
| 2 | `a8117c9` | feat: add base strings and dimens resources |
| 3 | `af2f007` | feat: create initial User and Product data models |
| 4 | `6cf3817` | docs: update README with SRS v1.0 and Week 11 progress |
| 5 | `1529e3e` | chore: konfigurasi gradle, manifest, strings, dan dimens |
| 6 | `c3a72c0` | feat: tambah data model User, Auth DTO, dan Product sesuai SRS |
| 7 | `10290e3` | feat: tambah konfigurasi RetrofitClient dan endpoint auth ApiService |

---

## 📌 Week 12 (29 November - 5 Desember 2026)

### Ringkasan Eksekutif Week 12

Pada Week 12, pengerjaan berfokus pada finalisasi revisi dokumen **SRS** sesuai masukan asisten dosen serta lanjutan implementasi fitur aplikasi Android **DailyBakery** (autentikasi, manajemen sesi JWT, UI Jetpack Compose, dan integrasi CRUDS).

**📋 Progres SRS — Week 12**

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :---: | :---: | :--- | :--- |
| 01/12/2026 | 0.7 | Revisi final SRS sesuai masukan asdos: pemisahan *In-Scope* & *Out-of-Scope* (Bab 1.4), penyelarasan *Audience* & *References* (Bab 1.3 & 1.5), perapian *Use Case Diagram* (Bab 2.2), pemisahan seluruh *Flow Diagram* per aksi/CRUDS (Bab 3.1–3.6), penyesuaian penomoran gambar, sinkronisasi ERD (*Crow's Foot*) dengan skema PostgreSQL, serta penghapusan visual diagram RAT | Rachel Nova Sari |

**📜 Daftar Riwayat Commit (Code) — Week 12**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `xxxxxxx` | docs: update README dan revisi final SRS Week 12 |
| 2 | `xxxxxxx` | *(Tambahkan commit code Week 12 setelah di-push)* |
