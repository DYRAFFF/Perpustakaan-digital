# 📚 Perpustakaan Digital

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.14-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-Database-blue?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![HTML5](https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JS-yellow?logo=javascript&logoColor=black)](#tech-stack)

Aplikasi **Sistem Informasi Manajemen Perpustakaan Digital** berbasis web full-stack menggunakan **Spring Boot** sebagai REST API backend, **MySQL** sebagai basis data, serta **HTML, CSS, dan Vanilla JavaScript** untuk antarmuka pengguna (Admin & Anggota).

🔗 **Repository:** [https://github.com/DYRAFFF/perpustakaan-digital](https://github.com/DYRAFFF/perpustakaan-digital)

---

## ✨ Fitur Utama

### 🔐 Autentikasi & Akun
- **Login Multi-Role**: Mendukung role `admin` dan `anggota` dengan pengalihan dashboard otomatis.
- **Registrasi Anggota**: Pendaftaran akun anggota baru dengan validasi keunikan username dan email.
- **Lupa & Reset Password**: Pengiriman token reset password (6 karakter, berlaku 15 menit) ke email pengguna melalui SMTP.

### 🛠️ Dashboard Admin
- **Statistik Utama**: Ringkasan jumlah buku, anggota, buku sedang dipinjam, buku terlambat, serta daftar peminjaman terbaru.
- **Manajemen Buku**: Tambah, ubah, dan hapus data buku (`kodeBuku`, `judul`, `pengarang`, `stok`) dengan validasi duplikasi dan proteksi penghapusan jika buku masih dipinjam.
- **Manajemen Anggota**: Lihat, tambah, perbarui, dan hapus data anggota dengan proteksi jika masih memiliki pinjaman aktif atau denda belum lunas.
- **Peminjaman & Pengembalian**:
  - Pencatatan transaksi peminjaman (durasi peminjaman **14 hari**) dengan pengecekan stok dan status keterlambatan.
  - Pengembalian buku dengan penambahan stok otomatis dan perhitungan denda keterlambatan (**Rp 1.000/hari**).
  - **Kirim Reminder Deadline**: Mengirim email pengingat ke anggota yang masa peminjamannya jatuh tempo keesokan harinya.
- **Kelola Denda**: Memantau daftar denda keterlambatan dan menandai status pembayaran sebagai lunas.
- **Laporan & Export PDF**: Visualisasi grafik peminjaman per bulan, status peminjaman, buku terpopuler (*Chart.js*), ringkasan denda per anggota, serta ekspor laporan ke **PDF** (*jsPDF*).

### 👤 Dashboard Anggota
- **Ringkasan Akun**: Melihat jumlah buku yang sedang dipinjam, terlambat, dan total riwayat peminjaman.
- **Pinjam Buku Mandiri**: Pencarian katalog buku tersedia dan peminjaman langsung menggunakan kode buku, lengkap dengan modal **Bukti Peminjaman** yang dapat diunduh sebagai gambar (`html2canvas`).
- **Riwayat Peminjaman**: Melihat detail tanggal pinjam, batas kembali, tanggal pengembalian aktual, dan status.
- **Denda Saya**: Melihat daftar denda keterlambatan beserta opsi simulasi pembayaran via **QRIS** atau **Cash** ke petugas.

---

## 🧰 Tech Stack

**Backend (`perpustakaan/`)**
- Java 17
- Spring Boot 3.5.14 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-mail`)
- MySQL Connector/J & Hibernate JPA
- Lombok & Maven Wrapper (`mvnw` / `mvnw.cmd`)

**Frontend (`perpustakaan-frontend/`)**
- HTML5, CSS3, Vanilla JavaScript (Fetch API)
- Font Awesome 6.4.0 & Google Fonts (Poppins)
- Chart.js, jsPDF + jsPDF-AutoTable, html2canvas

---

## 📁 Struktur Proyek

```text
perpustakaan-digital/
├── perpustakaan/                       # Backend Spring Boot
│   ├── src/main/java/com/perpustakaan/perpustakaan/
│   │   ├── controller/                 # REST Controllers (Auth, Buku, Anggota, Peminjaman, ForgotPassword)
│   │   ├── model/                      # Entity JPA (User, Buku, Anggota, Peminjaman, Denda, PasswordResetToken)
│   │   ├── repository/                 # Spring Data JPA Repositories
│   │   ├── service/                    # Business Logic & Email Service
│   │   ├── CorsConfig.java             # Konfigurasi CORS
│   │   └── PerpustakaanApplication.java
│   ├── src/main/resources/
│   │   └── application.properties      # Konfigurasi Database, Server & SMTP Email
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
├── perpustakaan-frontend/              # Frontend Web Statis
│   ├── css/style.css
│   ├── js/
│   │   ├── api.js                      # Wrapper Fetch API ke http://localhost:8080/api
│   │   ├── dashboard-admin.js
│   │   └── dashboard-anggota.js
│   ├── index.html                      # Halaman Login
│   ├── register.html                   # Halaman Registrasi
│   ├── forgot-password.html            # Halaman Lupa & Reset Password
│   ├── dashboard-admin.html            # Dashboard Admin
│   ├── dashboard-anggota.html          # Dashboard Anggota
│   └── qris-dummy.png                  # Gambar QRIS simulasi pembayaran denda
└── README.md
```

---

## 📋 Prasyarat

Pastikan perangkat Anda sudah terpasang:
- **Java Development Kit (JDK) 17** atau lebih baru
- **MySQL Server** (bisa menggunakan XAMPP, Laragon, atau MySQL standalone)
- **Git** (opsional, untuk clone repository)
- Browser modern & ekstensi seperti **Live Server** (VS Code) atau web server lokal untuk menjalankan frontend

---

## 🚀 Cara Menjalankan Proyek

### 1. Clone Repository
```bash
git clone https://github.com/DYRAFFF/perpustakaan-digital.git
cd perpustakaan-digital
```

### 2. Buat Database MySQL
Buat database kosong pada MySQL Anda dengan nama `perpustakaan_kampus`:
```sql
CREATE DATABASE perpustakaan_kampus;
```
> Tabel akan dibuat dan diperbarui secara otomatis oleh Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Konfigurasi Kredensial (`application-local.properties`)
Salin file template `perpustakaan/src/main/resources/application-local.properties.example` menjadi `application-local.properties` di folder yang sama, lalu isi kredensial Gmail SMTP Anda (untuk fitur reset password dan reminder deadline):

```properties
MAIL_USERNAME=email-anda@gmail.com
MAIL_PASSWORD=app-password-gmail-anda
```

Atau Anda juga bisa mengatur environment variable sistem (`DB_USERNAME`, `DB_PASSWORD`, `MAIL_USERNAME`, `MAIL_PASSWORD`), karena `perpustakaan/src/main/resources/application.properties` sudah menggunakan placeholder:

```properties
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}

spring.mail.username=${MAIL_USERNAME:email-anda@gmail.com}
spring.mail.password=${MAIL_PASSWORD:app-password-gmail-anda}
```

> ⚠️ **Catatan Keamanan:** File `application-local.properties` sudah dimasukkan ke `.gitignore` agar kredensial lokal tidak ikut terunggah ke GitHub.

### 4. Jalankan Backend (Spring Boot)
Masuk ke folder `perpustakaan` lalu jalankan menggunakan Maven Wrapper:

**Windows (PowerShell / CMD):**
```powershell
cd perpustakaan
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
cd perpustakaan
./mvnw spring-boot:run
```

Backend akan berjalan di `http://localhost:8080`.

### 5. Jalankan Frontend
Pastikan backend sudah berjalan di port `8080` (sesuai konfigurasi `BASE_URL` pada `perpustakaan-frontend/js/api.js`).
- Buka folder `perpustakaan-frontend/` menggunakan **VS Code Live Server** pada file `index.html`, atau jalankan HTTP server sederhana:
  ```bash
  cd perpustakaan-frontend
  python -m http.server 5500
  ```
- Akses melalui browser di `http://localhost:5500` (atau port Live Server Anda).

---

## 🔌 Daftar API Endpoint

| Kategori | Method | Endpoint | Deskripsi |
| :--- | :---: | :--- | :--- |
| **Auth** | `POST` | `/api/auth/login` | Login admin atau anggota |
| | `POST` | `/api/auth/register` | Registrasi anggota baru |
| | `POST` | `/api/auth/forgot-password` | Kirim token reset password ke email |
| | `POST` | `/api/auth/reset-password` | Reset password menggunakan token |
| | `GET` | `/api/auth/anggota` | Ambil seluruh user dengan role `anggota` |
| | `PUT` | `/api/auth/anggota/{id}` | Perbarui data anggota |
| | `DELETE` | `/api/auth/anggota/{id}` | Hapus anggota (jika tidak ada pinjaman/denda aktif) |
| **Buku** | `GET` | `/api/buku` | Ambil daftar semua buku |
| | `POST` | `/api/buku` | Tambah buku baru |
| | `PUT` | `/api/buku/{id}` | Perbarui data buku |
| | `DELETE` | `/api/buku/{id}` | Hapus buku (jika tidak sedang dipinjam) |
| **Peminjaman** | `GET` | `/api/peminjaman` | Ambil semua riwayat peminjaman |
| | `POST` | `/api/peminjaman/pinjam` | Catat peminjaman oleh admin |
| | `POST` | `/api/peminjaman/pinjam-anggota` | Peminjaman mandiri oleh anggota + data bukti pinjam |
| | `POST` | `/api/peminjaman/kembalikan/{id}` | Proses pengembalian buku & hitung denda |
| | `POST` | `/api/peminjaman/kirim-reminder` | Kirim email pengingat jatuh tempo besok |
| **Denda** | `GET` | `/api/peminjaman/denda` | Ambil daftar denda beserta status pembayarannya |
| | `POST` | `/api/peminjaman/denda/lunas/{idPeminjaman}` | Tandai denda sudah lunas |

---

## 👤 Author

- **GitHub:** [@DYRAFFF](https://github.com/DYRAFFF)

