# Product Requirements Document (PRD)
# CodeBloom — Quiz Coding Builder (Android)

> [!IMPORTANT]
> **Dokumen Panduan Resmi Proyek UAS Pemrograman Mobile (Tim 7 Orang)**
> - **Nama Aplikasi:** CodeBloom — Quiz Coding Builder
> - **Platform Target:** Android (Android Studio · Kotlin · Material Design 3 · Min SDK 24 / Android 7.0)
> - **Desain & Prototype Figma:** [CodeBloom — Quiz Coding Builder (Android UI · 24 Layar Interaktif)](https://www.figma.com/design/EhVJFTWlf3QYI5iTpgM9GR/CodeBloom---Quiz-Coding-Builder--Android-UI-?node-id=0-1&p=f&t=bSD5DKg4iPVn4d3d-0)
> - **Status Dokumen:** Final v1.5 (Updated 3 Des 2026 — Daftar Nama 7 Anggota, Peta Lengkap Posisi File per Anggota, Sinkron Package `com.example.codebloom`, Checklist Progres Tahap 0 & 1, Panduan PR & Merge GitHub)

---

## 1. Ringkasan Eksekutif & Konsep Produk

### 1.1 Latar Belakang & Masalah
Belajar dasar pemrograman (variabel, percabangan, perulangan, OOP, dan dasar Android) sering terasa monoton jika hanya berupa soal pilihan ganda berbasis teks biasa. Mahasiswa pemula membutuhkan **umpan balik visual instan (*instant visual feedback*)** yang menyenangkan agar termotivasi menyelesaikan latihan soal secara konsisten.

### 1.2 Solusi: CodeBloom
**CodeBloom** adalah aplikasi kuis pemrograman Kotlin & Android berbasis *gamification* dengan mekanisme **Progressive Visual Builder**:
- **Setiap jawaban benar** akan **menumbuhkan atau merakit bagian baru** dari objek visual secara bertahap (Tahap 1 → 2 → 3 → 4 → 5 Sempurna).
- **Setiap jawaban salah** mengurangi **1 nyawa (dari maksimal 3 nyawa ❤️❤️❤️)** dan memicu umpan balik getar/efek kerusakan ringan. Jika nyawa habis (**salah 3 kali**), objek akan **runtuh/rusak/korslet** dan pemain diarahkan ke layar evaluasi lengkap dengan pembahasan jawaban agar bisa belajar sebelum mengulang stage.
- Aplikasi mendukung **multi-akun lokal (Daftar & Login)** sehingga progres XP, streak, koleksi galeri, dan riwayat kuis tersimpan terpisah untuk setiap akun pengguna secara *offline-first* (menggunakan Room Database).

### 1.3 Tema 3 Bab Pembelajaran
| Bab | Judul Materi | Objek Visual | Tahap 1 | Tahap 2 | Tahap 3 | Tahap 4 | Tahap 5 (Victory) | Kondisi Gagal (Salah 3x) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Bab 1** | Dasar Pemrograman Kotlin (Variabel, String, Boolean, List) | **Bunga Matahari** | Pot & Tanah | +Batang | +Daun | +Kuncup | **Bunga Mekar Sempurna** | **Bunga Runtuh / Layu** |
| **Bab 2** | Kondisi & Perulangan (`if-else`, `for`, `until`, `while`) | **Roket Luar Angkasa** | Mesin & Pad | +Badan Roket | +Sayap | +Kepala & Kaca | **Roket Siap Meluncur** | **Roket Gagal / Rusak** |
| **Bab 3** | OOP Kotlin & Dasar Android (`data class`, `open`, Lifecycle, Null Safety) | **Robot Mini OOP** | Kaki Robot | +Badan & Inti | +Tangan | +Kepala & Visor | **Robot Aktif Sempurna** | **Robot Korslet / Lepas** |

### 1.4 Batasan Ruang Lingkup (*Scope*)
- **Termasuk dalam Scope (*In-Scope*):**
  1. Autentikasi akun lokal (**Daftar Akun**, **Login**, **Auto-Login Session**, **Logout**).
  2. **Beranda (Home)** dengan kartu lanjutkan belajar, ringkasan akurasi/XP/koleksi, dan pintasan tema rakitan.
  3. **Peta Level & Materi** untuk memilih Bab 1, Bab 2, dan Bab 3 beserta status terkunci/terbuka/selesai.
  4. **Gameplay Kuis Interaktif** dengan tampilan objek progresif 5 tahap, snippet kode bergaya editor gelap, 4 opsi jawaban A–D, indikator 3 nyawa, dan skor XP real-time.
  5. **Layar Victory (Sempurna)** dan **Layar Gagal (Runtuh/Rusak/Korslet)** lengkap dengan evaluasi & pembahasan soal terakhir untuk ketiga bab.
  6. **Galeri Koleksi** (*halaman khusus terpisah*) dengan filter (`Semua`, `Selesai`, `Proses`, `Terkunci`) dan lencana *Perfect*.
  7. **Profil Akun** (*halaman khusus terpisah*) berisi identitas akun, statistik pribadi, **Riwayat Kuis Terakhir** (offline lokal), toggle **Efek Suara & Getaran (Haptic)**, dan tombol **Keluar dari Akun (Logout)**.
- **Di Luar Scope (*Out-of-Scope* — Keputusan Final Tim):**
  - ❌ **Tidak ada Papan Peringkat Kelas (*Leaderboard*) / Firebase Live Ranking** (dihapus agar aplikasi 100% fokus pada pembelajaran mandiri, ringan, dan tidak bergantung pada koneksi server online).
  - ❌ **Galeri Koleksi dan Profil Akun tidak digabung** — keduanya berdiri sebagai dua tab navigasi dan dua halaman terpisah.
  - ❌ Tidak ada pembayaran/in-app purchase, iklan, atau sistem sosial/chat antar pengguna.

---

## 2. Alur Pengguna (*User Flow*) & Mekanisme Gameplay

### 2.1 Diagram Alur Aplikasi Lengkap

```mermaid
flowchart TD
    Start(["Buka Aplikasi CodeBloom"]) --> CheckSession{"Session Login Aktif?"}
    CheckSession -- "Tidak" --> Login["01 · Login Akun"]
    CheckSession -- "Ya (Auto-Login)" --> Home["03 · Beranda (Home)"]

    Login -- "Klik Daftar" --> Register["02 · Daftar Akun"]
    Register -- "Validasi Sukses & Simpan Akun" --> Home
    Login -- "Email & Password Cocok" --> Home

    Home --> NavMap["04 · Peta Materi"]
    Home --> NavGallery["05 · Galeri Koleksi"]
    Home --> NavProfile["06 · Profil Akun"]
    NavProfile -- "Klik Logout" --> Login

    NavMap -- "Pilih Bab 1 / 2 / 3" --> Stage1["Stage 1: Objek Dasar (Pot / Mesin / Kaki)"]
    Stage1 -- "Jawab Benar (+100 XP)" --> Stage2["Stage 2: +Batang / +Badan"]
    Stage2 -- "Jawab Benar (+100 XP)" --> Stage3["Stage 3: +Daun / +Sayap / +Tangan"]
    Stage3 -- "Jawab Benar (+100 XP)" --> Stage4["Stage 4: +Kuncup / +Kepala"]
    Stage4 -- "Jawab Benar (+200 XP Bonus)" --> Victory["Stage 5 · Victory (Objek Sempurna & Masuk Galeri)"]

    Stage1 & Stage2 & Stage3 & Stage4 -- "Jawab Salah (-1 Nyawa)" --> CheckLives{"Nyawa Tersisa > 0?"}
    CheckLives -- "Ya (Efek Getar & Koreksi)" --> RetryQ["Tetap di Stage / Lanjut Soal"]
    CheckLives -- "Tidak (0/3 Nyawa)" --> Failed["Layar Gagal (Runtuh / Rusak / Korslet + Pembahasan)"]

    Failed -- "Ulangi Stage & Rakit Ulang" --> Stage1
    Failed -- "Kembali ke Peta Materi" --> NavMap
    Victory -- "Lanjut Bab Berikutnya" --> NavMap
    Victory -- "Lihat Galeri Koleksi" --> NavGallery
```

### 2.2 Aturan Mekanisme Gameplay & Skoring
1. **Jumlah Soal per Bab:**
   - Pada mode simulasi demo & inti stage, setiap bab terdiri dari **4–5 soal progresif** (di Figma dipetakan sebagai 4 langkah soal aktif dari Tahap 1 → Tahap 2 → Tahap 3 → Tahap 4 → Tahap 5 Victory). Dalam implementasi Android, bank soal `questions.json` disiapkan **10–15 soal per bab** (total **30–45 soal**), dan setiap sesi bermain mengambil 5 soal berurutan (atau 4 soal inti + 1 soal final) untuk menggerakkan animasi dari Tahap 1 hingga Tahap 5.
2. **Sistem Nyawa (*Health / Integrity*):**
   - Setiap memulai sesi bab, pengguna mendapat **3 nyawa (`❤️❤️❤️`)**.
   - Jika jawaban **benar**: nyawa tetap, skor bertambah **+100 XP** per tahap (total **+500 XP** saat menuntaskan bab dengan bonus penyelesaian), objek beranimasi bertambah 1 bagian, dan muncul toast/banner sukses + efek suara *chime*.
   - Jika jawaban **salah**: nyawa berkurang 1 (`❤️` menjadi abu-abu), layar/objek bergetar (*shake animation* + haptic vibration), tombol jawaban yang salah berwarna merah, dan jawaban benar disorot hijau singkat agar pengguna tahu kesalahannya.
   - Jika **nyawa mencapai `0 / 3`** (salah 3 kali dalam satu sesi): sesi langsung berakhir ke layar **Gagal (`B1-X` / `B2-X` / `B3-X`)**, objek ditampilkan hancur/runtuh/korslet, dan tampil **Kartu Evaluasi Jawaban Terakhir** berisi perbandingan *Jawabanmu* vs *Jawaban Benar* beserta *Pembahasan singkat*.
3. **Sistem Buka Kunci (*Unlock*) & Lencana *Perfect*:**
   - Saat akun baru dibuat, **Bab 1 (Bunga Matahari)** langsung **Terbuka**.
   - Menyelesaikan **Bab 1** otomatis membuka **Bab 2 (Roket Luar Angkasa)** dan menyimpan Bunga Matahari ke **Galeri Koleksi**.
   - Menyelesaikan **Bab 2** otomatis membuka **Bab 3 (Robot Mini OOP)** dan menyimpan Roket ke **Galeri Koleksi**.
   - Menyelesaikan bab dengan **sisa nyawa penuh (`3 / 3`, akurasi 100%)** menganugerahkan lencana emas:
     - Bab 1: **Lencana Perfect Bloom**
     - Bab 2: **Lencana Perfect Launch**
     - Bab 3: **Lencana Master Builder**
   - Setiap sesi selesai (baik Victory maupun Gagal) otomatis dicatat ke tabel **`quiz_history`** dan tampil di halaman **Profil Akun → Riwayat Kuis Terakhir**.

---

## 3. Spesifikasi Fungsional Rinci (*Functional Requirements*)

### FR-01: Autentikasi Akun & Manajemen Sesi (`01 · Login` & `02 · Daftar Akun`)
- **Daftar Akun (`02`):**
  - Input: **Nama Lengkap**, **Email**, **Password**, **Konfirmasi Password**.
  - Validasi *real-time*:
    - Nama Lengkap tidak boleh kosong (min. 2 karakter).
    - Format Email valid (mengandung `@` dan domain) serta belum terdaftar di tabel `users`.
    - Password minimal **6 karakter**.
    - Konfirmasi Password harus **sama persis** dengan Password.
  - Indikator checklist hijau (*Format email valid*, *Password minimal 6 karakter & cocok*) aktif ketika kondisi terpenuhi.
  - Password disimpan dalam bentuk **hash (SHA-256 + salt)**, tidak pernah disimpan *plain text*.
  - Setelah berhasil daftar, sistem membuat record progres awal (Bab 1 terbuka, Bab 2 & 3 terkunci), menyimpan `active_user_id` di `DataStore`/`SharedPreferences`, lalu langsung masuk ke **Beranda**.
- **Login Akun (`01`):**
  - Input: **Email** & **Password**.
  - Memverifikasi email dan hash password ke Room Database. Jika salah, tampilkan pesan error yang jelas (*"Email atau password tidak cocok"*).
  - Fitur **Auto-Login**: saat aplikasi dibuka ulang dan `active_user_id` tersimpan, langsung diarahkan ke **Beranda (`03`)**.

### FR-02: Beranda / Home (`03 · Beranda`)
- Header menyapa nama pengguna yang sedang login (`Halo, [Nama]!`), menampilkan level & total XP, serta badge **Streak Harian** (contoh: `🔥 5 Hari`).
- **Hero Card "Sedang Dirakit":** menampilkan bab terakhir yang aktif/sedang dikerjakan, progress bar tahap saat ini, dan tombol CTA utama **`Lanjutkan Kuis`**.
- **3 Kartu Ringkasan Statistik:** `Akurasi (%)`, `Total Skor (XP)`, dan `Koleksi (x/3)`.
- **Pilih Tema Rakitan:** 3 kartu cepat (Bunga · Roket · Robot) yang menampilkan status (`Aktif`, `Terbuka`, `Terkunci`) dan dapat diklik untuk langsung menuju bab terkait atau Peta Materi.
- **Bottom Navigation Bar (3 Tab Utama):** `Beranda`, `Galeri`, `Profil`.

### FR-03: Peta Level & Materi (`04 · Peta Level & Materi`)
- Menampilkan 3 kartu bab secara vertikal dengan ikon objek, judul materi, ringkasan topik, progres tahap (`Tahap X/5`), dan status badge:
  - **Bab 1 (Bunga Matahari):** Status `LANJUTKAN` / `SELESAI`.
  - **Bab 2 (Roket Luar Angkasa):** Status `MULAI` (jika Bab 1 selesai) atau `TERKUNCI`.
  - **Bab 3 (Robot Mini OOP):** Status `MULAI` (jika Bab 2 selesai) atau `TERKUNCI`.
- Menyertakan banner tips *"Tips Meraih Lencana Perfect Bloom"* di bagian bawah.
- Mengklik bab yang terkunci menampilkan *Snackbar/Toast* informasi syarat buka kunci (*"Selesaikan Bab sebelumnya terlebih dahulu"*).

### FR-04: Halaman Gameplay Kuis & Progressive Builder (`B1-1..4`, `B2-1..4`, `B3-1..4`)
- **Top Bar Kuis:** tombol Back (konfirmasi keluar ke Peta Materi), judul bab & nomor soal (`Bab X • Soal Y / 5`), indikator **3 Nyawa (`❤️❤️❤️`)**, dan counter **XP sesi**.
- **Stage Visual Canvas Card:**
  - Label tahap saat ini (`Tahap 1/5 • Pot & Tanah`, dst.) dan chip target berikutnya (`Berikutnya: +Batang` atau `Final: Mekar Penuh!`).
  - **Custom Visual Builder View (`BuilderStageView`)** yang merender vektor objek sesuai tahap aktif dengan animasi transisi saat bagian baru muncul (scale + fade + bounce).
  - Pill status progres di bagian bawah kanvas (*"✓ Batang berhasil tumbuh! Lanjut ke Daun"*).
- **Kartu Potongan Kode (*Code Snippet Card*):**
  - Latar gelap (`#111827`), label kategori topik di atas (`KOTLIN DASAR • VARIABEL`), dan teks kode menggunakan font monospace **`Roboto Mono`** agar rapi dan mudah dibaca.
- **Teks Pertanyaan & 4 Tombol Opsi (`A`, `B`, `C`, `D`):**
  - Menggunakan komponen seragam (`QuizOption`) dengan badge huruf di kiri dan isi jawaban di kanan.
  - Memiliki 4 visual state: `default`, `hover/pressed`, `correct` (hijau), dan `wrong` (merah).
  - Footer pengingat singkat: *"Pilih jawaban yang benar untuk merakit bagian berikutnya • Salah 3x = Rusak!"*

### FR-05: Layar Victory & Layar Gagal (`B1-5/X`, `B2-5/X`, `B3-5/X`)
- **Layar Victory (`B1-5`, `B2-5`, `B3-5`):**
  - Hero card berwarna gelap (Forest Dark / Space Navy) menampilkan 3 bintang emas, judul perayaan (*"BUNGA MEKAR SEMPURNA!"*, *"ROKET SIAP MELUNCUR!"*, *"ROBOT AKTIF SEMPURNA!"*), ilustrasi objek tahap 5 lengkap dengan efek kilau/api/sinyal, dan badge lencana *Perfect*.
  - 3 kartu ringkasan sesi: `+500 Skor XP`, `Akurasi`, dan `Nyawa Sisa`.
  - Kotak notifikasi koleksi masuk Galeri & bab berikutnya terbuka.
  - Tombol CTA utama (**`Lanjut Bab 2 / 3`** atau **`Lihat Galeri Koleksi`** pada Bab 3) dan tombol sekunder (**`Lihat Galeri Koleksi`** / **`Kembali ke Beranda`**).
- **Layar Gagal (`B1-X`, `B2-X`, `B3-X`):**
  - Hero card bernuansa merah lembut (`#FEE2E2`) dengan badge peringatan `NYAWAKETAHANAN HABIS • SALAH 3x` dan ilustrasi objek rusak/runtuh/korslet.
  - **Kartu Evaluasi Jawaban Terakhir:** menampilkan pilihan salah pengguna (kotak merah), pilihan jawaban yang benar (kotak hijau), dan penjelasan materi 2 baris.
  - Tombol CTA **`Ulangi Stage & Rakit Ulang`** (reset nyawa ke 3 dan mulai dari Stage 1 bab tersebut) serta tombol sekunder **`Kembali ke Peta Materi`**.

### FR-06: Galeri Koleksi (`05 · Galeri Koleksi` — Halaman Terpisah)
- Header & banner ringkasan koleksi (`Taman & Koleksi Rakitan`, jumlah selesai/berjalan/terkunci, dan jumlah lencana *Perfect*).
- **Filter Chips interaktif:** `Semua`, `Selesai`, `Proses`, `Terkunci`.
- Daftar kartu objek koleksi untuk Bunga Matahari, Roket Luar Angkasa, dan Robot Mini OOP dengan thumbnail vektor kondisi terakhirnya, progress status, dan klik untuk membuka detail atau langsung memainkan/mengulang bab tersebut.

### FR-07: Profil Akun & Riwayat Kuis (`06 · Profil Akun` — Halaman Terpisah)
- Kartu identitas pengguna: avatar inisial/ikon, **Nama Lengkap**, **Email**, serta **Level & Total XP**.
- 3 kartu metrik pribadi: **Akurasi Keseluruhan**, **Total Soal Dijawab**, dan **Streak Harian**.
- **Riwayat Kuis Terakhir (Offline Room DB):** daftar percobaan kuis terakhir (nama bab, status selesai/gagal, XP diperoleh) — **menggantikan Papan Peringkat Kelas**.
- **Pengaturan Cepat:** Switch toggle **Efek Suara & Getaran (Haptic)** (disimpan di preferensi lokal).
- Tombol **`Keluar dari Akun (Logout)`** berwarna merah yang menghapus `active_user_id` dari session dan kembali ke layar Login (`01`).

### FR-08: Audio & Umpan Balik Haptik
- Menggunakan `SoundPool` untuk efek suara ringan (`.ogg` / `.wav` di `res/raw/`):
  - `sfx_correct`: bunyi tumbuh/pasang bagian.
  - `sfx_wrong`: bunyi retak/buzz pelan.
  - `sfx_victory`: fanfare singkat.
  - `sfx_collapse`: bunyi runtuh/korslet.
- Menggunakan `Vibrator` / `HapticFeedbackConstants` saat menekan opsi, menjawab salah, atau saat objek runtuh. Seluruh efek suara & getar patuh pada switch pengaturan di halaman **Profil Akun**.

---

## 4. Panduan Desain UI/UX & Dokumentasi Figma

### 4.1 Tautan Resmi & Pratinjau Kanvas Figma
- **Figma File & Interactive Prototype:** https://www.figma.com/design/EhVJFTWlf3QYI5iTpgM9GR/CodeBloom---Quiz-Coding-Builder--Android-UI-?node-id=0-1&p=f&t=bSD5DKg4iPVn4d3d-0
- **Ukuran Frame Target Android:** `412 × 915 dp` (Standar Android Material 3 Compact/Medium Phone, kompatibel dengan rasio 20:9).
- **Tema Material 3:** Material 3 Light Theme (Mode `Green LT` dengan aksen hijau botani segar dan kartu kode editor gelap ber-kontras tinggi).

![Kanvas Lengkap 24 Layar Interaktif dan Design System CodeBloom di Figma](./assets/codebloom_24screens.png)

### 4.2 Design Tokens (`CodeBloom Tokens`)
Tim pengembang **wajib** menyalin token warna dan radius berikut ke dalam `res/values/colors.xml` / `Theme.kt`:

| Nama Token Figma | Kode Hex | Penggunaan Utama |
| :--- | :--- | :--- |
| `Brand/LeafGreen` | `#2E7D32` | Warna utama tombol CTA, border aktif, indikator progres benar |
| `Brand/ForestDark` | `#1B4332` | Header gelap, judul penekanan, hero card Victory Bunga |
| `Brand/MintSoft` | `#DCFCE7` | Latar belakang lembut stage aktif, highlight hover/benar, chip sukses |
| `Accent/SunGold` | `#F59E0B` | Bintang Victory, lencana *Perfect*, indikator streak |
| `Accent/GoldSoft` | `#FEF3C7` | Latar chip target berikutnya (`Berikutnya: +Daun`) & tips banner |
| `Accent/GoldText` | `#92400E` | Teks di atas latar `GoldSoft` (memenuhi kontras WCAG AA) |
| `Status/CollapseRed` | `#DC2626` | Nyawa habis, opsi salah, tombol Logout, badge Gagal |
| `Status/DangerSoft` | `#FEE2E2` | Latar hero card Gagal (`B1-X`, `B2-X`, `B3-X`) & opsi salah |
| `Code/EditorBg` | `#111827` | Latar kartu potongan kode Kotlin agar terlihat seperti IDE |
| `Surface/PageBg` | `#F6FAF7` | Latar utama seluruh layar (hijau sangat pucat, nyaman di mata) |
| `Surface/Card` | `#FFFFFF` | Permukaan kartu utama, kartu opsi jawaban, kartu materi |
| `Surface/Border` | `#D8E5DC` | Garis tepi kartu `1dp` agar hierarki bersih tanpa bayangan berat |
| `Text/Primary` | `#132018` | Judul, pertanyaan kuis, teks utama |
| `Text/Secondary` | `#52665A` | Subjudul, keterangan tahap, petunjuk footer |
| `Radius/card` | `16dp` | Corner radius standar seluruh kartu & dialog (tombol pil `20–24dp`) |

### 4.3 Tipografi
| Peran Teks | Font Family | Weight | Ukuran |
| :--- | :--- | :--- | :--- |
| Judul Layar / Hero | `Plus Jakarta Sans` / `Roboto` | Bold (`700`) | `20–24sp` |
| Judul Kartu / Pertanyaan Kuis | `Roboto` | SemiBold / Bold (`600–700`) | `15–16sp` |
| Body / Opsi Jawaban | `Roboto` | Regular / Medium (`400–500`) | `14sp` |
| Potongan Kode Kotlin | `Roboto Mono` | Regular (`400`) | `13sp` (line-height `20sp`) |
| Label Kecil / Badge / Caption | `Roboto` | Medium / SemiBold (`500–600`) | `11–12sp` |

### 4.4 Komponen Reusable di Figma (Wajib Dimap ke Android View/Composable)
1. **`Component/FlowerBuilder`** (6 varian: `1-Pot`, `2-Batang`, `3-Daun`, `4-Kuncup`, `5-Mekar`, `failed-Runtuh`) — diekspor sebagai Vector Drawable (`.xml` SVG) per tahap atau digambar via `Canvas`.
2. **`Component/RocketBuilder`** (6 varian: `1-Mesin`, `2-Badan`, `3-Sayap`, `4-Kepala`, `5-Meluncur`, `failed-Gagal`).
3. **`Component/RobotBuilder`** (6 varian: `1-Kaki`, `2-Badan`, `3-Tangan`, `4-Kepala`, `5-Aktif`, `failed-Korslet`).
4. **`Component/QuizOption`** (4 varian: `state=default`, `state=hover`, `state=correct`, `state=wrong`) dengan properti teks `Key` (`A`–`D`) dan `Answer`.
5. **`Component/AndroidGestureBar`** — navigasi gestur bawah standar Android.

### 4.5 Peta Lengkap 24 Layar di Figma

#### Baris 1 — Alur Utama & Akun (6 Layar)
| No | Nama Layar di Figma | Fungsi & Navigasi Utama |
| :--- | :--- | :--- |
| `01` | `01 · Login Akun` | Form email & password, tombol `Masuk Sekarang` → `03`, link `Belum punya akun? Daftar` → `02`. |
| `02` | `02 · Daftar Akun (Register)` | Form 4 input + validasi checklist hijau, tombol `Daftar & Mulai Bermain` → `03`. |
| `03` | `03 · Beranda (Home)` | Greeting akun, kartu `Sedang Dirakit`, CTA `Lanjutkan Kuis` → Bab aktif, ringkasan statistik, 3 tema cepat, Bottom Nav (`Beranda`, `Galeri`, `Profil`). |
| `04` | `04 · Peta Level & Materi` | Daftar 3 bab beserta status & progres; klik Bab 1 → `B1-1`, Bab 2 → `B2-1`, Bab 3 → `B3-1`. |
| `05` | `05 · Galeri Koleksi` | **Halaman terpisah** berisi filter chip (`Semua`, `Selesai`, `Proses`, `Terkunci`) dan katalog objek koleksi. |
| `06` | `06 · Profil Akun` | **Halaman terpisah** berisi profil user, 3 metrik pribadi, **Riwayat Kuis Terakhir**, switch Suara/Haptic, dan tombol `Keluar dari Akun (Logout)` → `01`. |

#### Baris 2, 3, dan 4 — Layar Gameplay Bertahap per Bab (18 Layar)
Setiap bab memiliki **6 layar** dengan pola konsisten: **4 layar soal progresif + 1 layar Victory + 1 layar Gagal**.

| Kode Layar | Bab & Tahap Visual | Topik Soal di Desain Figma | Kunci Jawaban (Prototype) |
| :--- | :--- | :--- | :--- |
| `B1-1` | **Bab 1** · Tahap 1/5 (Pot & Tanah) | `KOTLIN DASAR • VARIABEL` (`x + y`) | **B** (`15`) → `B1-2` |
| `B1-2` | **Bab 1** · Tahap 2/5 (+Batang) | `KOTLIN DASAR • STRING` (`"Code".length`) | **C** (`4`) → `B1-3` |
| `B1-3` | **Bab 1** · Tahap 3/5 (+Daun) | `KOTLIN DASAR • BOOLEAN` (`(5>3) && (2>8)`) | **A** (`false`) → `B1-4` |
| `B1-4` | **Bab 1** · Tahap 4/5 (+Kuncup) | `KOTLIN DASAR • LIST` (`listOf(2,4,6).sum()`) | **C** (`12`) → `B1-5` |
| `B1-5` | **Bab 1** · **Victory: Bunga Mekar** | Perayaan +500 XP, Perfect Bloom, buka Bab 2 | `Lanjut Bab 2` → `B2-1` |
| `B1-X` | **Bab 1** · **Gagal: Bunga Runtuh** | Salah 3x + Evaluasi & Pembahasan `nums.sum()` | `Ulangi Stage` → `B1-1` |
| `B2-1` | **Bab 2** · Tahap 1/5 (Mesin & Pad) | `KONDISI • IF-ELSE` (`7 % 2 == 0`) | **B** (`Ganjil`) → `B2-2` |
| `B2-2` | **Bab 2** · Tahap 2/5 (+Badan Roket) | `PERULANGAN • FOR RANGE` (`1..3`) | **A** (`123`) → `B2-3` |
| `B2-3` | **Bab 2** · Tahap 3/5 (+Sayap) | `PERULANGAN • UNTIL` (`1 until 5`) | **C** (`1234`) → `B2-4` |
| `B2-4` | **Bab 2** · Tahap 4/5 (+Kepala & Kaca) | `PERULANGAN • WHILE` (`while (x < 3) x++`) | **D** (`3`) → `B2-5` |
| `B2-5` | **Bab 2** · **Victory: Roket Meluncur** | Perayaan +500 XP, Perfect Launch, buka Bab 3 | `Lanjut Bab 3` → `B3-1` |
| `B2-X` | **Bab 2** · **Gagal: Roket Rusak** | Salah 3x + Evaluasi & Pembahasan `1 until 5` | `Ulangi Stage` → `B2-1` |
| `B3-1` | **Bab 3** · Tahap 1/5 (Kaki Robot) | `OOP KOTLIN • DATA CLASS` | **A** (`equals(), toString(), copy()`) → `B3-2` |
| `B3-2` | **Bab 3** · Tahap 2/5 (+Badan & Inti) | `OOP KOTLIN • INHERITANCE` (`___ class`) | **C** (`open`) → `B3-3` |
| `B3-3` | **Bab 3** · Tahap 3/5 (+Tangan) | `ANDROID • LIFECYCLE` (`onCreate`) | **B** (`Saat Activity pertama dibuat`) → `B3-4` |
| `B3-4` | **Bab 3** · Tahap 4/5 (+Kepala & Visor) | `KOTLIN • NULL SAFETY` (`nama?.length ?: 0`) | **D** (`0`) → `B3-5` |
| `B3-5` | **Bab 3** · **Victory: Robot Aktif** | Perayaan +500 XP, Master Builder, 3/3 Koleksi | `Lihat Galeri` → `05` |
| `B3-X` | **Bab 3** · **Gagal: Robot Korslet** | Salah 3x + Evaluasi & Pembahasan keyword `open` | `Ulangi Stage` → `B3-1` |

> [!TIP]
> Di mode **Present (`▶`)** Figma, tersedia **4 Flow Starting Points** (`Alur Utama dari Login`, `Bab 1 - Bunga`, `Bab 2 - Roket`, `Bab 3 - Robot`) sehingga anggota tim atau dosen penguji bisa langsung mencoba keseluruhan alur atau langsung melompat ke bab tertentu. Seluruh tombol opsi `A/B/C/D` sudah mendukung *hover highlight* tanpa mereset teks.

---

## 5. Arsitektur Teknis & Spesifikasi Data (Android Studio)

### 5.1 Tech Stack Rekomendasi
- **Bahasa:** Kotlin (100%)
- **UI Toolkit:** Jetpack Compose (Material 3) **atau** XML ViewBinding + Material Components 3 *(pilih salah satu secara konsisten di awal proyek; **XML + ViewBinding + Navigation Component** sangat ramah bagi tim 7 orang jika sebagian anggota sudah terbiasa XML, sedangkan **Jetpack Compose** lebih cepat untuk animasi state)*
- **Arsitektur:** MVVM (`ViewModel` + `StateFlow`/`LiveData` + `Repository`)
- **Database Lokal:** **Room Database** (`users`, `chapter_progress`, `quiz_history`)
- **Penyimpanan Sesi & Pengaturan:** `DataStore Preferences` (atau `SharedPreferences`) untuk `active_user_id` dan `is_sound_haptic_enabled`
- **Bank Soal Offline:** File `app/src/main/assets/questions.json` di-parse dengan `Gson` / `Kotlinx Serialization`
- **Animasi & Audio:** Vector Drawable + `ObjectAnimator` / Compose `AnimatedContent` + `SoundPool` + `Vibrator`

### 5.2 Struktur Direktori Proyek Android Studio
```text
com.example.codebloom/
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── UserDao.kt
│   │   ├── ProgressDao.kt
│   │   ├── HistoryDao.kt
│   │   └── entity/
│   │       ├── UserEntity.kt
│   │       ├── ChapterProgressEntity.kt
│   │       └── QuizHistoryEntity.kt
│   ├── model/
│   │   └── QuestionModel.kt
│   ├── prefs/
│   │   └── SessionManager.kt
│   └── repository/
│       ├── AuthRepository.kt
│       └── QuizRepository.kt
├── ui/
│   ├── auth/          # Login & Register (Screen 01 & 02)
│   ├── home/          # Beranda & Peta Materi (Screen 03 & 04)
│   ├── quiz/          # Gameplay, Victory, Gagal (B1–B3) & QuizViewModel
│   ├── builder/       # BuilderStageView (Animasi Bunga/Roket/Robot Stage 1–5 & Gagal)
│   ├── gallery/       # Galeri Koleksi (Screen 05)
│   └── profile/       # Profil Akun & Riwayat Kuis (Screen 06)
├── utils/
│   ├── PasswordHasher.kt
│   └── SoundHapticHelper.kt
└── MainActivity.kt
```

### 5.3 Skema Database Lokal (Room ERD)

```mermaid
erDiagram
    USERS ||--o{ CHAPTER_PROGRESS : "memiliki"
    USERS ||--o{ QUIZ_HISTORY : "mencatat"

    USERS {
        int id PK
        string full_name
        string email UK
        string password_hash
        int total_xp
        int streak_days
        long last_active_date
        long created_at
    }

    CHAPTER_PROGRESS {
        int id PK
        int user_id FK
        int chapter_number
        string theme_type
        int highest_stage
        boolean is_unlocked
        boolean is_completed
        boolean is_perfect
        int best_score_xp
    }

    QUIZ_HISTORY {
        int id PK
        int user_id FK
        int chapter_number
        string chapter_title
        int correct_count
        int total_questions
        int earned_xp
        boolean is_victory
        long played_at
    }
```

### 5.4 Format JSON Bank Soal (`app/src/main/assets/questions.json`)
```json
[
  {
    "id": "b1_q1",
    "chapter": 1,
    "stageOrder": 1,
    "topicBadge": "KOTLIN DASAR • VARIABEL",
    "codeSnippet": "val x = 10\nval y = 5\nprintln(x + y)",
    "question": "Apa output dari potongan kode Kotlin di atas?",
    "options": ["105", "15", "x + y", "Error"],
    "correctIndex": 1,
    "explanation": "Operator + pada tipe Int menjumlahkan nilai 10 dan 5 sehingga mencetak 15."
  }
]
```

---

## 6. Kebutuhan Non-Fungsional (*Non-Functional Requirements*)

1. **100% Offline-First:** Aplikasi harus dapat berjalan penuh (login, daftar, kuis, simpan progres, galeri, riwayat) tanpa koneksi internet.
2. **Performa & Ukuran APK:** Transisi antar-tahap kuis `< 200ms`, animasi 60 FPS menggunakan Vector Drawable (`.xml`) agar ringan dan tajam di semua resolusi layar, target ukuran APK `< 25 MB`.
3. **Kompatibilitas:** Minimum **Android 7.0 (API 24)** hingga **Android 15 (API 35)**, mendukung *edge-to-edge* dan layar dengan *punch-hole* maupun navigasi gestur.
4. **Keamanan Data Akun:** Password wajib di-hash (SHA-256 + salt) sebelum disimpan di SQLite/Room; sesi aktif tidak hilang ketika aplikasi di-*minimize* atau ditutup paksa.
5. **Aksesibilitas & Keterbacaan:** Ukuran area sentuh tombol minimal `48 × 48 dp`, kontras warna teks terhadap latar memenuhi WCAG AA (termasuk blok kode gelap `#111827`).

---

## 7. Pembagian Kerja Kelompok (7 Anggota) & Alur Kerja Git

Pembagian kerja berikut **sinkron dengan kartu pembagian tim di Figma** agar seluruh 7 anggota memiliki porsi yang adil, jelas batas modulnya, dan minim konflik Git:

| No | Nama Anggota | Peran Utama | Branch Git Wajib | Cakupan Layar & Modul | Deliverable Utama |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1** | **Syafiq** *(Anggota 1 · Lead)* | Lead Setup & Auth UI | `feat/auth-ui` | Setup Repo, Gradle, Theme/Colors, Navigasi Utama, Splash, **Screen 01 (Login)** & **Screen 02 (Daftar)** | Skeleton proyek, navigasi Bottom Nav & Auth Graph, UI Login & Register dengan validasi form |
| **2** | **Husen** *(Anggota 2)* | UI/UX & Asset Specialist | `feat/assets-audio` | Pemeliharaan Figma, ekspor seluruh **18 Vector Drawable** (6 tahap Bunga, 6 tahap Roket, 6 tahap Robot), ikon UI, dan aset audio (`res/raw/`) | Paket lengkap `.xml` Vector Drawable rapi + file audio `sfx_*` + panduan aset |
| **3** | **Zacky Alan** *(Anggota 3)* | Data, Auth & Database | `feat/room-database` | `AppDatabase` (Room), `UserEntity`, `ChapterProgressEntity`, `QuizHistoryEntity`, `PasswordHasher`, `SessionManager`, `AuthRepository`, `QuizRepository` | Database berjalan penuh, auto-login, penyimpanan progres & riwayat kuis per akun |
| **4** | **Zahra** *(Anggota 4)* | Home, Peta & Profil UI | `feat/home-map-profile` | **Screen 03 (Beranda)**, **Screen 04 (Peta Materi)**, **Screen 06 (Profil Akun & Riwayat Kuis + Toggle Suara/Haptic + Logout)** | 3 halaman utama terhubung langsung ke Room DB & SessionManager |
| **5** | **Agnes** *(Anggota 5)* | Core Gameplay & Logic | `feat/quiz-engine` | `QuizViewModel`, sistem 3 nyawa, perhitungan XP, kartu kode monospace, komponen `QuizOption`, **Layar Victory (`B1-5`, `B2-5`, `B3-5`)** & **Layar Gagal (`B1-X`, `B2-X`, `B3-X`)** | Logika kuis anti-bug, transisi ke Victory/Gagal, evaluasi jawaban terakhir |
| **6** | **Zazkia** *(Anggota 6)* | Visual Builder & Galeri | `feat/builder-gallery` | `BuilderStageView` (animasi tumbuh/rakit Stage 1–5 + efek getar/runtuh), `SoundHapticHelper`, dan **Screen 05 (Galeri Koleksi + Filter Chip)** | Animasi pertumbuhan/rakitan halus untuk 3 objek & halaman Galeri terpisah |
| **7** | **Hairun** *(Anggota 7)* | Konten Soal, QA & Presentasi | `feat/question-bank-qa` | Penyusunan **30–45 soal Kotlin/Android** + pembahasan di `questions.json`, integrasi & QA Testing seluruh skenario, Laporan UAS & Slide Demo | `questions.json` tervalidasi, laporan bug/QA selesai, dokumen laporan & skrip demo UAS |

### 7.1 Strategi Branch Git & Fungsi `main` vs `dev`

```text
feat/<fitur-anggota>  ──(Pull Request)──▶  dev  ──(PR Rilis Stabil)──▶  main
   (meja kerja)                        (ruang gabung)               (versi final demo)
```

- **`main` (Versi Stabil Siap Demo):** Hanya berisi kode yang 100% stabil, bebas error build, dan siap didemokan/dikumpulkan. **Tidak boleh ada anggota yang push langsung ke `main`.** Hanya di-update melalui **Pull Request `dev` → `main`** oleh Ketua Tim (**Syafiq · Anggota 1**).
- **`dev` (Cabang Integrasi Tim):** Tempat menggabungkan hasil kerja seluruh 7 anggota dan melakukan pengujian bersama. Semua anggota membuat branch fitur **dari `dev`**, rutin menarik update (`git pull origin dev`), dan mengirim **Pull Request ke `dev`**.
- **Branch Fitur per Anggota (`feat/...`):**
  1. **Syafiq** *(Anggota 1)* → `feat/auth-ui`
  2. **Husen** *(Anggota 2)* → `feat/assets-audio`
  3. **Zacky Alan** *(Anggota 3)* → `feat/room-database`
  4. **Zahra** *(Anggota 4)* → `feat/home-map-profile`
  5. **Agnes** *(Anggota 5)* → `feat/quiz-engine`
  6. **Zazkia** *(Anggota 6)* → `feat/builder-gallery`
  7. **Hairun** *(Anggota 7)* → `feat/question-bank-qa`
- **Aturan Wajib:** Selalu jalankan `git pull origin dev` sebelum mulai bekerja dan lakukan *Pull Request* ke `dev` minimal 2x seminggu. Panduan langkah demi langkah membuat PR & melakukan Merge di GitHub tersedia lengkap di **Bagian 10.4**.

### 7.2 Jadwal Pengerjaan (*Roadmap 4 Minggu*)
| Minggu | Fokus Utama | Target Selesai (*Milestone*) |
| :--- | :--- | :--- |
| **Minggu 1** | Setup Proyek, Aset & Database | Repo & Gradle siap (**Syafiq**), 18 Vector + Audio diekspor (**Husen**), Room DB & Auth Repo jalan (**Zacky Alan**), draft `questions.json` Bab 1–3 selesai (**Hairun**). |
| **Minggu 2** | Implementasi Layar Utama & Engine Kuis | Login/Register jalan (**Syafiq**), Beranda/Peta/Profil jadi (**Zahra**), `QuizViewModel` + Gameplay UI jalan (**Agnes**), `BuilderStageView` tahap 1–5 jalan (**Zazkia**). |
| **Minggu 3** | Integrasi Penuh & Animasi | Integrasi seluruh 24 alur layar di branch `dev`, Victory/Gagal sinkron dengan Galeri & Riwayat Profil, Audio & Haptic aktif sesuai toggle Profil. |
| **Minggu 4** | QA Testing, Polish & Persiapan Demo UAS | Uji seluruh *Acceptance Criteria* pada emulator & HP fisik (**Hairun** + semua), perbaikan bug, build APK rilis, laporan UAS & latihan demo. |

### 7.3 Peta Lengkap Posisi File per Anggota (Wajib Baca Sebelum Ngoding!)

> [!TIP]
> **Cara Membaca Path di Android Studio:**
> - Jika panel kiri Android Studio disetel ke tampilan **Project**, path folder persis seperti tabel di bawah (`app/src/main/java/com/example/codebloom/...` dan `app/src/main/res/...`).
> - Jika disetel ke tampilan **Android**, maka:
>   - `app/src/main/java/com/example/codebloom/` tampil sebagai **`app → java → com.example.codebloom`**
>   - `app/src/main/res/` tampil sebagai **`app → res`**
> - Keterangan Status:
>   - **`✅ SUDAH SELESAI`** = Sudah dibuat & teruji oleh Syafiq (jangan diubah tanpa koordinasi).
>   - **`✏️ UBAH FILE YANG SUDAH ADA`** = File placeholder sudah tersedia di repo — cukup buka file tersebut lalu ganti isinya (JANGAN buat file duplikat di folder lain!).
>   - **`🆕 BUAT FILE BARU`** = File/folder belum ada — klik kanan pada folder induknya di Android Studio lalu buat file/package baru di lokasi tersebut.

#### 1. Syafiq *(Anggota 1 · `feat/auth-ui`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts` | `✅ SUDAH SELESAI` | Setup Gradle AGP 9.3.3, KSP, Room, Navigation, ViewBinding |
| `app/src/main/res/values/colors.xml`, `themes.xml`, `values-night/themes.xml`, `strings.xml` | `✅ SUDAH SELESAI` | Token warna Figma, tema Material 3 Light, teks string |
| `app/src/main/res/menu/bottom_nav_menu.xml` & `app/src/main/res/navigation/nav_graph.xml` | `✅ SUDAH SELESAI` | 3 tab Bottom Nav & 9 tujuan Fragment + argumen |
| `app/src/main/res/layout/activity_main.xml`, `fragment_login.xml`, `fragment_register.xml` | `✅ SUDAH SELESAI` | Layout utama & layar Auth (Screen 01 & 02) |
| `app/src/main/java/com/example/codebloom/MainActivity.kt` | `✅ SUDAH SELESAI` | Bottom Nav visibility listener & Auto-Login |
| `app/src/main/java/com/example/codebloom/ui/auth/LoginFragment.kt` & `RegisterFragment.kt` | `✅ SUDAH SELESAI` | Logika Login & validasi real-time Register |

#### 2. Husen *(Anggota 2 · `feat/assets-audio`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/res/drawable/ic_flower_1_pot.xml` s/d `ic_flower_failed.xml` *(6 file)* | `🆕 BUAT FILE BARU` | Impor SVG Bab 1 dari Figma via *klik kanan `res/drawable` → New → Vector Asset* |
| `app/src/main/res/drawable/ic_rocket_1_nozzle.xml` s/d `ic_rocket_failed.xml` *(6 file)* | `🆕 BUAT FILE BARU` | Impor SVG Bab 2 dari Figma via *New → Vector Asset* |
| `app/src/main/res/drawable/ic_robot_1_legs.xml` s/d `ic_robot_failed.xml` *(6 file)* | `🆕 BUAT FILE BARU` | Impor SVG Bab 3 dari Figma via *New → Vector Asset* |
| `app/src/main/res/raw/sfx_correct.wav`, `sfx_wrong.wav`, `sfx_victory.wav`, `sfx_collapse.wav` | `✅ SUDAH ADA` | 4 file audio bebas royalti sudah tersedia di `res/raw/` *(Husen cukup fokus ke 18 Vector SVG)* |

#### 3. Zacky Alan *(Anggota 3 · `feat/room-database`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/java/com/example/codebloom/data/local/entity/UserEntity.kt` | `🆕 BUAT FILE BARU` | Tabel Room `users` (buat package `data.local.entity`) |
| `app/src/main/java/com/example/codebloom/data/local/entity/ChapterProgressEntity.kt` | `🆕 BUAT FILE BARU` | Tabel Room `chapter_progress` |
| `app/src/main/java/com/example/codebloom/data/local/entity/QuizHistoryEntity.kt` | `🆕 BUAT FILE BARU` | Tabel Room `quiz_history` |
| `app/src/main/java/com/example/codebloom/data/local/UserDao.kt` | `🆕 BUAT FILE BARU` | Query akun & penambahan XP |
| `app/src/main/java/com/example/codebloom/data/local/ProgressDao.kt` | `🆕 BUAT FILE BARU` | Query progres & unlock Bab 1–3 |
| `app/src/main/java/com/example/codebloom/data/local/HistoryDao.kt` | `🆕 BUAT FILE BARU` | Query 5 riwayat kuis terakhir per akun |
| `app/src/main/java/com/example/codebloom/data/local/AppDatabase.kt` | `🆕 BUAT FILE BARU` | Singleton Room Database (`codebloom_database.db`) |
| `app/src/main/java/com/example/codebloom/data/model/QuestionModel.kt` | `🆕 BUAT FILE BARU` | Data class untuk parsing `assets/questions.json` |
| `app/src/main/java/com/example/codebloom/utils/PasswordHasher.kt` | `🆕 BUAT FILE BARU` | Utilitas hash SHA-256 + salt (buat package `utils`) |
| `app/src/main/java/com/example/codebloom/data/prefs/SessionManager.kt` | `✅ SUDAH ADA` | Cek saja; tidak perlu diubah kecuali ada tambahan key |
| `app/src/main/java/com/example/codebloom/data/repository/AuthRepository.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti penyimpanan sementara `SharedPreferences` di file ini menjadi Room `AppDatabase` (pertahankan nama method `register`, `login`, `logout`) |
| `app/src/main/java/com/example/codebloom/data/repository/QuizRepository.kt` | `🆕 BUAT FILE BARU` | Loader `questions.json` + simpan hasil kuis ke Room |

#### 4. Zahra *(Anggota 4 · `feat/home-map-profile`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/java/com/example/codebloom/ui/home/HomeFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan logika Screen 03 (Beranda) lengkap |
| `app/src/main/res/layout/fragment_home.xml` | `🆕 BUAT FILE BARU` | Layout XML Screen 03 (Beranda: sapaan, Hero Card, 3 statistik, 3 tema cepat) |
| `app/src/main/java/com/example/codebloom/ui/home/ChapterMapFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan logika Screen 04 (Peta Materi) |
| `app/src/main/res/layout/fragment_chapter_map.xml` | `🆕 BUAT FILE BARU` | Layout XML Screen 04 (3 kartu bab dengan status terbuka/terkunci) |
| `app/src/main/java/com/example/codebloom/ui/profile/ProfileFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan logika Screen 06 (Profil, Riwayat Kuis, Switch Suara, Logout) |
| `app/src/main/java/com/example/codebloom/ui/profile/HistoryAdapter.kt` | `🆕 BUAT FILE BARU` | Adapter `RecyclerView` untuk daftar Riwayat Kuis Terakhir |
| `app/src/main/res/layout/fragment_profile.xml` | `🆕 BUAT FILE BARU` | Layout XML Screen 06 (Profil Akun tanpa leaderboard) |
| `app/src/main/res/layout/item_history.xml` | `🆕 BUAT FILE BARU` | Layout XML 1 baris item Riwayat Kuis untuk `HistoryAdapter` |

#### 5. Agnes *(Anggota 5 · `feat/quiz-engine`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/java/com/example/codebloom/ui/quiz/QuizViewModel.kt` | `🆕 BUAT FILE BARU` | StateFlow engine kuis (nyawa 3, XP, stage 1–5, status PLAYING/VICTORY/FAILED) |
| `app/src/main/java/com/example/codebloom/ui/quiz/QuizFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan logika gameplay kuis + opsi A/B/C/D |
| `app/src/main/res/layout/fragment_quiz.xml` | `🆕 BUAT FILE BARU` | Layout XML Gameplay Kuis (header nyawa/XP, `BuilderStageView`, kartu kode gelap, 4 opsi) |
| `app/src/main/java/com/example/codebloom/ui/quiz/VictoryFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan Layar Victory dinamis Bab 1–3 |
| `app/src/main/res/layout/fragment_victory.xml` | `🆕 BUAT FILE BARU` | Layout XML Layar Victory (lencana, +XP, tombol Lanjut Bab / Galeri) |
| `app/src/main/java/com/example/codebloom/ui/quiz/FailedFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan Layar Gagal & Kartu Evaluasi dinamis Bab 1–3 |
| `app/src/main/res/layout/fragment_failed.xml` | `🆕 BUAT FILE BARU` | Layout XML Layar Gagal (objek runtuh/rusak/korslet, pembahasan soal terakhir, tombol Ulangi) |

#### 6. Zazkia *(Anggota 6 · `feat/builder-gallery`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/java/com/example/codebloom/ui/builder/BuilderStageView.kt` | `🆕 BUAT FILE BARU` | Custom View animasi tumbuh/rakit tahap 1–5 + efek getar (buat package `ui.builder`) |
| `app/src/main/java/com/example/codebloom/utils/SoundHapticHelper.kt` | `🆕 BUAT FILE BARU` | Pemutar `SoundPool` (`res/raw/`) & getaran `Vibrator` sesuai toggle `SessionManager` |
| `app/src/main/AndroidManifest.xml` | `✏️ UBAH FILE YANG SUDAH ADA` | Tambahkan 1 baris `<uses-permission android:name="android.permission.VIBRATE" />` (koordinasi dengan Syafiq) |
| `app/src/main/java/com/example/codebloom/ui/gallery/GalleryFragment.kt` | `✏️ UBAH FILE YANG SUDAH ADA` | Ganti kode placeholder dengan Screen 05 (Galeri Koleksi + 4 Filter Chip) |
| `app/src/main/java/com/example/codebloom/ui/gallery/GalleryAdapter.kt` | `🆕 BUAT FILE BARU` | Adapter `RecyclerView` kartu koleksi objek (Bunga, Roket, Robot) |
| `app/src/main/res/layout/fragment_gallery.xml` | `🆕 BUAT FILE BARU` | Layout XML Screen 05 (ChipGroup filter + RecyclerView Galeri) |
| `app/src/main/res/layout/item_gallery_card.xml` | `🆕 BUAT FILE BARU` | Layout XML 1 kartu objek koleksi untuk `GalleryAdapter` |

#### 7. Hairun *(Anggota 7 · `feat/question-bank-qa`)*
| Posisi File Lengkap (dari Root Proyek) | Status | Keterangan |
| :--- | :--- | :--- |
| `app/src/main/assets/questions.json` | `🆕 BUAT FILE BARU` | Klik kanan `app/src/main` → *New → Folder → Assets Folder*, lalu buat `questions.json` (30–45 soal Bab 1–3) |
| `docs/QA_REPORT.md` *(opsional)* | `🆕 BUAT FILE BARU` | Catatan hasil pengujian 9 poin Acceptance Criteria (Bagian 8) di Mode Pesawat & daftar bug |

---

## 8. Kriteria Penerimaan (*Acceptance Criteria*) & Checklist QA

Sebelum aplikasi dinyatakan siap untuk demo UAS, **seluruh poin berikut wajib lulus uji**:

- [x] **AC-01 (Register & Login):** Pengguna baru bisa mendaftar dengan validasi email & password (min. 6 karakter), lalu menutup aplikasi dan membuka ulang tetap langsung masuk ke Beranda (Auto-Login). *(Teruji di Emulator — 3 Des 2026 menggunakan kontrak `AuthRepository` sementara; tinggal migrasi ke Room oleh Anggota 3)*
- [ ] **AC-02 (Multi-Akun Terpisah):** Logout dari Akun A dan Login ke Akun B menampilkan nama, XP, koleksi galeri, dan riwayat kuis milik Akun B secara terpisah.
- [ ] **AC-03 (Progres Bab 1 — Bunga):** Menjawab benar berturut-turut di Bab 1 menumbuhkan objek `Pot → Batang → Daun → Kuncup → Bunga Mekar` dengan animasi halus dan membuka Bab 2.
- [ ] **AC-04 (Progres Bab 2 — Roket):** Menjawab benar berturut-turut di Bab 2 merakit objek `Mesin → Badan → Sayap → Kepala → Roket Meluncur` dan membuka Bab 3.
- [ ] **AC-05 (Progres Bab 3 — Robot):** Menjawab benar berturut-turut di Bab 3 merakit objek `Kaki → Badan → Tangan → Kepala → Robot Aktif` dan melengkapi Galeri `3/3`.
- [ ] **AC-06 (Konsekuensi Salah 3x):** Menjawab salah mengurangi 1 nyawa + efek getar; salah 3 kali langsung membuka layar Gagal sesuai bab (`Bunga Runtuh` / `Roket Rusak` / `Robot Korslet`) lengkap dengan pembahasan soal terakhir dan tombol `Ulangi Stage` yang mereset nyawa ke 3.
- [ ] **AC-07 (Pemisahan Galeri & Profil):** Tab **Galeri** dan tab **Profil** terbuka pada halaman berbeda; filter di Galeri (`Semua`, `Selesai`, `Proses`, `Terkunci`) berfungsi akurat.
- [ ] **AC-08 (Profil Tanpa Leaderboard):** Halaman Profil hanya menampilkan statistik pribadi, **Riwayat Kuis Terakhir** dari Room DB, switch **Efek Suara & Getaran** yang benar-benar mematikan/menyalakan audio & getar, serta tombol Logout.
- [ ] **AC-09 (Offline Total):** Seluruh fitur AC-01 sampai AC-08 tetap lulus 100% dalam **Mode Pesawat (*Airplane Mode*)**.

---

## 9. Panduan Teknis Cara Pembuatan (*Step-by-Step Implementation Guide*)

### Status Progres Pengerjaan Tim (Checklist Tahap 0–8)
- [x] **Tahap 0 — Persiapan Proyek Android Studio & Gradle** *(**Syafiq** · AGP `9.3.3` Built-in Kotlin, KSP `2.3.14`, Room `2.8.5`, Navigation `2.8.9`, Gson `2.11.0`, ViewBinding aktif — `BUILD SUCCESSFUL`)*
- [x] **Tahap 1 — Setup Warna, Tema Material 3, Navigasi 9 Fragment, MainActivity + Auto-Login, LoginFragment & RegisterFragment** *(**Syafiq** · Anggota 1 — Selesai & Teruji di Emulator, 3 Des 2026)*
- [ ] **Tahap 2 — Ekspor 18 Vektor dari Figma ke Android** *(**Husen** · Anggota 2 · `feat/assets-audio` — 4 file audio `res/raw/sfx_*.wav` sudah tersedia)*
- [ ] **Tahap 3 — Room Database, Entities, DAO, PasswordHasher & AuthRepository Room** *(**Zacky Alan** · Anggota 3 · `feat/room-database`)*
- [ ] **Tahap 4 — Bank Soal `assets/questions.json` (30–45 Soal)** *(**Hairun** · Anggota 7 · `feat/question-bank-qa`)*
- [ ] **Tahap 5 — Layar Beranda, Peta Materi & Profil + Riwayat Kuis** *(**Zahra** · Anggota 4 · `feat/home-map-profile`)*
- [ ] **Tahap 6 — QuizViewModel, Engine Kuis, Victory & Failed Screens** *(**Agnes** · Anggota 5 · `feat/quiz-engine`)*
- [ ] **Tahap 7 — BuilderStageView Animasi, SoundHapticHelper & Galeri Koleksi** *(**Zazkia** · Anggota 6 · `feat/builder-gallery`)*
- [ ] **Tahap 8 — Integrasi Penuh, QA Mode Pesawat & Build APK Demo UAS** *(Semua Anggota)*

> [!NOTE]
> **Catatan Aktual Project (`com.example.codebloom`):**
> - Package name aktual yang dipakai di proyek Android Studio adalah **`com.example.codebloom`** (sesuai `namespace` di `app/build.gradle.kts`). Anggota 2–7 wajib memakai `package com.example.codebloom...` saat menulis kode baru.
> - Proyek memakai **AGP `9.3.3`** (Kotlin bawaan tanpa plugin `kotlin.android`), **KSP `2.3.14`**, dan **Room `2.8.5`** yang sudah terkonfigurasi rapi di `gradle/libs.versions.toml` dan lolos `gradlew assembleDebug`.

Bagian ini disusun sebagai **buku resep praktis** agar setiap anggota tim (Anggota 1 sampai Anggota 7) dapat langsung mengeksekusi tugasnya di **Android Studio (Kotlin + XML ViewBinding + Material 3 + Room + Navigation Component)** tanpa kebingungan urutan pengerjaan.

> [!NOTE]
> **Prinsip Urutan Kerja Tim:**
> 1. **Anggota 1** membuat proyek dasar & push ke branch `dev` **terlebih dahulu** (Hari 1–2).
> 2. Setelah `dev` siap, **Anggota 2–7** langsung `git clone` lalu bekerja **paralel** di branch masing-masing menggunakan kontrak nama file & class di bawah ini.

---

### 9.1 Tahap 0 — Persiapan Proyek Android Studio & Git (Anggota 1, lalu diikuti Semua Anggota)

#### A. Membuat Proyek di Android Studio (Khusus Anggota 1)
1. Buka **Android Studio** → klik **New Project** → pilih template **Empty Views Activity** → klik **Next**.
2. Isi konfigurasi:
   - **Name:** `CodeBloom`
   - **Package name:** `com.example.codebloom`
   - **Language:** `Kotlin`
   - **Minimum SDK:** `API 24 ("Nougat"; Android 7.0)`
   - **Build configuration language:** `Kotlin DSL (build.gradle.kts)`
3. Aktifkan **ViewBinding**, **KSP** (untuk Room), dan tambahkan dependensi utama di `app/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" // sesuaikan dengan versi Kotlin proyek
}

android {
    // ...
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Material 3 & UI
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Navigation Component (pindah antar Fragment + Bottom Nav)
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")

    // Lifecycle ViewModel & Coroutines
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Room Database (Offline SQLite)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Gson (Parse assets/questions.json)
    implementation("com.google.code.gson:gson:2.11.0")
}
```

4. Klik **Sync Now**, lalu buat repositori GitHub, push commit awal ke `main`, dan buat branch `dev`:
```bash
git init
git add .
git commit -m "chore: initial CodeBloom project setup"
git branch -M main
git remote add origin <URL_REPO_GITHUB_KALIAN>
git push -u origin main
git checkout -b dev
git push -u origin dev
```

#### B. Cara Mulai Kerja untuk Anggota 2–7 (Alur Git Harian)
Setiap anggota menjalankan perintah ini **satu kali** di awal:
```bash
git clone <URL_REPO_GITHUB_KALIAN>
cd CodeBloom
git checkout dev
git checkout -b feat/<nama-branch-kamu>
```
Setiap hari sebelum mulai coding & setelah selesai coding:
```bash
# Sebelum mulai coding (ambil update terbaru teman):
git pull origin dev

# Setelah selesai satu fitur kecil:
git add .
git commit -m "feat: deskripsi singkat pekerjaan"
git push -u origin feat/<nama-branch-kamu>
```
Lalu buka GitHub → buat **Pull Request** ke branch **`dev`** (bukan langsung ke `main`).

---

### 9.2 Tahap 1 — Setup Warna, Tema, Navigasi & Layar Auth (Anggota 1 · Syafiq) ✅ SELESAI & TERUJI

- [x] **1. Salin seluruh token warna Figma** ke `res/values/colors.xml`:
```xml
<resources>
    <color name="brand_leaf_green">#2E7D32</color>
    <color name="brand_forest_dark">#1B4332</color>
    <color name="brand_mint_soft">#DCFCE7</color>
    <color name="accent_sun_gold">#F59E0B</color>
    <color name="accent_gold_soft">#FEF3C7</color>
    <color name="accent_gold_text">#92400E</color>
    <color name="status_collapse_red">#DC2626</color>
    <color name="status_danger_soft">#FEE2E2</color>
    <color name="code_editor_bg">#111827</color>
    <color name="surface_page_bg">#F6FAF7</color>
    <color name="surface_card">#FFFFFF</color>
    <color name="surface_border">#D8E5DC</color>
    <color name="text_primary">#132018</color>
    <color name="text_secondary">#52665A</color>
</resources>
```
- [x] **2. Atur tema Material 3** di `res/values/themes.xml` (dan `values-night/themes.xml`) menggunakan induk `Theme.Material3.Light.NoActionBar` dengan `colorPrimary = @color/brand_leaf_green` dan `android:windowBackground = @color/surface_page_bg`.
- [x] **3. Buat `res/navigation/nav_graph.xml`** berisi 9 tujuan Fragment utama (`com.example.codebloom.ui.*`) & `res/menu/bottom_nav_menu.xml`:
   - `loginFragment` (`startDestination`)
   - `registerFragment`
   - `homeFragment`
   - `chapterMapFragment`
   - `galleryFragment`
   - `profileFragment`
   - `quizFragment` *(menerima argumen `chapterNumber: Int`)*
   - `victoryFragment` *(menerima argumen `chapterNumber`, `earnedXp`, `livesLeft`)*
   - `failedFragment` *(menerima argumen `chapterNumber`, `lastQuestionJson`, `selectedIndex`)*
- [x] **4. Atur `MainActivity.kt`:**
   - Pasang `FragmentContainerView` + `BottomNavigationView` (3 menu: `Beranda`, `Galeri`, `Profil`).
   - Tambahkan `navController.addOnDestinationChangedListener`: **tampilkan** Bottom Navigation **hanya** di `homeFragment`, `galleryFragment`, dan `profileFragment`; **sembunyikan** (`View.GONE`) di Login, Register, Peta Materi, Quiz, Victory, dan Failed.
   - Saat aplikasi dibuka, cek `SessionManager.getActiveUserId()`: jika `!= -1`, langsung navigasi ke `homeFragment` (**Auto-Login**).
- [x] **5. Bangun `LoginFragment` (Screen 01) & `RegisterFragment` (Screen 02):**
   - Gunakan `TextInputLayout` (`OutlinedBox`, radius `12dp`) sesuai desain Figma.
   - Di `RegisterFragment`, pasang `addTextChangedListener` untuk menyalakan checklist validasi nama (`>= 2`), email (`Patterns.EMAIL_ADDRESS`) & panjang password (`>= 6` dan cocok dengan konfirmasi) secara real-time.
   - Hubungkan tombol Submit ke `AuthRepository.login()` / `AuthRepository.register()` *(sementara memakai `SharedPreferences` + SHA-256 agar langsung bisa diuji; siap diganti Room DB oleh Anggota 3 tanpa mengubah Fragment)*.

---

### 9.3 Tahap 2 — Ekspor 18 Vektor & Audio dari Figma ke Android (Anggota 2 · Husen)

1. Buka [Figma CodeBloom](https://www.figma.com/design/EhVJFTWlf3QYI5iTpgM9GR/CodeBloom---Quiz-Coding-Builder--Android-UI-?node-id=0-1&p=f&t=bSD5DKg4iPVn4d3d-0), geser ke bagian bawah (**Design System**).
2. Klik satu per satu varian di `Component/FlowerBuilder`, `Component/RocketBuilder`, dan `Component/RobotBuilder` → panel kanan bawah klik **Export → pilih SVG**.
3. Di Android Studio: klik kanan folder `res/drawable` → **New → Vector Asset** → pilih **Local file (SVG, PSD)** → impor semua **18 file** dengan nama standar wajib berikut (agar Anggota 5 & 6 bisa langsung memanggilnya):

| Bab | Stage 1 | Stage 2 | Stage 3 | Stage 4 | Stage 5 (Victory) | Gagal (Salah 3x) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Bab 1 (Bunga)** | `ic_flower_1_pot.xml` | `ic_flower_2_stem.xml` | `ic_flower_3_leaf.xml` | `ic_flower_4_bud.xml` | `ic_flower_5_bloom.xml` | `ic_flower_failed.xml` |
| **Bab 2 (Roket)** | `ic_rocket_1_nozzle.xml` | `ic_rocket_2_body.xml` | `ic_rocket_3_fins.xml` | `ic_rocket_4_cone.xml` | `ic_rocket_5_launch.xml` | `ic_rocket_failed.xml` |
| **Bab 3 (Robot)** | `ic_robot_1_legs.xml` | `ic_robot_2_torso.xml` | `ic_robot_3_arms.xml` | `ic_robot_4_head.xml` | `ic_robot_5_active.xml` | `ic_robot_failed.xml` |

4. **Aset Audio di `res/raw/` (✅ Sudah Disiapkan):**
   Folder `app/src/main/res/raw/` sudah berisi 4 file suara `.wav` bebas royalti (`< 1,2 detik`):
   - `sfx_correct.wav`
   - `sfx_wrong.wav`
   - `sfx_victory.wav`
   - `sfx_collapse.wav`
   *(Husen tidak perlu mencari SFX lagi—cukup fokus mengekspor 18 Vector Drawable di atas. Jika suatu saat ingin diganti, cukup timpa file dengan nama depan yang sama.)*

---

### 9.4 Tahap 3 — Database Room, Keamanan Akun & Repository (Anggota 3 · Zacky Alan)

1. **Buat 3 Entity** di `data/local/entity/` sesuai ERD Bagian 5.3:
   - `UserEntity` (`@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])`)
   - `ChapterProgressEntity` (`@Entity(tableName = "chapter_progress")`)
   - `QuizHistoryEntity` (`@Entity(tableName = "quiz_history")`)
2. **Buat `PasswordHasher.kt`** menggunakan `MessageDigest.getInstance("SHA-256")` dengan salt tetap + email lowercase agar password tidak pernah tersimpan polos:
```kotlin
object PasswordHasher {
    fun hash(email: String, rawPassword: String): String {
        val input = "${email.trim().lowercase()}:$rawPassword:CodeBloomSalt2026"
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
```
3. **Buat `SessionManager.kt`** memakai `SharedPreferences` untuk menyimpan:
   - `active_user_id: Int` (default `-1`)
   - `sound_haptic_enabled: Boolean` (default `true`)
4. **Buat `AuthRepository.kt`:**
   - `register(name, email, password)`: cek apakah email sudah ada → insert `UserEntity` → otomatis insert 3 baris awal di `ChapterProgressEntity` (**Bab 1 `isUnlocked = true`**, **Bab 2 & 3 `isUnlocked = false`**) → simpan `active_user_id` di `SessionManager`.
   - `login(email, password)`: cari user berdasarkan email → bandingkan `PasswordHasher.hash(...)` → simpan `active_user_id`.
   - `logout()`: reset `active_user_id = -1`.
5. **Buat `QuizRepository.kt`:**
   - `loadQuestionsForChapter(context, chapterNumber)`: baca `assets/questions.json` menggunakan `Gson`, filter berdasarkan `chapter == chapterNumber`, lalu ambil 5 soal sesuai `stageOrder` (atau acak dari bank soal).
   - `saveQuizResult(userId, chapterNumber, correctCount, totalQuestions, earnedXp, livesLeft, isVictory)`:
     - Tambah `QuizHistoryEntity` baru.
     - Jika `isVictory == true`: update `total_xp` user, tandai `isCompleted = true`, set `isPerfect = (livesLeft == 3)`, dan **buka kunci bab berikutnya** (`chapterNumber + 1` → `isUnlocked = true`).

---

### 9.5 Tahap 4 — Bank Soal JSON 30–45 Soal (Anggota 7 · Hairun)

1. Buat file `app/src/main/assets/questions.json`.
2. Masukkan **12 soal inti dari desain Figma** terlebih dahulu (4 soal Bab 1, 4 soal Bab 2, 4 soal Bab 3 — teks persis seperti tabel di Bagian 4.5), lalu tambahkan minimal **6–11 soal tambahan per bab** hingga total **30–45 soal**.
3. Pastikan setiap objek soal mematuhi aturan berikut agar tidak crash saat di-parse:
   - Field `options` **selalu berisi tepat 4 string** (untuk A, B, C, D).
   - `correctIndex` bernilai **`0`, `1`, `2`, atau `3`**.
   - `codeSnippet` gunakan `\n` untuk pindah baris dan jaga maksimal 4–5 baris agar muat di kartu kode tanpa terpotong.
   - `explanation` maksimal 2 kalimat ringkas untuk tampil rapi di Kartu Evaluasi layar Gagal.
4. Uji format JSON sebelum di-commit (bisa lewat JSON validator atau langsung unit test parsing Gson).

---

### 9.6 Tahap 5 — Layar Beranda, Peta Materi & Profil Akun (Anggota 4 · Zahra)

1. **`HomeFragment` (Screen 03):**
   - Ambil data user aktif & daftar `ChapterProgressEntity` dari Room menggunakan `lifecycleScope.launch`.
   - Tampilkan nama user (`Halo, ${user.fullName}`), total XP, streak, akurasi rata-rata dari `quiz_history`, dan jumlah koleksi selesai (`completedCount / 3`).
   - Kartu hero **Sedang Dirakit** menampilkan bab pertama yang `isUnlocked && !isCompleted` (atau Bab 3 jika semua selesai). Klik **`Lanjutkan Kuis`** → navigasi ke `quizFragment(chapterNumber)`.
2. **`ChapterMapFragment` (Screen 04):**
   - Tampilkan 3 kartu bab sesuai Figma.
   - Kartu bab yang `isUnlocked == false` diberi opacity lembut + ikon gembok; saat diklik tampilkan `Snackbar` (*"Selesaikan Bab sebelumnya untuk membuka bab ini"*).
   - Kartu bab yang terbuka langsung membuka `quizFragment(chapterNumber)`.
3. **`ProfileFragment` (Screen 06 — Terpisah dari Galeri, Tanpa Leaderboard):**
   - Tampilkan avatar inisial, nama, email, level (`1 + totalXp / 300`), dan 3 kartu statistik pribadi.
   - Pasang `RecyclerView` dengan `HistoryAdapter` untuk menampilkan **5 Riwayat Kuis Terakhir** dari `HistoryDao.getRecentByUser(userId)` secara *offline*.
   - Pasang `MaterialSwitch` untuk **Efek Suara & Getaran (Haptic)** yang membaca dan mengubah `SessionManager.setSoundHapticEnabled(isChecked)`.
   - Tombol **`Keluar dari Akun (Logout)`** memanggil `AuthRepository.logout()` lalu navigasi ke `loginFragment` dengan `popUpTo(nav_graph) { inclusive = true }` agar tombol Back tidak bisa kembali ke Beranda.

---

### 9.7 Tahap 6 — Core Gameplay Engine, Victory & Gagal (Anggota 5 · Agnes)

1. **Buat `QuizViewModel.kt`** dengan `StateFlow<QuizUiState>` berisi:
   - `chapterNumber: Int`
   - `currentStage: Int` (`1..5`)
   - `currentQuestionIndex: Int`
   - `lives: Int` (mulai `3`)
   - `earnedXp: Int` (mulai `0`)
   - `selectedOptionIndex: Int?` (`null` saat belum dijawab)
   - `status: QuizStatus` (`PLAYING`, `VICTORY`, `FAILED`)
2. **Logika fungsi `submitAnswer(selectedIndex: Int)`:**
   - Cegah double-click saat sedang menampilkan feedback (`if (isAnswering) return`).
   - **Jika Benar (`selectedIndex == currentQuestion.correctIndex`):**
     - Sorot tombol dipilih menjadi hijau (`Brand/LeafGreen` + `Brand/MintSoft`).
     - Panggil `SoundHapticHelper.playCorrect()`.
     - Tambah `earnedXp += 100` dan naikkan `currentStage += 1` (memicu animasi tumbuh di `BuilderStageView`).
     - Delay `750ms` → jika ini soal terakhir, ubah status ke `VICTORY` (bonus `+100 XP` sehingga total `+500 XP`), simpan ke `QuizRepository.saveQuizResult(...)`, lalu pindah ke `VictoryFragment`; jika belum, lanjut ke soal berikutnya.
   - **Jika Salah:**
     - Sorot tombol dipilih menjadi merah (`Status/CollapseRed`) dan tombol benar menjadi hijau.
     - Kurangi `lives -= 1`, panggil `SoundHapticHelper.playWrong()`, dan picu animasi getar (`shake`) di `BuilderStageView`.
     - Jika `lives <= 0`: panggil `SoundHapticHelper.playCollapse()`, simpan riwayat gagal ke Room, delay `800ms`, lalu pindah ke `FailedFragment` sambil mengirim data **soal terakhir + jawaban yang dipilih** untuk Kartu Evaluasi.
     - Jika `lives > 0`: delay `900ms`, reset highlight opsi agar pemain bisa mencoba lagi atau lanjut soal berikutnya.
3. **Bangun `VictoryFragment` (`B1-5/B2-5/B3-5`) & `FailedFragment` (`B1-X/B2-X/B3-X`):**
   - Ubah judul, warna tema hero, dan ikon vektor otomatis berdasarkan argumen `chapterNumber` (1 = Bunga, 2 = Roket, 3 = Robot) — jadi **cukup 1 file Fragment Victory dan 1 file Fragment Failed** yang dinamis untuk ketiga bab!

---

### 9.8 Tahap 7 — Animasi Progressive Builder, Audio/Haptik & Galeri (Anggota 6 · Zazkia)

1. **Buat `BuilderStageView.kt`** (bisa mewarisi `FrameLayout` dengan `ImageView` di tengah):
   - Sediakan method publik `setStage(chapter: Int, stage: Int, isFailed: Boolean = false)`:
     - Memilih drawable dari tabel 18 vektor Anggota 2 (misal `chapter = 2, stage = 3` → `R.drawable.ic_rocket_3_fins`).
     - Jalankan animasi masuk halus (*scale `0.85f → 1.05f → 1.0f` + alpha `0.4f → 1f`*, durasi `320ms`, `OvershootInterpolator`) agar penambahan bagian terasa hidup.
   - Sediakan method `playShakeAnimation()` menggunakan `ObjectAnimator.ofFloat(this, "translationX", 0f, -18f, 18f, -12f, 12f, -6f, 6f, 0f)` saat jawaban salah.
2. **Buat `SoundHapticHelper.kt`:**
   - Muat 4 file di `res/raw/` menggunakan `SoundPool`.
   - Sebelum memutar suara atau getar (`Vibrator`), **selalu cek** `if (!sessionManager.isSoundHapticEnabled()) return`.
3. **Bangun `GalleryFragment` (Screen 05 — Halaman Terpisah):**
   - Ambil seluruh `ChapterProgressEntity` user aktif dari Room.
   - Pasang `ChipGroup` (single selection) untuk filter **`Semua`**, **`Selesai`**, **`Proses`**, dan **`Terkunci`**.
   - Tampilkan kartu koleksi via `RecyclerView` dengan thumbnail drawable sesuai tahap terakhir tiap objek + lencana emas jika `isPerfect == true`. Klik kartu yang terbuka langsung melompat ke `quizFragment(chapterNumber)`.

---

### 9.9 Tahap 8 — Urutan Integrasi, Debugging & Build APK Demo UAS

#### A. Urutan Merge Branch ke `dev` (Wajib diikuti agar bebas konflik)
1. `feat/auth-ui` (setup & nav_graph — **1. Syafiq**) → ✅ sudah di-merge ke `dev`.
2. `feat/assets-audio` (**2. Husen**) & `feat/room-database` (**3. Zacky Alan**) & `feat/question-bank-qa` (file `questions.json` — **7. Hairun**) → merge paralel.
3. `feat/home-map-profile` (**4. Zahra**), `feat/quiz-engine` (**5. Agnes**), dan `feat/builder-gallery` (**6. Zazkia**) → tarik `git pull origin dev`, sambungkan ke Room & aset, lalu merge ke `dev`.

#### B. Tips Debugging Cepat di Android Studio
- **Cek isi Database Akun & Progres secara langsung:** jalankan aplikasi di Emulator/HP → buka menu bawah **App Inspection** → tab **Database Inspector** → lihat tabel `users`, `chapter_progress`, dan `quiz_history` berubah *real-time* saat Register, Victory, atau Gagal.
- **Filter Logcat:** ketik `tag:CodeBloom` untuk memantau error JSON atau query Room.

#### C. Build APK untuk Demo & Pengumpulan UAS
1. Pastikan seluruh 9 poin **Acceptance Criteria (Bagian 8)** sudah diceklis lulus pada HP Android fisik dalam **Mode Pesawat**.
2. Merge `dev` → `main` melalui Pull Request terakhir.
3. Di Android Studio klik **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Ambil file APK di `app/build/outputs/apk/debug/app-debug.apk` (atau buat signed release APK jika diminta dosen) untuk demo di depan kelas.

---

## 10. SOP Kerja Tim: Setup Sebelum Mengerjakan & Prosedur Setelah Perubahan

Agar 7 orang bisa bekerja bersamaan tanpa merusak kode teman atau terjebak *merge conflict*, seluruh anggota **wajib** menjalankan SOP berikut.

### 10.1 Setup Awal Sebelum Mulai Mengerjakan (Wajib Semua Anggota — 1x di Awal)

1. **Instalasi Software Wajib:**
   - **Android Studio** versi terbaru (Ladybug / Meerkat ke atas) dengan **Android SDK API 34/35** dan minimal 1 **AVD Emulator** (disarankan `Pixel 7 · API 34`) atau HP Android fisik dengan *USB Debugging* aktif.
   - **Git** (cek di terminal: `git --version`).
2. **Konfigurasi Identitas Git** (agar nama kamu terbaca rapi di riwayat commit GitHub):
```bash
git config --global user.name "Nama Lengkap Kamu"
git config --global user.email "email_github_kamu@gmail.com"
```
3. **Terima Undangan Kolaborator GitHub** dari Anggota 1 (Ketua/Lead Repo).
4. **Clone Repo & Masuk ke Branch Tugas Masing-Masing** *(tunggu Anggota 1 konfirmasi branch `dev` sudah ready)*:
```bash
git clone <URL_REPO_GITHUB_KALIAN>
cd CodeBloom
git checkout dev
git pull origin dev
git checkout -b feat/<nama-branch-kamu>
```
5. **Buka Folder Proyek di Android Studio:**
   - Tunggu **Gradle Sync** selesai sampai centang hijau (tidak ada error merah).
   - Klik tombol **Run (`▶`)** untuk memastikan proyek dasar bisa tampil di Emulator/HP sebelum kamu menulis satu baris kode pun.

### 10.2 Matriks Tugas Sebelum & Sesudah Kerja per Anggota

| Anggota | Branch Wajib | Yang Harus Disiapkan **SEBELUM** Mulai Ngoding | Yang Harus Dicek **SETELAH** Membuat Perubahan |
| :--- | :--- | :--- | :--- |
| **1. Syafiq** *(Anggota 1)* | `feat/auth-ui` | Buat repo GitHub, invite 6 teman, buat project Android Studio, isi `build.gradle.kts`, `colors.xml`, `themes.xml`, push skeleton ke `main` & `dev`. *(✅ Sudah selesai)* | Pastikan Gradle Sync bersih, Bottom Nav tampil hanya di Beranda/Galeri/Profil, Login & Register tervalidasi, dan seluruh PR teman yang masuk ke `dev` tidak merusak build. |
| **2. Husen** *(Anggota 2)* | `feat/assets-audio` | `git pull origin dev`, buka [Figma CodeBloom](https://www.figma.com/design/EhVJFTWlf3QYI5iTpgM9GR/CodeBloom---Quiz-Coding-Builder--Android-UI-?node-id=0-1&p=f&t=bSD5DKg4iPVn4d3d-0), siapkan folder export SVG lokal *(4 file audio `res/raw/sfx_*.wav` sudah disediakan di repo)*. Cek posisi folder di Bagian 7.3. | Pastikan ke-18 file `.xml` di `app/src/main/res/drawable/` **persis** mengikuti tabel penamaan Bagian 9.3, tidak ada error *vector path* saat `Build Project`, lalu PR ke `dev` agar Agnes & Zazkia bisa langsung `pull`. |
| **3. Zacky Alan** *(Anggota 3)* | `feat/room-database` | `git pull origin dev`, pastikan plugin `ksp` & dependensi Room aktif di `app/build.gradle.kts`. Cek daftar posisi file di Bagian 7.3. | Cek proyek berhasil di-compile (`Build → Rebuild Project`), pastikan `AppDatabase_Impl` ter-generate tanpa error KSP, uji Register → Login → cek tabel muncul di **Database Inspector**, lalu PR ke `dev` secepatnya. |
| **4. Zahra** *(Anggota 4)* | `feat/home-map-profile` | `git pull origin dev` **setelah** Syafiq & Zacky Alan merge ke `dev` (supaya `nav_graph`, `colors.xml`, dan `AppDatabase` sudah ada). Ubah file placeholder sesuai Bagian 7.3. | Uji layar Beranda, Peta Materi (status terbuka/terkunci), Profil (Riwayat Kuis tampil, switch Suara/Haptic menyimpan state, Logout kembali ke Login dan tombol Back tidak balik ke Beranda). |
| **5. Agnes** *(Anggota 5)* | `feat/quiz-engine` | `git pull origin dev` **setelah** Zacky Alan (Room) & Hairun (`questions.json`) merge ke `dev`. Ubah file placeholder & buat `QuizViewModel.kt` sesuai Bagian 7.3. | Uji jawab benar 4x sampai masuk `VictoryFragment` (+500 XP & Bab berikutnya terbuka), uji jawab salah 3x sampai masuk `FailedFragment` (evaluasi soal terakhir tampil benar & tombol Ulangi reset nyawa ke 3). |
| **6. Zazkia** *(Anggota 6)* | `feat/builder-gallery` | `git pull origin dev` **setelah** Husen (18 vektor + 4 audio) & Zacky Alan (Room) merge ke `dev`. Buat `BuilderStageView` & ubah `GalleryFragment` sesuai Bagian 7.3. | Uji animasi `BuilderStageView` pada Bab 1, 2, dan 3 (Tahap 1–5 + Gagal + Shake), uji suara & getar mematuhi switch di Profil, dan uji 4 filter chip di `GalleryFragment` (`Semua`, `Selesai`, `Proses`, `Terkunci`). |
| **7. Hairun** *(Anggota 7)* | `feat/question-bank-qa` | `git pull origin dev`, buat folder `app/src/main/assets/` jika belum ada, lalu buat `questions.json` sesuai Bagian 7.3. | Validasi `questions.json` bebas koma berlebih/syntax error, cek semua 30–45 soal ter-load di aplikasi tanpa terpotong, jalankan seluruh 9 item Checklist QA Bagian 8 di Mode Pesawat. |

### 10.3 Prosedur Wajib **SETELAH** Membuat Perubahan (*Post-Change SOP*)

Setiap kali selesai mengerjakan fitur atau sebelum menutup laptop, **ikuti 7 langkah ini secara berurutan**:

1. **Test Build & Run:** Klik **Run (`▶`)** di Android Studio dan uji manual layar yang baru kamu ubah di Emulator/HP (pastikan tidak *force close*).
2. **Cek Perubahan File:** Jalankan di Terminal Android Studio:
```bash
git status
```
   Pastikan hanya file milik modulmu yang berubah (jangan mengubah file modul teman tanpa koordinasi!).
3. **Stage & Commit dengan Pesan Jelas:**
```bash
git add .
git commit -m "feat(modul): jelaskan perubahan singkat"
# Contoh: git commit -m "feat(room): tambah UserEntity, DAO, dan AuthRepository"
```
4. **Tarik Update Terbaru dari `dev` Sebelum Push** *(wajib untuk mencegah konflik besar)*:
```bash
git pull origin dev
```
   - Jika muncul *merge conflict*, klik file yang bertanda merah di Android Studio (**Git → Resolve Conflicts**), pilih penggabungan yang benar, lalu `git add .` dan `git commit -m "chore: resolve merge conflict with dev"`.
5. **Push Branch Kamu ke GitHub:**
```bash
git push -u origin feat/<nama-branch-kamu>
```
6. **Buat Pull Request (PR) di GitHub:**
   - Buka repo GitHub → klik **Compare & pull request**.
   - Pastikan targetnya **`base: dev` ← `compare: feat/<nama-branch-kamu>`** (JANGAN langsung ke `main`).
   - Tulis ringkasan singkat apa yang diubah dan lampirkan 1 screenshot hasil tampilan di Emulator.
7. **Kabar di Grup Tim:** Kirim link PR ke grup WA agar Anggota 1 melakukan review & **Merge Pull Request**, lalu teman lain bisa langsung `git pull origin dev`.

> [!WARNING]
> **Aturan Anti-Konflik Keras:**
> - **Jangan pernah** coding langsung di branch `main` atau `dev`.
> - **Jangan pernah** mengubah `build.gradle.kts` atau `nav_graph.xml` diam-diam tanpa memberi tahu Anggota 1 di grup.

### 10.4 Panduan Lengkap Pull Request (PR) & Merge di GitHub (`feat → dev` & `dev → main`)

Bagian ini menjadi panduan langkah demi langkah di tampilan web GitHub agar seluruh anggota tidak salah arah branch saat membuat Pull Request maupun melakukan Merge.

#### A. Cara Membuat Pull Request dari Branch Fitur ke `dev` *(Dilakukan Semua Anggota 1–7)*
1. Pastikan perubahanmu di laptop sudah di-commit dan di-push ke GitHub:
```bash
git push -u origin feat/<nama-branch-kamu>
```
2. Buka halaman repositori GitHub tim (`https://github.com/syafiqwildanu/CodeBloom`).
3. Klik tombol hijau **"Compare & pull request"** yang muncul di bagian atas halaman.
   - *Jika tombol tersebut tidak muncul:* klik tab **Pull requests** → klik tombol hijau **New pull request**.
4. **Periksa arah branch di bagian atas (WAJIB TELITI):**
   - **`base:`** pilih **`dev`** *(JANGAN pilih `main`!)*
   - **`compare:`** pilih **`feat/<nama-branch-kamu>`** *(sesuai branch masing-masing di Bagian 7)*
   - Pastikan tampilannya terbaca: `base: dev` ← `compare: feat/<nama-branch-kamu>` dengan label hijau **✓ Able to merge**.
5. Isi kolom **Title** dengan judul singkat dan jelas:
   - *Contoh:* `feat(room): tambah UserEntity, DAO, dan AppDatabase`
6. Isi kolom **Description** dengan ringkasan pekerjaan:
   - Apa saja file/layar yang dibuat atau diubah.
   - Lampirkan 1 screenshot bukti tampilan di Emulator/HP (bisa *copy-paste* langsung ke kotak deskripsi).
7. *(Opsional)* Di panel kanan bagian **Reviewers**, pilih akun GitHub Ketua Tim (**Anggota 1**).
8. Klik tombol hijau **Create pull request**, lalu salin link PR-nya dan kirim ke grup tim.

#### B. Cara Review & Merge PR ke Branch `dev` *(Dilakukan Ketua Tim / Anggota 1)*
1. Buka tab **Pull requests** di GitHub → klik PR anggota yang baru masuk.
2. Buka tab **Files changed** dan cek cepat:
   - Pastikan hanya file milik modul anggota tersebut yang berubah.
   - Pastikan tidak ada file sistem lokal (seperti `local.properties` atau folder `.gradle/`) yang ikut ter-commit.
3. Kembali ke tab **Conversation** dan cek kotak status di bagian bawah:
   - **Jika centang hijau (`This branch has no conflicts with the base branch`):**
     1. Klik tombol hijau **Merge pull request**.
     2. Klik **Confirm merge**.
     3. Beri tahu di grup tim bahwa PR sudah di-merge agar anggota lain bisa menjalankan `git pull origin dev`.
   - **Jika muncul peringatan konflik (`This branch has conflicts that must be resolved`):**
     1. Jangan paksa merge. Minta pemilik PR menjalankan di terminal Android Studio:
     ```bash
     git pull origin dev
     ```
     2. Selesaikan konflik lewat Android Studio (**Git → Resolve Conflicts**), tes **Run (`▶`)**, lalu commit & push ulang:
     ```bash
     git add .
     git commit -m "chore: resolve merge conflict with dev"
     git push
     ```
     3. PR di GitHub akan otomatis berubah jadi hijau dan siap di-merge.
4. **Catatan:** Jangan klik *Delete branch* jika anggota tersebut masih akan melanjutkan pengerjaan di branch fitur yang sama pada hari berikutnya.

#### C. Cara Membuat PR & Merge `dev` → `main` *(Rilis Stabil / Siap Demo — Hanya Ketua Tim / Anggota 1)*
Merge ke `main` **tetap dilakukan lewat Pull Request**, hanya di momen **akhir milestone mingguan** atau **final sebelum demo UAS** setelah semua fitur di `dev` sudah digabung dan lulus uji.

1. **Verifikasi Lokal di Branch `dev` Terlebih Dahulu:**
```bash
git checkout dev
git pull origin dev
```
   - Jalankan aplikasi di Emulator/HP fisik dan pastikan tidak ada *force close* (untuk rilis final, pastikan seluruh 9 poin Checklist QA Bagian 8 lulus dalam Mode Pesawat).
2. Buka repositori GitHub → klik tab **Pull requests** → klik **New pull request**.
3. **Atur arah branch dengan benar:**
   - **`base:`** pilih **`main`**
   - **`compare:`** pilih **`dev`**
   - Pastikan terbaca: `base: main` ← `compare: dev` dengan status **✓ Able to merge**.
4. Isi **Title** dan **Description**:
   - *Contoh Title:* `release: integrasi Milestone Minggu 3` atau `release: CodeBloom v1.0 Siap Demo UAS`
   - *Description:* Rangkum modul apa saja yang sudah terintegrasi dan nyatakan bahwa aplikasi sudah lolos uji build & emulator.
5. Klik **Create pull request**.
6. Tinjau ringkasan di tab **Files changed**, lalu kembali ke tab **Conversation** → klik **Merge pull request** → klik **Confirm merge**.
7. **PENTING:** **Jangan hapus branch `dev`** setelah merge selesai! Branch `dev` tetap dipertahankan sebagai cabang integrasi untuk perbaikan/milestone selanjutnya.
8. Untuk mengambil versi rilis stabil & build APK demo di Android Studio:
```bash
git checkout main
git pull origin main
```
   Lalu klik **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

---

## 11. Blueprint Kode per File (*Code Reference Siap Pakai*)

Seluruh kode di bawah ini menggunakan **1 kontrak package (`com.example.codebloom`)**, nama class, nama method, dan ID yang saling terhubung antar 7 anggota sehingga ketika di-merge ke `dev` langsung cocok satu sama lain.

---

### 11.1 Kode Milik Anggota 1 (Syafiq) — Navigasi, MainActivity & Auth ✅ SUDAH DIIMPLEMENTASIKAN

#### File 1: `app/src/main/res/menu/bottom_nav_menu.xml` *(✅ Sudah ada di repo)*
```xml
<?xml version="1.0" encoding="utf-8"?>
<menu xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:id="@+id/homeFragment"
        android:icon="@drawable/ic_nav_home"
        android:title="Beranda" />
    <item
        android:id="@+id/galleryFragment"
        android:icon="@drawable/ic_nav_gallery"
        android:title="Galeri" />
    <item
        android:id="@+id/profileFragment"
        android:icon="@drawable/ic_nav_profile"
        android:title="Profil" />
</menu>
```

#### File 2: `app/src/main/res/layout/activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/surface_page_bg">

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/nav_host_fragment"
        android:name="androidx.navigation.fragment.NavHostFragment"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:defaultNavHost="true"
        app:navGraph="@navigation/nav_graph"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toTopOf="@id/bottom_nav"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

    <com.google.android.material.bottomnavigation.BottomNavigationView
        android:id="@+id/bottom_nav"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:background="@color/surface_card"
        app:menu="@menu/bottom_nav_menu"
        app:itemIconTint="@color/brand_leaf_green"
        app:itemTextColor="@color/text_primary"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

#### File 3: `app/src/main/res/navigation/nav_graph.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/nav_graph"
    app:startDestination="@id/loginFragment">

    <fragment
        android:id="@+id/loginFragment"
        android:name="com.example.codebloom.ui.auth.LoginFragment"
        android:label="Login" />

    <fragment
        android:id="@+id/registerFragment"
        android:name="com.example.codebloom.ui.auth.RegisterFragment"
        android:label="Daftar Akun" />

    <fragment
        android:id="@+id/homeFragment"
        android:name="com.example.codebloom.ui.home.HomeFragment"
        android:label="Beranda" />

    <fragment
        android:id="@+id/chapterMapFragment"
        android:name="com.example.codebloom.ui.home.ChapterMapFragment"
        android:label="Peta Materi" />

    <fragment
        android:id="@+id/galleryFragment"
        android:name="com.example.codebloom.ui.gallery.GalleryFragment"
        android:label="Galeri" />

    <fragment
        android:id="@+id/profileFragment"
        android:name="com.example.codebloom.ui.profile.ProfileFragment"
        android:label="Profil" />

    <fragment
        android:id="@+id/quizFragment"
        android:name="com.example.codebloom.ui.quiz.QuizFragment"
        android:label="Kuis" />

    <fragment
        android:id="@+id/victoryFragment"
        android:name="com.example.codebloom.ui.quiz.VictoryFragment"
        android:label="Victory" />

    <fragment
        android:id="@+id/failedFragment"
        android:name="com.example.codebloom.ui.quiz.FailedFragment"
        android:label="Gagal" />
</navigation>
```

#### File 4: `app/src/main/java/com/kelompok/codebloom/MainActivity.kt`
```kotlin
package com.example.codebloom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)

        // Tampilkan Bottom Navigation hanya di 3 tab utama (Beranda, Galeri, Profil)
        val topLevelScreens = setOf(R.id.homeFragment, R.id.galleryFragment, R.id.profileFragment)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.bottomNav.visibility =
                if (destination.id in topLevelScreens) View.VISIBLE else View.GONE
        }

        // Auto-Login jika sesi akun masih aktif
        val session = SessionManager(this)
        if (savedInstanceState == null && session.isLoggedIn()) {
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .build()
            navController.navigate(R.id.homeFragment, null, navOptions)
        }
    }
}
```

#### File 5: `app/src/main/java/com/kelompok/codebloom/ui/auth/LoginFragment.kt`
```kotlin
package com.example.codebloom.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var authRepository: AuthRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authRepository = AuthRepository(requireContext())

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val result = authRepository.login(email, password)
                if (result.isSuccess) {
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build()
                    findNavController().navigate(R.id.homeFragment, null, navOptions)
                } else {
                    Toast.makeText(requireContext(), result.exceptionOrNull()?.message ?: "Login gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnGoToRegister.setOnClickListener {
            findNavController().navigate(R.id.registerFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

#### File 6: `app/src/main/java/com/kelompok/codebloom/ui/auth/RegisterFragment.kt`
```kotlin
package com.example.codebloom.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentRegisterBinding
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var authRepository: AuthRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authRepository = AuthRepository(requireContext())

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        val updateValidationUi = {
            val emailValid = Patterns.EMAIL_ADDRESS.matcher(binding.etEmail.text.toString().trim()).matches()
            val pass = binding.etPassword.text.toString()
            val confirm = binding.etConfirmPassword.text.toString()
            val passValid = pass.length >= 6 && pass == confirm

            binding.tvCheckEmail.text = if (emailValid) "✓ Format email valid" else "• Masukkan format email valid"
            binding.tvCheckPassword.text = if (passValid) "✓ Password minimal 6 karakter & cocok" else "• Password min. 6 karakter & harus cocok"
            binding.btnRegister.isEnabled = emailValid && passValid && binding.etFullName.text.toString().trim().length >= 2
        }

        binding.etFullName.doAfterTextChanged { updateValidationUi() }
        binding.etEmail.doAfterTextChanged { updateValidationUi() }
        binding.etPassword.doAfterTextChanged { updateValidationUi() }
        binding.etConfirmPassword.doAfterTextChanged { updateValidationUi() }
        updateValidationUi()

        binding.btnRegister.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            viewLifecycleOwner.lifecycleScope.launch {
                val result = authRepository.register(name, email, password)
                if (result.isSuccess) {
                    val navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build()
                    findNavController().navigate(R.id.homeFragment, null, navOptions)
                } else {
                    Toast.makeText(requireContext(), result.exceptionOrNull()?.message ?: "Gagal daftar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

---

### 11.2 Kode Milik Anggota 3 (Zacky Alan) — Room Database, Session & Repository

#### File 1: `app/src/main/java/com/example/codebloom/data/local/entity/UserEntity.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val totalXp: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
```

#### File 2: `app/src/main/java/com/example/codebloom/data/local/entity/ChapterProgressEntity.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val chapterNumber: Int,      // 1 = Bunga, 2 = Roket, 3 = Robot
    val themeType: String,       // "FLOWER", "ROCKET", "ROBOT"
    val highestStage: Int = 1,   // 1..5
    val isUnlocked: Boolean = false,
    val isCompleted: Boolean = false,
    val isPerfect: Boolean = false,
    val bestScoreXp: Int = 0
)
```

#### File 3: `app/src/main/java/com/example/codebloom/data/local/entity/QuizHistoryEntity.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val chapterNumber: Int,
    val chapterTitle: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val earnedXp: Int,
    val isVictory: Boolean,
    val playedAt: Long = System.currentTimeMillis()
)
```

#### File 4: `app/src/main/java/com/example/codebloom/data/local/UserDao.kt`, `ProgressDao.kt`, & `HistoryDao.kt` *(🆕 BUAT 3 FILE BARU di `data/local/`)*
```kotlin
package com.example.codebloom.data.local

import androidx.room.*
import com.example.codebloom.data.local.entity.*

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findById(userId: Int): UserEntity?

    @Query("UPDATE users SET totalXp = totalXp + :xpDelta, lastActiveDate = :now WHERE id = :userId")
    suspend fun addXp(userId: Int, xpDelta: Int, now: Long = System.currentTimeMillis())
}

@Dao
interface ProgressDao {
    @Insert
    suspend fun insertAll(items: List<ChapterProgressEntity>)

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId ORDER BY chapterNumber ASC")
    suspend fun getProgressByUser(userId: Int): List<ChapterProgressEntity>

    @Query("SELECT * FROM chapter_progress WHERE userId = :userId AND chapterNumber = :chapter LIMIT 1")
    suspend fun getChapter(userId: Int, chapter: Int): ChapterProgressEntity?

    @Update
    suspend fun updateChapter(item: ChapterProgressEntity)
}

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertHistory(item: QuizHistoryEntity)

    @Query("SELECT * FROM quiz_history WHERE userId = :userId ORDER BY playedAt DESC LIMIT 10")
    suspend fun getRecentHistory(userId: Int): List<QuizHistoryEntity>

    @Query("SELECT * FROM quiz_history WHERE userId = :userId")
    suspend fun getAllHistory(userId: Int): List<QuizHistoryEntity>
}
```

#### File 5: `app/src/main/java/com/example/codebloom/data/local/AppDatabase.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.codebloom.data.local.entity.*

@Database(
    entities = [UserEntity::class, ChapterProgressEntity::class, QuizHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun progressDao(): ProgressDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "codebloom_database.db"
                ).build().also { INSTANCE = it }
            }
    }
}
```

#### File 6: `app/src/main/java/com/example/codebloom/data/model/QuestionModel.kt` *(🆕 BUAT FILE BARU)* & `app/src/main/java/com/example/codebloom/data/prefs/SessionManager.kt` *(✅ SUDAH ADA di repo)*
```kotlin
package com.example.codebloom.data.model

data class QuestionModel(
    val id: String,
    val chapter: Int,
    val stageOrder: Int,
    val topicBadge: String,
    val codeSnippet: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
```
```kotlin
package com.example.codebloom.data.prefs

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("codebloom_session", Context.MODE_PRIVATE)

    fun saveActiveUserId(userId: Int) = prefs.edit().putInt("active_user_id", userId).apply()
    fun getActiveUserId(): Int = prefs.getInt("active_user_id", -1)
    fun isLoggedIn(): Boolean = getActiveUserId() != -1
    fun clearSession() = prefs.edit().remove("active_user_id").apply()

    fun setSoundHapticEnabled(enabled: Boolean) = prefs.edit().putBoolean("sound_haptic", enabled).apply()
    fun isSoundHapticEnabled(): Boolean = prefs.getBoolean("sound_haptic", true)
}
```

#### File 7: `app/src/main/java/com/example/codebloom/data/repository/AuthRepository.kt` *(✏️ UBAH FILE YANG SUDAH ADA)* & `app/src/main/java/com/example/codebloom/data/repository/QuizRepository.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.data.repository

import android.content.Context
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.local.entity.UserEntity
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.utils.PasswordHasher

class AuthRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val session = SessionManager(context)

    suspend fun register(fullName: String, email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        if (db.userDao().findByEmail(cleanEmail) != null) {
            return Result.failure(Exception("Email sudah terdaftar, silakan login."))
        }
        val newUser = UserEntity(
            fullName = fullName.trim(),
            email = cleanEmail,
            passwordHash = PasswordHasher.hash(cleanEmail, password)
        )
        val userId = db.userDao().insertUser(newUser).toInt()

        // Inisialisasi 3 Bab: Bab 1 terbuka, Bab 2 & 3 terkunci
        db.progressDao().insertAll(
            listOf(
                ChapterProgressEntity(userId = userId, chapterNumber = 1, themeType = "FLOWER", isUnlocked = true),
                ChapterProgressEntity(userId = userId, chapterNumber = 2, themeType = "ROCKET", isUnlocked = false),
                ChapterProgressEntity(userId = userId, chapterNumber = 3, themeType = "ROBOT", isUnlocked = false)
            )
        )
        session.saveActiveUserId(userId)
        return Result.success(newUser.copy(id = userId))
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = db.userDao().findByEmail(cleanEmail)
            ?: return Result.failure(Exception("Akun tidak ditemukan."))
        val expectedHash = PasswordHasher.hash(cleanEmail, password)
        if (user.passwordHash != expectedHash) {
            return Result.failure(Exception("Password salah."))
        }
        session.saveActiveUserId(user.id)
        return Result.success(user)
    }

    fun logout() = session.clearSession()
    fun getActiveUserId(): Int = session.getActiveUserId()
}
```
```kotlin
package com.example.codebloom.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.data.model.QuestionModel

class QuizRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)

    fun loadQuestionsByChapter(chapterNumber: Int): List<QuestionModel> {
        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        val type = object : TypeToken<List<QuestionModel>>() {}.type
        val all: List<QuestionModel> = Gson().fromJson(json, type)
        return all.filter { it.chapter == chapterNumber }.sortedBy { it.stageOrder }.take(4)
    }

    suspend fun saveSessionResult(
        userId: Int,
        chapterNumber: Int,
        correctCount: Int,
        totalQuestions: Int,
        earnedXp: Int,
        livesLeft: Int,
        isVictory: Boolean
    ) {
        val title = when (chapterNumber) {
            1 -> "Bab 1 · Dasar Kotlin"
            2 -> "Bab 2 · Kondisi & Loop"
            else -> "Bab 3 · OOP & Android"
        }

        // 1. Catat ke Riwayat Kuis Terakhir (tampil di Profil)
        db.historyDao().insertHistory(
            QuizHistoryEntity(
                userId = userId,
                chapterNumber = chapterNumber,
                chapterTitle = title,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                earnedXp = earnedXp,
                isVictory = isVictory
            )
        )

        // 2. Update XP user & progres bab jika menang
        if (earnedXp > 0) db.userDao().addXp(userId, earnedXp)

        val current = db.progressDao().getChapter(userId, chapterNumber)
        if (current != null) {
            val newStage = if (isVictory) 5 else maxOf(current.highestStage, correctCount + 1).coerceAtMost(4)
            db.progressDao().updateChapter(
                current.copy(
                    highestStage = maxOf(current.highestStage, newStage),
                    isCompleted = current.isCompleted || isVictory,
                    isPerfect = current.isPerfect || (isVictory && livesLeft == 3),
                    bestScoreXp = maxOf(current.bestScoreXp, earnedXp)
                )
            )
        }

        // 3. Buka kunci Bab berikutnya jika menang
        if (isVictory && chapterNumber < 3) {
            val nextChapter = db.progressDao().getChapter(userId, chapterNumber + 1)
            if (nextChapter != null && !nextChapter.isUnlocked) {
                db.progressDao().updateChapter(nextChapter.copy(isUnlocked = true))
            }
        }
    }
}
```

---

### 11.3 Kode Milik Anggota 4 (Zahra) — Beranda, Peta Materi & Profil

> **Layout XML yang perlu dibuat baru oleh Zahra** di folder `app/src/main/res/layout/`: `fragment_home.xml`, `fragment_chapter_map.xml`, `fragment_profile.xml`, dan `item_history.xml`.

#### File 1: `app/src/main/java/com/example/codebloom/ui/home/HomeFragment.kt` *(✏️ UBAH FILE PLACEHOLDER YANG SUDAH ADA)*
```kotlin
package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getInstance(requireContext())
        val userId = SessionManager(requireContext()).getActiveUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            val user = db.userDao().findById(userId) ?: return@launch
            val chapters = db.progressDao().getProgressByUser(userId)
            val histories = db.historyDao().getAllHistory(userId)

            val level = 1 + (user.totalXp / 300)
            val completed = chapters.count { it.isCompleted }
            val totalCorrect = histories.sumOf { it.correctCount }
            val totalQ = histories.sumOf { it.totalQuestions }
            val accuracy = if (totalQ > 0) (totalCorrect * 100) / totalQ else 0
            val activeChapter = chapters.firstOrNull { it.isUnlocked && !it.isCompleted } ?: chapters.last()

            binding.tvGreeting.text = "Halo, ${user.fullName.substringBefore(" ")}!"
            binding.tvSubGreeting.text = "Level $level Coder • ${user.totalXp} XP"
            binding.tvStreak.text = "${user.streakDays} Hari"
            binding.tvAccuracy.text = "$accuracy%"
            binding.tvTotalXp.text = "${user.totalXp}"
            binding.tvCollectionCount.text = "$completed/3"

            binding.tvActiveChapterTitle.text = when (activeChapter.chapterNumber) {
                1 -> "Dasar Pemrograman Kotlin"
                2 -> "Kondisi & Perulangan"
                else -> "OOP & Dasar Android"
            }

            binding.btnContinueQuiz.setOnClickListener {
                findNavController().navigate(R.id.quizFragment, bundleOf("chapterNumber" to activeChapter.chapterNumber))
            }
            binding.btnOpenChapterMap.setOnClickListener {
                findNavController().navigate(R.id.chapterMapFragment)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

#### File 2: `app/src/main/java/com/example/codebloom/ui/home/ChapterMapFragment.kt` *(✏️ UBAH FILE PLACEHOLDER YANG SUDAH ADA)*
```kotlin
package com.example.codebloom.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentChapterMapBinding
import kotlinx.coroutines.launch

class ChapterMapFragment : Fragment() {
    private var _binding: FragmentChapterMapBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChapterMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        val db = AppDatabase.getInstance(requireContext())
        val userId = SessionManager(requireContext()).getActiveUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            val map = db.progressDao().getProgressByUser(userId).associateBy { it.chapterNumber }

            fun bindChapterCard(card: View, chapterNumber: Int) {
                val unlocked = map[chapterNumber]?.isUnlocked == true
                card.alpha = if (unlocked) 1f else 0.55f
                card.setOnClickListener {
                    if (unlocked) {
                        findNavController().navigate(R.id.quizFragment, bundleOf("chapterNumber" to chapterNumber))
                    } else {
                        Snackbar.make(binding.root, "Selesaikan Bab ${chapterNumber - 1} terlebih dahulu!", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }

            bindChapterCard(binding.cardBab1, 1)
            bindChapterCard(binding.cardBab2, 2)
            bindChapterCard(binding.cardBab3, 3)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

#### File 3: `app/src/main/java/com/example/codebloom/ui/profile/ProfileFragment.kt` *(✏️ UBAH FILE PLACEHOLDER YANG SUDAH ADA)* & `app/src/main/java/com/example/codebloom/ui/profile/HistoryAdapter.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.data.repository.AuthRepository
import com.example.codebloom.databinding.FragmentProfileBinding
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val session = SessionManager(requireContext())
        val db = AppDatabase.getInstance(requireContext())
        val userId = session.getActiveUserId()

        // Toggle Efek Suara & Getaran (Haptic)
        binding.switchSoundHaptic.isChecked = session.isSoundHapticEnabled()
        binding.switchSoundHaptic.setOnCheckedChangeListener { _, isChecked ->
            session.setSoundHapticEnabled(isChecked)
        }

        // Load Data Profil & Riwayat Kuis Terakhir (Offline — tanpa Leaderboard)
        viewLifecycleOwner.lifecycleScope.launch {
            val user = db.userDao().findById(userId) ?: return@launch
            val recent = db.historyDao().getRecentHistory(userId)
            val allHistory = db.historyDao().getAllHistory(userId)

            val totalSolved = allHistory.sumOf { it.correctCount }
            val totalQ = allHistory.sumOf { it.totalQuestions }
            val accuracy = if (totalQ > 0) (totalSolved * 100) / totalQ else 0

            binding.tvFullName.text = user.fullName
            binding.tvEmail.text = user.email
            binding.tvLevelXp.text = "Level ${1 + user.totalXp / 300} Coder • ${user.totalXp} XP"
            binding.tvStatAccuracy.text = "$accuracy%"
            binding.tvStatSolved.text = "$totalSolved"
            binding.tvStatStreak.text = "${user.streakDays} Hari"

            binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
            binding.rvHistory.adapter = HistoryAdapter(recent)
        }

        // Logout & hapus back stack
        binding.btnLogout.setOnClickListener {
            AuthRepository(requireContext()).logout()
            val navOptions = NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, true)
                .build()
            findNavController().navigate(R.id.loginFragment, null, navOptions)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```
```kotlin
package com.example.codebloom.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.codebloom.data.local.entity.QuizHistoryEntity
import com.example.codebloom.databinding.ItemQuizHistoryBinding

class HistoryAdapter(private val items: List<QuizHistoryEntity>) :
    RecyclerView.Adapter<HistoryAdapter.VH>() {

    class VH(val binding: ItemQuizHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemQuizHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.tvHistoryTitle.text = item.chapterTitle
        holder.binding.tvHistorySub.text =
            if (item.isVictory) "Selesai Sempurna (${item.correctCount}/${item.totalQuestions})"
            else "Gagal • Salah 3x (${item.correctCount}/${item.totalQuestions})"
        holder.binding.tvHistoryXp.text = if (item.earnedXp > 0) "+${item.earnedXp} XP" else "0 XP"
    }

    override fun getItemCount(): Int = items.size
}
```

---

### 11.4 Kode Milik Anggota 5 (Agnes) — QuizViewModel, Gameplay, Victory & Gagal

> **Layout XML yang perlu dibuat baru oleh Agnes** di folder `app/src/main/res/layout/`: `fragment_quiz.xml`, `fragment_victory.xml`, dan `fragment_failed.xml`.

#### File 1: `app/src/main/java/com/example/codebloom/ui/quiz/QuizViewModel.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.ui.quiz

import androidx.lifecycle.ViewModel
import com.example.codebloom.data.model.QuestionModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class QuizStatus { PLAYING, VICTORY, FAILED }

data class QuizUiState(
    val chapterNumber: Int = 1,
    val questions: List<QuestionModel> = emptyList(),
    val currentIndex: Int = 0,
    val currentStage: Int = 1,       // 1..5
    val lives: Int = 3,
    val earnedXp: Int = 0,
    val correctCount: Int = 0,
    val lastSelectedIndex: Int? = null,
    val isLastCorrect: Boolean? = null,
    val status: QuizStatus = QuizStatus.PLAYING
) {
    val currentQuestion: QuestionModel? get() = questions.getOrNull(currentIndex)
}

class QuizViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState

    fun startChapter(chapterNumber: Int, questions: List<QuestionModel>) {
        _uiState.value = QuizUiState(chapterNumber = chapterNumber, questions = questions)
    }

    /** Mengembalikan true jika jawaban benar, false jika salah */
    fun checkAnswer(selectedIndex: Int): Boolean {
        val state = _uiState.value
        val question = state.currentQuestion ?: return false
        val isCorrect = selectedIndex == question.correctIndex

        if (isCorrect) {
            _uiState.update {
                it.copy(
                    earnedXp = it.earnedXp + 100,
                    correctCount = it.correctCount + 1,
                    currentStage = (it.currentStage + 1).coerceAtMost(5),
                    lastSelectedIndex = selectedIndex,
                    isLastCorrect = true
                )
            }
        } else {
            val remainingLives = (state.lives - 1).coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    lives = remainingLives,
                    lastSelectedIndex = selectedIndex,
                    isLastCorrect = false,
                    status = if (remainingLives == 0) QuizStatus.FAILED else QuizStatus.PLAYING
                )
            }
        }
        return isCorrect
    }

    /** Dipanggil setelah delay animasi jawaban benar */
    fun proceedAfterCorrect() {
        _uiState.update { state ->
            val nextIdx = state.currentIndex + 1
            if (nextIdx >= state.questions.size) {
                state.copy(
                    earnedXp = state.earnedXp + 100, // Bonus selesai bab -> total 500 XP
                    status = QuizStatus.VICTORY
                )
            } else {
                state.copy(
                    currentIndex = nextIdx,
                    lastSelectedIndex = null,
                    isLastCorrect = null
                )
            }
        }
    }

    fun clearSelectionAfterWrong() {
        _uiState.update { it.copy(lastSelectedIndex = null, isLastCorrect = null) }
    }
}
```

#### File 2: `app/src/main/java/com/example/codebloom/ui/quiz/QuizFragment.kt` *(✏️ UBAH FILE PLACEHOLDER YANG SUDAH ADA)*
```kotlin
package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.example.codebloom.R
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.data.repository.QuizRepository
import com.example.codebloom.databinding.FragmentQuizBinding
import com.example.codebloom.utils.SoundHapticHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class QuizFragment : Fragment() {
    private var _binding: FragmentQuizBinding? = null
    private val binding get() = _binding!!
    private val viewModel: QuizViewModel by viewModels()

    private lateinit var quizRepo: QuizRepository
    private lateinit var soundHaptic: SoundHapticHelper
    private var isLocked = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        quizRepo = QuizRepository(requireContext())
        soundHaptic = SoundHapticHelper(requireContext())

        val chapter = arguments?.getInt("chapterNumber", 1) ?: 1
        if (viewModel.uiState.value.questions.isEmpty()) {
            viewModel.startChapter(chapter, quizRepo.loadQuestionsByChapter(chapter))
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        val optionButtons = listOf(binding.btnOptionA, binding.btnOptionB, binding.btnOptionC, binding.btnOptionD)
        optionButtons.forEachIndexed { idx, btn ->
            btn.setOnClickListener { onOptionClicked(idx) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state -> renderState(state) }
        }
    }

    private fun renderState(state: QuizUiState) {
        val q = state.currentQuestion ?: return
        binding.tvHeaderTitle.text = "Bab ${state.chapterNumber} • Soal ${state.currentIndex + 1} / 5"
        binding.tvXp.text = "${state.earnedXp} XP"
        binding.tvLives.text = "❤️".repeat(state.lives) + "🤍".repeat(3 - state.lives)
        binding.tvTopicBadge.text = q.topicBadge
        binding.tvCodeSnippet.text = q.codeSnippet
        binding.tvQuestion.text = q.question

        // Update gambar objek progresif di BuilderStageView (Anggota 6)
        binding.builderStageView.setStage(state.chapterNumber, state.currentStage, isFailed = false)

        val buttons = listOf(binding.btnOptionA, binding.btnOptionB, binding.btnOptionC, binding.btnOptionD)
        val letters = listOf("A", "B", "C", "D")
        buttons.forEachIndexed { i, btn ->
            btn.text = "${letters[i]}   ${q.options.getOrElse(i) { "" }}"
            val bgColor = when {
                state.lastSelectedIndex == i && state.isLastCorrect == true -> R.color.brand_mint_soft
                state.lastSelectedIndex == i && state.isLastCorrect == false -> R.color.status_danger_soft
                else -> R.color.surface_card
            }
            btn.setBackgroundColor(ContextCompat.getColor(requireContext(), bgColor))
        }
    }

    private fun onOptionClicked(selectedIndex: Int) {
        if (isLocked) return
        isLocked = true

        val correct = viewModel.checkAnswer(selectedIndex)
        val userId = SessionManager(requireContext()).getActiveUserId()

        viewLifecycleOwner.lifecycleScope.launch {
            if (correct) {
                soundHaptic.playCorrect()
                delay(750)
                viewModel.proceedAfterCorrect()
                val updated = viewModel.uiState.value
                if (updated.status == QuizStatus.VICTORY) {
                    soundHaptic.playVictory()
                    quizRepo.saveSessionResult(
                        userId, updated.chapterNumber, updated.correctCount,
                        updated.questions.size, updated.earnedXp, updated.lives, true
                    )
                    findNavController().navigate(
                        R.id.victoryFragment,
                        bundleOf(
                            "chapterNumber" to updated.chapterNumber,
                            "earnedXp" to updated.earnedXp,
                            "livesLeft" to updated.lives
                        )
                    )
                }
            } else {
                soundHaptic.playWrong()
                binding.builderStageView.playShakeAnimation()
                val updated = viewModel.uiState.value
                if (updated.status == QuizStatus.FAILED) {
                    soundHaptic.playCollapse()
                    quizRepo.saveSessionResult(
                        userId, updated.chapterNumber, updated.correctCount,
                        updated.questions.size, updated.earnedXp, 0, false
                    )
                    delay(800)
                    findNavController().navigate(
                        R.id.failedFragment,
                        bundleOf(
                            "chapterNumber" to updated.chapterNumber,
                            "lastQuestionJson" to Gson().toJson(updated.currentQuestion),
                            "selectedIndex" to selectedIndex
                        )
                    )
                } else {
                    delay(850)
                    viewModel.clearSelectionAfterWrong()
                }
            }
            isLocked = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundHaptic.release()
        _binding = null
    }
}
```

#### File 3: `app/src/main/java/com/example/codebloom/ui/quiz/VictoryFragment.kt` & `FailedFragment.kt` *(✏️ UBAH 2 FILE PLACEHOLDER YANG SUDAH ADA di `ui/quiz/`)*
```kotlin
package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.codebloom.R
import com.example.codebloom.databinding.FragmentVictoryBinding

class VictoryFragment : Fragment() {
    private var _binding: FragmentVictoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVictoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val chapter = arguments?.getInt("chapterNumber", 1) ?: 1
        val earnedXp = arguments?.getInt("earnedXp", 500) ?: 500
        val livesLeft = arguments?.getInt("livesLeft", 3) ?: 3

        binding.builderStageView.setStage(chapter, stage = 5, isFailed = false)
        binding.tvVictoryTitle.text = when (chapter) {
            1 -> "BUNGA MEKAR SEMPURNA!"
            2 -> "ROKET SIAP MELUNCUR!"
            else -> "ROBOT AKTIF SEMPURNA!"
        }
        binding.tvBadgePerfect.visibility = if (livesLeft == 3) View.VISIBLE else View.GONE
        binding.tvScoreXp.text = "+$earnedXp"
        binding.tvLivesLeft.text = "$livesLeft/3"

        if (chapter < 3) {
            binding.btnPrimaryAction.text = "Lanjut Bab ${chapter + 1}"
            binding.btnPrimaryAction.setOnClickListener {
                findNavController().navigate(R.id.quizFragment, bundleOf("chapterNumber" to chapter + 1))
            }
        } else {
            binding.btnPrimaryAction.text = "Lihat Galeri Koleksi"
            binding.btnPrimaryAction.setOnClickListener {
                findNavController().navigate(R.id.galleryFragment)
            }
        }
        binding.btnSecondaryAction.setOnClickListener { findNavController().navigate(R.id.galleryFragment) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```
```kotlin
package com.example.codebloom.ui.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.example.codebloom.R
import com.example.codebloom.data.model.QuestionModel
import com.example.codebloom.databinding.FragmentFailedBinding

class FailedFragment : Fragment() {
    private var _binding: FragmentFailedBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFailedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val chapter = arguments?.getInt("chapterNumber", 1) ?: 1
        val questionJson = arguments?.getString("lastQuestionJson")
        val selectedIndex = arguments?.getInt("selectedIndex", 0) ?: 0
        val letters = listOf("A", "B", "C", "D")

        binding.builderStageView.setStage(chapter, stage = 1, isFailed = true)
        binding.tvFailedTitle.text = when (chapter) {
            1 -> "Yah, Bungamu Runtuh!"
            2 -> "Yah, Roket Gagal Meluncur!"
            else -> "Yah, Robot Korslet!"
        }

        if (!questionJson.isNullOrEmpty()) {
            val q = Gson().fromJson(questionJson, QuestionModel::class.java)
            binding.tvWrongAnswer.text = "${letters[selectedIndex]}  ${q.options[selectedIndex]}  ✗ Jawabanmu"
            binding.tvCorrectAnswer.text = "${letters[q.correctIndex]}  ${q.options[q.correctIndex]}  ✓ Jawaban Benar"
            binding.tvExplanation.text = "Pembahasan: ${q.explanation}"
        }

        binding.btnRetry.setOnClickListener {
            findNavController().navigate(R.id.quizFragment, bundleOf("chapterNumber" to chapter))
        }
        binding.btnBackToMap.setOnClickListener {
            findNavController().navigate(R.id.chapterMapFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

---

### 11.5 Kode Milik Anggota 6 (Zazkia) — BuilderStageView, SoundHapticHelper & Galeri

> **Layout XML yang perlu dibuat baru oleh Zazkia** di folder `app/src/main/res/layout/`: `fragment_gallery.xml` dan `item_gallery_card.xml`.

#### File 1: `app/src/main/java/com/example/codebloom/ui/builder/BuilderStageView.kt` *(🆕 BUAT PACKAGE `ui.builder` & FILE BARU)*
```kotlin
package com.example.codebloom.ui.builder

import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.example.codebloom.R

class BuilderStageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val imageView = ImageView(context).apply {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    private var lastDrawableRes = -1

    init {
        addView(imageView)
    }

    fun setStage(chapter: Int, stage: Int, isFailed: Boolean = false) {
        val drawableRes = resolveDrawable(chapter, stage, isFailed)
        if (drawableRes == lastDrawableRes) return
        lastDrawableRes = drawableRes

        imageView.setImageResource(drawableRes)
        // Animasi tumbuh / pasang bagian baru
        imageView.scaleX = 0.82f
        imageView.scaleY = 0.82f
        imageView.alpha = 0.4f
        imageView.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(320)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()
    }

    fun playShakeAnimation() {
        ObjectAnimator.ofFloat(
            imageView, "translationX",
            0f, -18f, 18f, -14f, 14f, -8f, 8f, 0f
        ).apply {
            duration = 380
            start()
        }
    }

    companion object {
        fun resolveDrawable(chapter: Int, stage: Int, isFailed: Boolean): Int = when (chapter) {
            1 -> if (isFailed) R.drawable.ic_flower_failed else when (stage) {
                1 -> R.drawable.ic_flower_1_pot
                2 -> R.drawable.ic_flower_2_stem
                3 -> R.drawable.ic_flower_3_leaf
                4 -> R.drawable.ic_flower_4_bud
                else -> R.drawable.ic_flower_5_bloom
            }
            2 -> if (isFailed) R.drawable.ic_rocket_failed else when (stage) {
                1 -> R.drawable.ic_rocket_1_nozzle
                2 -> R.drawable.ic_rocket_2_body
                3 -> R.drawable.ic_rocket_3_fins
                4 -> R.drawable.ic_rocket_4_cone
                else -> R.drawable.ic_rocket_5_launch
            }
            else -> if (isFailed) R.drawable.ic_robot_failed else when (stage) {
                1 -> R.drawable.ic_robot_1_legs
                2 -> R.drawable.ic_robot_2_torso
                3 -> R.drawable.ic_robot_3_arms
                4 -> R.drawable.ic_robot_4_head
                else -> R.drawable.ic_robot_5_active
            }
        }
    }
}
```

#### File 2: `app/src/main/java/com/example/codebloom/utils/SoundHapticHelper.kt` *(🆕 BUAT FILE BARU)*
> [!NOTE]
> Tambahkan `<uses-permission android:name="android.permission.VIBRATE" />` di `AndroidManifest.xml` (cukup sekali oleh Anggota 1 atau Anggota 6) agar fitur getaran tidak error.
```kotlin
package com.example.codebloom.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.codebloom.R
import com.example.codebloom.data.prefs.SessionManager

class SoundHapticHelper(private val context: Context) {
    private val session = SessionManager(context)
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()

    private val sfxCorrect = soundPool.load(context, R.raw.sfx_correct, 1)
    private val sfxWrong = soundPool.load(context, R.raw.sfx_wrong, 1)
    private val sfxVictory = soundPool.load(context, R.raw.sfx_victory, 1)
    private val sfxCollapse = soundPool.load(context, R.raw.sfx_collapse, 1)

    fun playCorrect() { play(sfxCorrect); vibrate(45) }
    fun playWrong() { play(sfxWrong); vibrate(140) }
    fun playVictory() { play(sfxVictory); vibrate(90) }
    fun playCollapse() { play(sfxCollapse); vibrate(260) }

    private fun play(soundId: Int) {
        if (session.isSoundHapticEnabled()) soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(ms: Long) {
        if (!session.isSoundHapticEnabled()) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(ms)
        }
    }

    fun release() = soundPool.release()
}
```

#### File 3: `app/src/main/java/com/example/codebloom/ui/gallery/GalleryFragment.kt` *(✏️ UBAH FILE PLACEHOLDER YANG SUDAH ADA)* & `app/src/main/java/com/example/codebloom/ui/gallery/GalleryAdapter.kt` *(🆕 BUAT FILE BARU)*
```kotlin
package com.example.codebloom.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.example.codebloom.R
import com.example.codebloom.data.local.AppDatabase
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.data.prefs.SessionManager
import com.example.codebloom.databinding.FragmentGalleryBinding
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {
    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!
    private var allItems: List<ChapterProgressEntity> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = AppDatabase.getInstance(requireContext())
        val userId = SessionManager(requireContext()).getActiveUserId()

        binding.rvGallery.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            allItems = db.progressDao().getProgressByUser(userId)
            val completed = allItems.count { it.isCompleted }
            val perfect = allItems.count { it.isPerfect }
            binding.tvGallerySummary.text = "$completed Selesai • $perfect Perfect"
            applyFilter("ALL")
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipCompleted -> applyFilter("COMPLETED")
                R.id.chipInProgress -> applyFilter("PROGRESS")
                R.id.chipLocked -> applyFilter("LOCKED")
                else -> applyFilter("ALL")
            }
        }
    }

    private fun applyFilter(filter: String) {
        val filtered = when (filter) {
            "COMPLETED" -> allItems.filter { it.isCompleted }
            "PROGRESS" -> allItems.filter { it.isUnlocked && !it.isCompleted }
            "LOCKED" -> allItems.filter { !it.isUnlocked }
            else -> allItems
        }
        binding.rvGallery.adapter = GalleryAdapter(filtered) { item ->
            if (item.isUnlocked) {
                findNavController().navigate(R.id.quizFragment, bundleOf("chapterNumber" to item.chapterNumber))
            } else {
                Snackbar.make(binding.root, "Selesaikan Bab ${item.chapterNumber - 1} untuk membuka objek ini.", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```
```kotlin
package com.example.codebloom.ui.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.codebloom.data.local.entity.ChapterProgressEntity
import com.example.codebloom.databinding.ItemGalleryCardBinding
import com.example.codebloom.ui.builder.BuilderStageView

class GalleryAdapter(
    private val items: List<ChapterProgressEntity>,
    private val onClick: (ChapterProgressEntity) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.VH>() {

    class VH(val binding: ItemGalleryCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemGalleryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.ivThumb.setImageResource(
            BuilderStageView.resolveDrawable(item.chapterNumber, item.highestStage, isFailed = false)
        )
        holder.binding.tvObjectName.text = when (item.chapterNumber) {
            1 -> "Bunga Matahari"
            2 -> "Roket Luar Angkasa"
            else -> "Robot Mini OOP"
        }
        holder.binding.tvStatus.text = when {
            item.isCompleted -> "Selesai • Tahap 5/5"
            item.isUnlocked -> "Sedang Dirakit • Tahap ${item.highestStage}/5"
            else -> "Terkunci"
        }
        holder.binding.badgePerfect.visibility = if (item.isPerfect) View.VISIBLE else View.GONE
        holder.binding.root.alpha = if (item.isUnlocked) 1f else 0.55f
        holder.binding.root.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}
```

---

### 11.6 Kode Milik Anggota 7 (Hairun) — File Awal `app/src/main/assets/questions.json` *(🆕 BUAT FOLDER `assets` & FILE BARU)*

Salin 12 soal inti berikut sebagai dasar (sinkron 100% dengan Figma), lalu Anggota 7 tinggal melanjutkan penambahan hingga 10–15 soal per bab (total 30–45 soal):

```json
[
  {
    "id": "b1_q1",
    "chapter": 1,
    "stageOrder": 1,
    "topicBadge": "KOTLIN DASAR • VARIABEL",
    "codeSnippet": "val x = 10\nval y = 5\nprintln(x + y)",
    "question": "Apa output dari potongan kode Kotlin di atas?",
    "options": ["105", "15", "x + y", "Error"],
    "correctIndex": 1,
    "explanation": "Operator + pada tipe Int menjumlahkan 10 dan 5 sehingga mencetak 15."
  },
  {
    "id": "b1_q2",
    "chapter": 1,
    "stageOrder": 2,
    "topicBadge": "KOTLIN DASAR • STRING",
    "codeSnippet": "val kata = \"Code\"\nprintln(kata.length)",
    "question": "Berapa nilai yang dicetak oleh kata.length?",
    "options": ["3", "5", "4", "Code"],
    "correctIndex": 2,
    "explanation": "Properti .length menghitung jumlah karakter pada string \"Code\", yaitu 4."
  },
  {
    "id": "b1_q3",
    "chapter": 1,
    "stageOrder": 3,
    "topicBadge": "KOTLIN DASAR • BOOLEAN",
    "codeSnippet": "val hasil = (5 > 3) && (2 > 8)\nprintln(hasil)",
    "question": "Apa hasil evaluasi logika boolean di atas?",
    "options": ["false", "true", "null", "5"],
    "correctIndex": 0,
    "explanation": "Operator && bernilai true hanya jika kedua sisi benar; karena 2 > 8 salah, hasilnya false."
  },
  {
    "id": "b1_q4",
    "chapter": 1,
    "stageOrder": 4,
    "topicBadge": "KOTLIN DASAR • LIST",
    "codeSnippet": "val nums = listOf(2, 4, 6)\nval total = nums.sum()\nprintln(total)",
    "question": "Apa output yang dicetak oleh nums.sum()?",
    "options": ["246", "6", "12", "Error"],
    "correctIndex": 2,
    "explanation": "Method .sum() menjumlahkan seluruh elemen list (2 + 4 + 6 = 12)."
  },
  {
    "id": "b2_q1",
    "chapter": 2,
    "stageOrder": 1,
    "topicBadge": "KONDISI • IF-ELSE",
    "codeSnippet": "val n = 7\nval s = if (n % 2 == 0) \"Genap\" else \"Ganjil\"\nprintln(s)",
    "question": "Apa output dari percabangan if-else di atas?",
    "options": ["Genap", "Ganjil", "7", "1"],
    "correctIndex": 1,
    "explanation": "7 dibagi 2 menyisakan 1 (bukan 0), sehingga cabang else (\"Ganjil\") dipilih."
  },
  {
    "id": "b2_q2",
    "chapter": 2,
    "stageOrder": 2,
    "topicBadge": "PERULANGAN • FOR RANGE",
    "codeSnippet": "for (i in 1..3) {\n    print(i)\n}",
    "question": "Output apa yang tampil dari perulangan 1..3?",
    "options": ["123", "12", "0123", "321"],
    "correctIndex": 0,
    "explanation": "Operator range 1..3 bersifat inklusif sehingga mencetak 1, 2, dan 3 tanpa baris baru."
  },
  {
    "id": "b2_q3",
    "chapter": 2,
    "stageOrder": 3,
    "topicBadge": "PERULANGAN • UNTIL",
    "codeSnippet": "for (i in 1 until 5) {\n    print(i)\n}",
    "question": "Apa hasil cetakan range '1 until 5' di Kotlin?",
    "options": ["12345", "2345", "1234", "15"],
    "correctIndex": 2,
    "explanation": "Range 1 until 5 berhenti sebelum 5 (eksklusif), sehingga mencetak 1 sampai 4."
  },
  {
    "id": "b2_q4",
    "chapter": 2,
    "stageOrder": 4,
    "topicBadge": "PERULANGAN • WHILE",
    "codeSnippet": "var x = 0\nwhile (x < 3) { x++ }\nprintln(x)",
    "question": "Berapa nilai akhir variabel x setelah loop selesai?",
    "options": ["0", "2", "4", "3"],
    "correctIndex": 3,
    "explanation": "Loop menambah x dari 0 -> 1 -> 2 -> 3, lalu berhenti saat x < 3 bernilai false."
  },
  {
    "id": "b3_q1",
    "chapter": 3,
    "stageOrder": 1,
    "topicBadge": "OOP KOTLIN • DATA CLASS",
    "codeSnippet": "data class User(val id: Int, val name: String)",
    "question": "Fungsi apa yang otomatis dibuatkan Kotlin pada data class?",
    "options": ["equals(), toString(), copy()", "main() dan run()", "Hanya constructor", "onCreate()"],
    "correctIndex": 0,
    "explanation": "Data class otomatis menghasilkan equals(), hashCode(), toString(), dan copy()."
  },
  {
    "id": "b3_q2",
    "chapter": 3,
    "stageOrder": 2,
    "topicBadge": "OOP KOTLIN • INHERITANCE",
    "codeSnippet": "___ class Animal {\n    fun speak() = println(\"Hi\")\n}",
    "question": "Keyword apa agar class Kotlin bisa diwariskan (inherit)?",
    "options": ["public", "extends", "open", "static"],
    "correctIndex": 2,
    "explanation": "Class di Kotlin secara default bersifat final, sehingga butuh keyword open agar bisa diwarisi."
  },
  {
    "id": "b3_q3",
    "chapter": 3,
    "stageOrder": 3,
    "topicBadge": "ANDROID • LIFECYCLE",
    "codeSnippet": "override fun onCreate(savedInstanceState: Bundle?) {\n    super.onCreate(savedInstanceState)\n}",
    "question": "Kapan callback onCreate() pada Activity dipanggil?",
    "options": ["Saat aplikasi ditutup", "Saat Activity pertama dibuat", "Saat tombol Back ditekan", "Saat layar mati"],
    "correctIndex": 1,
    "explanation": "onCreate() dipanggil pertama kali saat Activity dibuat untuk inisialisasi layout dan data."
  },
  {
    "id": "b3_q4",
    "chapter": 3,
    "stageOrder": 4,
    "topicBadge": "KOTLIN • NULL SAFETY",
    "codeSnippet": "val nama: String? = null\nprintln(nama?.length ?: 0)",
    "question": "Apa output dari operator Elvis (?:) pada kode di atas?",
    "options": ["null", "NullPointerException", "4", "0"],
    "correctIndex": 3,
    "explanation": "Karena nama bernilai null, operator Elvis (?:) mengembalikan nilai default di sebelah kanan yaitu 0."
  }
]
```
