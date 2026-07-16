# AlfaERP

Sistem Informasi Manajemen Alfateka — aplikasi desktop berbasis Java Swing yang mengintegrasikan proses pembelian barang dari supplier, penerimaan barang di gudang, pemantauan stok, penjualan di kasir, hingga pelaporan, dalam satu platform.

Dikembangkan untuk memenuhi tugas Ujian Akhir Semester mata kuliah **Enterprise Resource Planning**, Program Studi Informatika, Fakultas Teknik Komputer, Universitas Cokroaminoto Palopo.

---

## 📋 Daftar Isi

- [Fitur](#-fitur)
- [Teknologi](#-teknologi)
- [Struktur Proyek](#-struktur-proyek)
- [Persyaratan Sistem](#-persyaratan-sistem)
- [Instalasi & Menjalankan Aplikasi](#-instalasi--menjalankan-aplikasi)
- [Hak Akses Pengguna](#-hak-akses-pengguna)
- [Skema Database](#-skema-database)
- [Tim Pengembang](#-tim-pengembang)

---

## ✨ Fitur

| Modul | Deskripsi |
|---|---|
| **Login & Hak Akses** | Autentikasi berbasis role (Admin, Kepala Toko, Kasir, Gudang, Bagian Pembelian) |
| **Dashboard** | Ringkasan transaksi harian, stok kritis, pendapatan, dan riwayat transaksi terbaru |
| **Supplier** | Manajemen data pemasok barang |
| **Barang** | Data master barang dengan relasi wajib ke supplier pemasok (mencegah kesalahan pemesanan lintas supplier) |
| **Pembelian (PO)** | Pembuatan Pesanan Pembelian, dengan daftar barang otomatis terfilter sesuai supplier terpilih |
| **Gudang** | Konfirmasi penerimaan barang dari PO, stok terupdate otomatis |
| **Stok** | Monitoring stok real-time dengan penanda status Kritis/Aman |
| **Kasir** | Transaksi penjualan dengan perhitungan PPN otomatis dan cetak/export struk (PDF) |
| **Laporan** | Rekap penjualan & pembelian per periode, export ke CSV |
| **Pengaturan** | Profil toko, manajemen user, konfigurasi umum (PPN, stok minimum default, notifikasi stok kritis) — khusus Admin |

## 🛠 Teknologi

- **Bahasa:** Java 21
- **UI:** Java Swing (NetBeans GUI Project)
- **Database:** MySQL (dijalankan lokal melalui XAMPP)
- **Build tool:** Ant (`build.xml`, bawaan NetBeans)

## 📁 Struktur Proyek

```
AlfaERP/
├── AlfaERP/                     # Root project NetBeans
│   ├── src/
│   │   ├── Main.java            # Entry point aplikasi
│   │   ├── AppFrame.java        # Frame utama: login, navbar, navigasi antar modul
│   │   ├── KoneksiDB.java       # Konfigurasi koneksi JDBC ke MySQL
│   │   ├── Theme.java           # Warna, font, dan komponen UI terpusat
│   │   ├── Pengaturan.java      # Cache pengaturan aplikasi (in-memory)
│   │   ├── PanelDashboard.java
│   │   ├── PanelSupplier.java
│   │   ├── PanelBarang.java
│   │   ├── PanelPembelian.java
│   │   ├── PanelGudang.java
│   │   ├── PanelStok.java
│   │   ├── PanelKasir.java
│   │   ├── PanelLaporan.java
│   │   ├── PanelPengaturan.java
│   │   └── icon/                # Aset ikon (eye_open.png, eye_closed.png)
│   ├── build.xml                # Build script Ant (bawaan NetBeans)
│   ├── manifest.mf
│   └── nbproject/               # Konfigurasi project NetBeans
├── database/
    └── alfaerp_db.sql           # Skema database lengkap + data awal
```

## 💻 Persyaratan Sistem

- Windows 10 / 11 (64-bit)
- [Java JDK 21](https://www.oracle.com/java/technologies/downloads/) atau lebih baru
- [XAMPP](https://www.apachefriends.org/) (untuk menjalankan MySQL secara lokal)
- [NetBeans IDE](https://netbeans.apache.org/) (opsional, untuk membuka/menjalankan project langsung)
- MySQL Connector/J (JDBC Driver) — biasanya sudah tersedia lewat NetBeans, atau unduh dari [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/)

## 🚀 Instalasi & Menjalankan Aplikasi

1. **Clone repository**
   ```bash
   git clone https://github.com/<username>/<repo>.git
   cd <repo>
   ```

2. **Siapkan database**
   - Jalankan XAMPP, aktifkan modul **Apache** dan **MySQL**.
   - Buka phpMyAdmin (`http://localhost/phpmyadmin`).
   - Import file [`database/alfaerp_db.sql`](database/alfaerp_db.sql) — skema database beserta akun admin awal akan otomatis dibuat.

3. **Cek konfigurasi koneksi**
   - Buka `AlfaERP/src/KoneksiDB.java`.
   - Secara default sudah mengarah ke `localhost:3306`, user `root`, tanpa password. Sesuaikan jika konfigurasi MySQL Anda berbeda.

4. **Jalankan aplikasi**
   - **Via NetBeans:** buka folder `AlfaERP/AlfaERP` sebagai project, lalu klik **Run**.
   - **Via terminal (Ant):**
     ```bash
     cd AlfaERP/AlfaERP
     ant run
     ```

5. **Login**
   - Gunakan akun bawaan dari skema database:
     - Username: `admin`
     - Password: `admin123`
     - Role: `Admin`

## 🔐 Hak Akses Pengguna

| Peran | Menu yang Dapat Diakses |
|---|---|
| **Admin** | Seluruh modul: Dashboard, Supplier, Barang, Pembelian, Gudang, Stok, Kasir, Laporan, Pengaturan |
| **Kepala Toko** | Dashboard, Supplier, Barang, Pembelian, Stok, Laporan |
| **Bagian Pembelian** | Supplier, Barang, Pembelian, Stok |
| **Petugas Gudang** | Stok, Gudang |
| **Kasir** | Stok, Kasir |

## 🗄 Skema Database

Struktur lengkap 9 tabel (`tb_pengguna`, `tb_supplier`, `tb_barang`, `tb_stok`, `tb_pembelian`, `tb_detail_pembelian`, `tb_penjualan`, `tb_detail_penjualan`, `tb_pengaturan`) beserta relasi antar tabel tersedia di [`database/alfaerp_db.sql`](database/alfaerp_db.sql).

Poin penting: setiap barang di `tb_barang` **wajib** terhubung ke satu `id_supplier`. Relasi ini memastikan saat membuat Pesanan Pembelian (PO), daftar barang yang muncul otomatis terfilter sesuai supplier yang dipilih — sehingga tidak mungkin memesan barang dari supplier yang salah.

## 👥 Tim Pengembang

**Kelompok 4** — Program Studi Informatika, Universitas Cokroaminoto Palopo

| Nama | NIM |
|---|---|
| Fachril Zahri Awaluddin | 2404411547 |
| Muhammad Nabil | 2404411543 |
| Firmansyah | 2404411506 |
| Nurjannah | 2404411553 |
| Zalsabilah April Delafani | 2404411557 |

**Mata Kuliah:** Enterprise Resource Planning
**Dosen Pengampu:** Risna Sari, S.Kom., M.Kom.

---

© 2026 Kelompok 4 — Universitas Cokroaminoto Palopo
