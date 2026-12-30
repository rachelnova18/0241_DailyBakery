# Laporan Riwayat Perubahan — Aplikasi Android

**Proyek:** DailyBakery (`0241_DailyBakery`)  
**Pengembang:** Rachel Nova Sari (20240140241)  
**Tech Stack:** Kotlin, Jetpack Compose, Material Design 3, Retrofit, Gson, Navigation Compose, MVVM  
**Backend API:** `0241_API_DailyBakery` (Node.js, Express.js, PostgreSQL)  
**Navigasi:** [Setup Lokal](#-setup-lokal) | [Week 9](#-week-9-8-14-november-2026) | [Week 10](#-week-10-15-21-november-2026) | [Week 11](#-week-11-22-28-november-2026) | [Week 12](#-week-12-29-november---5-desember-2026) | [Week 13](#-week-13-6-12-desember-2026) | [Week 14](#-week-14-13-20-desember-2026) | [Week 15-16](#-week-15-16-21-31-desember-2026)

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
| 08/11/2026 | 0.0.1 | Perumusan konsep aplikasi *DailyBakery* (sistem Pre-Order roti & pastry) dan pemetaan aktor (Admin & Pembeli) | Rachel Nova Sari |
| 10/11/2026 | 0.0.2 | Perancangan awal 6 entitas basis data (`users`, `products`, `po_schedules`, `orders`, `order_items`, `reviews`) dan relasinya | Rachel Nova Sari |
| 12/11/2026 | 0.0.3 | Pemetaan daftar fitur utama (CRUDS, JWT Auth, & Local File Storage) serta alur *Role-Based UI* | Rachel Nova Sari |
| 14/11/2026 | 0.0.4 | Persiapan template dokumen SRS (IEEE 830) dan lingkungan pengembangan (Android Studio, Node.js, PostgreSQL) | Rachel Nova Sari |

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

Pada Week 12, pengerjaan mencakup finalisasi revisi dokumen **SRS** sesuai masukan asisten dosen serta implementasi dan pengujian *end-to-end* modul **Autentikasi, Manajemen Sesi JWT, dan Role-Based Navigation** pada aplikasi Android **DailyBakery**:

1. **Model Data Lanjutan (`PoAndOrder.kt`)**: Pembuatan model data untuk entitas Jadwal Pre-Order (`PoSchedule`), Pesanan (`Order`, `OrderItem`), dan Ulasan (`Review`) agar selaras dengan 6 tabel basis data PostgreSQL.
2. **Manajemen Sesi & Interceptor JWT**: Implementasi `SessionManager.kt` berbasis **Jetpack DataStore Preferences** untuk menyimpan `access_token`, `refresh_token`, `role`, dan profil pengguna secara persisten, dilengkapi `AuthInterceptor.kt` (penyisipan header `Authorization: Bearer`) dan `TokenAuthenticator.kt` (pembaruan token otomatis saat HTTP `401`).
3. **Arsitektur MVVM (`AuthRepository` & `AuthViewModel`)**: Implementasi layer repository dan `StateFlow`-based `AuthViewModel` untuk menangani proses registrasi (`REQ-1`), login (`REQ-4`), logout (`REQ-6`), serta penanganan pesan error jaringan secara *fail-safe*.
4. **UI Jetpack Compose & Role-Based Routing (`NavGraph`)**: Pembuatan layar `SplashScreen`, `LoginScreen`, dan `RegisterScreen` berbasis **Material Design 3**, serta pengaturan navigasi otomatis berdasarkan peran pengguna (`ADMIN` ke `AdminDashboardScreen` dan `PEMBELI` ke `HomePoScreen`).
5. **Integrasi & Pengujian End-to-End**: Penyambungan `RetrofitClient` dan `MainActivity` dengan server backend Express (`0241_API_DailyBakery`) dan PostgreSQL (`dailybakery_db`), serta verifikasi alur registrasi, login, persistensi sesi, dan logout pada Android Emulator.

**📋 Progres SRS — Week 12**

| Tanggal | Versi | Deskripsi Progres | Penulis |
| :---: | :---: | :--- | :--- |
| 01/12/2026 | 0.7 | Revisi final SRS sesuai masukan asdos: pemisahan *In-Scope* & *Out-of-Scope* (Bab 1.4), penyelarasan *Audience* & *References* (Bab 1.3 & 1.5), perapian *Use Case Diagram* (Bab 2.2), pemisahan seluruh *Flow Diagram* per aksi/CRUDS (Bab 3.1–3.6), penyesuaian penomoran gambar, sinkronisasi ERD (*Crow's Foot*) dengan skema PostgreSQL, serta penghapusan visual diagram RAT | Rachel Nova Sari |

**📜 Daftar Riwayat Commit (Code) — Week 12**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `4cd4947` | feat: tambah model data PoSchedule, Order, OrderItem, dan Review sesuai SRS |
| 2 | `28df5da` | feat: implementasi SessionManager menggunakan Jetpack DataStore |
| 3 | `9b8d3fc` | feat: tambah AuthInterceptor dan TokenAuthenticator untuk auto-refresh JWT |
| 4 | `ea4884f` | buat AuthRepository dan AuthViewModel berbasis StateFlow |
| 5 | `d55d7af` | buat UI SplashScreen, LoginScreen, dan RegisterScreen dengan Material 3 |
| 6 | `f4262f2` | hubungkan RetrofitClient, MainActivity, dan Navigation Compose Role-Based UI |

---

## 📌 Week 13 (6-12 Desember 2026)

### Ringkasan Eksekutif Week 13

Pada Week 13, pengerjaan berfokus pada implementasi dan pengujian *end-to-end* modul **Katalog Produk** dan **Jadwal Pre-Order (PO)** secara penuh (CRUDS) untuk peran **Admin** maupun **Pembeli**:

1. **Integrasi API & Layer Repository (`ProductRepository` & `PoRepository`)**: Penambahan endpoint CRUD `products` dan `po_schedules` beserta parameter pencarian (*search*) dan filter kategori/status pada `ApiService.kt`, serta implementasi repository untuk mengelola komunikasi data ke backend Express & PostgreSQL.
2. **Layer ViewModel (`ProductViewModel` & `PoViewModel`)**: Implementasi state management berbasis `StateFlow` (`ProductUiState` dan `PoUiState`) lengkap dengan `ViewModelProvider.Factory` untuk menangani status *loading*, daftar data, pesan sukses, dan penanganan error.
3. **UI Pembeli (`HomePoScreen.kt`)**: Pembuatan layar utama pembeli berbasis **Material Design 3** yang menampilkan daftar **Jadwal Open PO Aktif** (horizontal), kolom **Pencarian Produk**, **Filter Kategori** (`FilterChip`), dan **Katalog Menu** beserta harga format Rupiah dan status ketersediaan.
4. **UI Admin (`AdminDashboardScreen.kt`)**: Pembuatan dashboard admin dengan 2 tab (**Kelola Produk** dan **Jadwal PO**), tombol *FloatingActionButton* (`+`), form dialog tambah/edit (`ProductFormDialog` & `PoFormDialog`), fitur pencarian, tombol hapus, serta notifikasi *Snackbar*.
5. **Integrasi Navigasi & Pengujian End-to-End**: Penambahan dependensi `material-icons-extended`, penyambungan `ProductViewModel`, `PoViewModel`, `HomePoScreen`, dan `AdminDashboardScreen` ke `NavGraph.kt` dan `MainActivity.kt`, serta verifikasi alur CRUD Admin dan tampilan Pembeli pada Android Emulator.

**📜 Daftar Riwayat Commit (Code) — Week 13**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `9bc769b` | buat ProductViewModel dan PoViewModel berbasis StateFlow |
| 2 | `0c4bddc` | tambah endpoint, repository, dan konfigurasi koneksi Produk & Jadwal PO |
| 3 | `13fa080` | buat HomePoScreen, AdminDashboardScreen, dan integrasi NavGraph & MainActivity |

---

## 📌 Week 14 (13-20 Desember 2026)

### Ringkasan Eksekutif Week 14

Pada Week 14, pengerjaan berfokus pada implementasi dan pengujian *end-to-end* modul **Keranjang Belanja, Checkout Pesanan, Riwayat Pesanan Pembeli, Manajemen Pesanan Admin, serta Unggah & Verifikasi Bukti Pembayaran**:

1. **Integrasi API & Layer Repository (`OrderRepository` & `ApiService`)**: Penambahan endpoint pesanan (`createOrder`, `getMyOrders`, `getAllOrders`, `updateOrderStatus`) serta endpoint `@Multipart` (`POST /api/orders/{id}/payment-proof`) untuk mengunggah foto bukti pembayaran, disertai penanganan error jaringan yang ramah pengguna.
2. **Layer ViewModel (`OrderViewModel`)**: Implementasi state management keranjang belanja, *checkout*, riwayat pesanan, pembaruan status pesanan, serta konversi `Uri` gambar galeri menjadi file *multipart* untuk dikirim ke server backend.
3. **UI Pembeli (`CartScreen` & `OrderHistoryScreen`)**: Pembuatan layar keranjang belanja dan *checkout* yang terintegrasi dengan `HomePoScreen`, serta layar riwayat pesanan yang dilengkapi tombol **Upload Bukti Bayar**, pratinjau foto berbasis **Coil Compose**, dan notifikasi *Snackbar*.
4. **UI Admin (`AdminOrdersTab` & `AdminDashboardScreen`)**: Integrasi tab **Pesanan** pada dashboard admin lengkap dengan *FilterChip* status pesanan, tampilan foto bukti pembayaran pembeli, dan tombol aksi cepat (`Verifikasi & Proses`, `Tolak`, `Siap Diambil`, `Selesaikan`).
5. **Konfigurasi Dependensi & Perbaikan Kompatibilitas**: Penambahan library `coil-compose` untuk pemuatan gambar, pembaruan properti `request` dan `priorResponse` pada `TokenAuthenticator.kt` agar kompatibel dengan OkHttp 4, serta penyelarasan tema dan navigasi (`NavGraph.kt` & `MainActivity.kt`).

**📜 Daftar Riwayat Commit (Code) — Week 14**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `7017c67` | chore: add coil-compose dependency for image loading |
| 2 | `a522d2d` | fix: update deprecated okhttp request and priorResponse properties |
| 3 | `c1e0eb4` | docs: add base url comment for adb reverse setup |
| 4 | `9a4732b` | refactor: simplify user-friendly network error messages |
| 5 | `1635074` | feat: add multipart uploadPaymentProof endpoint |
| 6 | `6e6e303` | feat: implement uploadPaymentProof in OrderRepository |
| 7 | `ee28bf4` | feat: add uploadPaymentProof logic in OrderViewModel |
| 8 | `a9a6ffc` | feat: add payment proof upload button and preview in OrderHistoryScreen |
| 9 | `fb7ac9a` | feat: display customer payment proof image in AdminOrdersTab |
| 10 | `c96ab4d` | style: update app theme configuration |
| 11 | `afe09da` | feat: update OrderDto model fields |
| 12 | `55711a0` | ui: update SplashScreen layout and flow |
| 13 | `a43adb7` | ui: update LoginScreen layout and validation |
| 14 | `49dba31` | ui: update RegisterScreen layout and validation |
| 15 | `30298e7` | ui: update HomePoScreen with cart and PO schedule integration |
| 16 | `28ad230` | ui: update CartScreen checkout flow |
| 17 | `5f2492c` | ui: integrate AdminOrdersTab in AdminDashboardScreen |
| 18 | `53c8aa1` | feat: update NavGraph routes for order and admin flows |
| 19 | `ea14137` | feat: update MainActivity entry setup |

---

## 📌 Week 15-16 (21-31 Desember 2026)

### Ringkasan Eksekutif Week 15-16

Pada Week 15-16, pengerjaan berfokus pada finalisasi seluruh modul aplikasi Android **DailyBakery**, mencakup penyempurnaan antarmuka visual, fitur upload foto produk, layar detail produk, modul ulasan produk, penyimpanan struk offline, serta pengujian *end-to-end* pada emulator:

1. **Tema, Tipografi, & Aset Visual**: Pembaruan palet warna dan tema Material Design 3 (`Color.kt`, `Theme.kt`), pembaruan tipografi (`Type.kt`), serta penambahan aset gambar `hero_bakery.jpg` dan `logo_croissant.png`.
2. **Jaringan, Autentikasi, & Navigasi**: Pembaruan `RetrofitClient.kt`, `ApiService.kt` (termasuk dukungan upload foto produk), `SessionManager.kt`, `AuthInterceptor.kt`, `TokenAuthenticator.kt`, `AuthRepository.kt`, `AuthViewModel.kt`, serta penyesuaian alur pada `SplashScreen.kt`, `MainActivity.kt`, `LoginScreen.kt`, `RegisterScreen.kt`, dan `NavGraph.kt`.
3. **Upload Foto Produk, Detail Produk, & Jadwal PO**: Penambahan dukungan upload foto produk pada `ProductRepository.kt`, `ProductViewModel.kt`, dan `AdminDashboardScreen.kt` (beserta perbaikan reset filter `kategori = "ALL"` di dashboard admin agar seluruh produk tetap tampil setelah filter dari beranda pembeli), pembaruan `PoRepository.kt` & `PoViewModel.kt`, serta penambahan layar **`ProductDetailScreen.kt`**.
4. **Penyempurnaan Beranda, Keranjang, & Alur Pesanan**: Pembaruan `OrderRepository.kt`, `OrderViewModel.kt`, `CartScreen.kt`, `OrderHistoryScreen.kt`, dan `AdminOrdersTab.kt`, serta penambahan komponen **`FloatingCartBar`** di `HomePoScreen.kt` yang menampilkan jumlah item dan total harga keranjang di atas *bottom bar* menuju layar checkout.
5. **Modul Ulasan Produk**: Penambahan model data `ReviewDto.kt`, repositori `ReviewRepository.kt`, `ReviewViewModel.kt`, dialog ulasan `ReviewDialog.kt`, serta layar `ProductReviewsScreen.kt` untuk menampilkan, menambah, mengubah, dan menghapus ulasan produk.
6. **Penyimpanan Struk Offline (`.txt`)**: Penambahan `ReceiptStorageHelper.kt` dan `SavedReceiptsScreen.kt` untuk menyimpan salinan nota pesanan berformat `.txt` secara lokal ke direktori `receipts` serta menampilkan daftar dan isi struk tanpa koneksi internet.

**📜 Daftar Riwayat Commit (Code) — Week 15-16**

| No | Hash Commit | Pesan Commit |
| :---: | :---: | :--- |
| 1 | `590948d` | Memperbarui palet warna dan tema aplikasi DailyBakery |
| 2 | `cfc5a68` | Memperbarui konfigurasi tipografi aplikasi |
| 3 | `ef31cc9` | Menambahkan aset gambar hero banner dan logo croissant |
| 4 | `1c330aa` | Memperbarui konfigurasi Retrofit dan endpoint API termasuk upload foto produk |
| 5 | `f5380e6` | Memperbarui manajemen sesi pengguna |
| 6 | `822d98d` | Memperbarui interceptor autentikasi dan auto-refresh token |
| 7 | `46c9612` | Memperbarui repositori dan ViewModel autentikasi |
| 8 | `5323513` | Memperbarui layar splash dan konfigurasi MainActivity |
| 9 | `72f76bd` | Memperbarui layar login dan registrasi |
| 10 | `4f912af` | Memperbarui alur navigasi antar layar |
| 11 | `622d999` | Menambahkan dukungan upload foto produk di repositori dan ViewModel |
| 12 | `8550eb5` | Memperbarui repositori dan ViewModel jadwal PO |
| 13 | `9d0ba23` | Menambahkan layar detail produk |
| 14 | `3cde5e4` | Memperbarui repositori dan ViewModel pesanan |
| 15 | `4d5a403` | Menambahkan FloatingCartBar dan penyesuaian beranda pembeli |
| 16 | `50a4eba` | Memperbarui layar keranjang dan alur checkout |
| 17 | `116e2fb` | Memperbarui layar riwayat pesanan dan upload bukti bayar |
| 18 | `d3b46e4` | Menambahkan upload foto produk dan reset filter di dashboard admin |
| 19 | `4b1efc4` | Memperbarui tab kelola pesanan admin |
| 20 | `2f2024f` | Menambahkan model data dan repositori ulasan produk |
| 21 | `c7f8e37` | Menambahkan ViewModel ulasan produk |
| 22 | `3bac162` | Menambahkan dialog dan layar ulasan produk |
| 23 | `2ff6f22` | Menambahkan penyimpanan dan layar struk offline |