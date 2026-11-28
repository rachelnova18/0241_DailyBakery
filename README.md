# Laporan Riwayat Perubahan

**Proyek:** DailyBakery (`0241_DailyBakery`)  
**Backend API:** [0241_API_DailyBakery](https://github.com/rachelnova18/0241_API_DailyBakery)  
**Pengembang:** Rachel Nova Sari (20240140241)  
**Navigasi:** [SRS Revision History](#-srs-revision-history) | [Week 10](#-week-10) | [Week 11](#-week-11)

---

## 📄 SRS Revision History

Riwayat revisi dokumen **Software Requirement Specification (SRS)** proyek **DailyBakery**:

| Date | Version | Description | Author(s) |
| :--- | :---: | :--- | :--- |
| 18/11/2026 | 0.1 | Draft Version — Inisialisasi dokumen SRS dan penyusunan Bab 1 (Introduction) | Rachel Nova Sari |
| 19/11/2026 | 0.2 | Penyusunan Bab 2 (Overall Description), diagram arsitektur sistem, serta rancangan ERD & RAT | Rachel Nova Sari |
| 21/11/2026 | 0.3 | Penyusunan Bab 3 (System Features) — rincian 6 fitur utama dan kebutuhan fungsional (`REQ-1` s.d. `REQ-40`) | Rachel Nova Sari |
| 22/11/2026 | 0.4 | Penyusunan Bab 4 (External Interface Requirements), Bab 5 (Nonfunctional Requirements), Bab 6 (Other Requirements), dan Appendix A (Glossary) | Rachel Nova Sari |
| 24/11/2026 | 0.5 | Penyesuaian struktur dokumen sesuai template (pemindahan ERD & RAT ke Bab 6.1, format tabel Bab 3, dan kelengkapan singkatan Bab 1.6) | Rachel Nova Sari |
| 29/11/2026 | 1.0 | Finalisasi format tabel, kelengkapan dokumen SRS (`DailyBakery_SRS_0241`), dan pengumpulan SRS | Rachel Nova Sari |

---

## 📌 Week 10

### Ringkasan Eksekutif Week 10

Pada Week 10, pengerjaan proyek **DailyBakery** mencakup inisialisasi repositori GitHub dan penyusunan draf dokumen SRS:

1. **Inisialisasi Repositori GitHub (`0241_DailyBakery`)**: Pembuatan repositori proyek dan dokumentasi awal `README.md`.
2. **Penyusunan Draf Dokumen SRS**: Penyusunan draf SRS secara bertahap (versi `0.1` hingga `0.5`) beserta diagram arsitektur, ERD, dan RAT.

**📜 Daftar Riwayat Commit — Week 10**

| No | Hash Commit | Pesan Commit | Tanggal |
| :---: | :---: | :--- | :--- |
| 1 | `05f76d9` | Initial commit | Tue Nov 24 2026 +0700 |
| 2 | `216dd4b` | Add SRS revision history and Week 10 summary | Tue Nov 24 2026 +0700 |
| 3 | `d4377d5` | Update navigation and content for Week 10 | Sun Nov 29 2026 +0700 |

---

## 📌 Week 11

### Ringkasan Eksekutif Week 11

Pada Week 11, fokus pengerjaan adalah finalisasi dokumen SRS, pembangunan pondasi Backend API, dan persiapan struktur awal aplikasi Mobile Android:

1. **Finalisasi & Pengumpulan Dokumen SRS (`1.0`)**: Perapian format tabel, pengecekan kelengkapan spesifikasi (`DailyBakery_SRS_0241`), dan pengumpulan dokumen SRS.
2. **Inisialisasi Backend API (`0241_API_DailyBakery`)**: Setup Express.js, pembuatan skema database PostgreSQL (`users`, `products`, `po_schedules`), serta implementasi endpoint autentikasi (`register` & `login`). *(Detail riwayat commit tersedia di repositori Backend API).*
3. **Pondasi Aplikasi Mobile (`0241_DailyBakery`)**: Penambahan izin internet, konfigurasi dependensi Retrofit, Navigation Compose, dan ViewModel pada Gradle Version Catalog, pembuatan resource dasar (`strings.xml`, `dimens.xml`), serta pembuatan data model awal (`User` dan `Product`).

**📜 Daftar Riwayat Commit — Week 11**

| No | Hash Commit | Pesan Commit | Tanggal |
| :---: | :---: | :--- | :--- |
| 1 | `b9647f4` | build: add internet permission, retrofit, and navigation in version catalog | Sun Nov 29 2026 +0700 |
| 2 | `a8117c9` | feat: add base strings and dimens resources | Sun Nov 29 2026 +0700 |
| 3 | `af2f007` | feat: create initial User and Product data models | Sun Nov 29 2026 +0700 |