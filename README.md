# Worldbuilding Management System

Aplikasi desktop berbasis **Java Swing** yang terhubung langsung ke database **MySQL** untuk mengelola elemen semesta fiksi (*worldbuilding*), meliputi data karakter, lokasi, timeline cerita, dan relasi antarkarakter.

---

## Fitur Utama

- **Manajemen Data Karakter** (`karakter`): Tambah, ubah, hapus, dan cari data karakter (`nama_karakter`, `umur`, `jenis_kelamin`, `peran`, `deskripsi`) dengan validasi input angka pada kolom umur.
- **Manajemen Data Lokasi** (`lokasi`): Kelola daftar lokasi (`nama_lokasi`, `jenis_lokasi`, `wilayah`, `deskripsi`).
- **Timeline Cerita** (`timeline`): Catat peristiwa sejarah/cerita dan hubungkan langsung ke lokasi melalui dropdown (*foreign key* `id_lokasi` dengan `ON DELETE SET NULL`).
- **Relasi Karakter** (`relasi`): Hubungkan dua karakter beserta jenis relasi dan keterangannya melalui dropdown (*foreign key* `id_karakter_1` & `id_karakter_2` dengan `ON DELETE CASCADE`).
- **Pencarian Real-Time**: Filter baris tabel secara langsung di setiap tab menggunakan kolom `Cari Data`.
- **Sinkronisasi Otomatis**: Data tabel dan opsi dropdown diperbarui otomatis setiap kali berpindah tab.

---

## Struktur Project

```text
pratikum-uas/
├── .vscode/
│   └── settings.json               # Konfigurasi referenced libraries untuk VS Code
├── lib/
│   └── mysql-connector-j-8.4.0.jar # Driver JDBC MySQL
├── Main.java                       # Entry point aplikasi
├── WorldbuildingFrame.java         # Frame utama, header, tab menu, & cek koneksi awal
├── CrudPanel.java                  # Komponen UI form, tombol CRUD, pencarian, & tabel
├── DataStore.java                  # Konfigurasi koneksi & query JDBC MySQL
└── README.md                       # Dokumentasi project
```

---

## Prasyarat

Pastikan perangkat sudah memiliki:
1. **Java Development Kit (JDK)** versi 17 atau lebih baru.
2. **MySQL Server** (bisa melalui instalasi MySQL standalone atau XAMPP) yang berjalan di port `3306`.
3. **MySQL Workbench** (atau client MySQL lainnya) untuk menjalankan script database.
4. **Visual Studio Code** dengan ekstensi **Extension Pack for Java** (opsional jika menjalankan via terminal).

---

## Cara Setup & Menjalankan

### 1. Clone Repository

```bash
git clone https://github.com/nurfikri972-cmyk/pratikum-uas.git
cd pratikum-uas
```

### 2. Buat Database di MySQL Workbench

1. Pastikan service **MySQL Server** sudah berjalan.
2. Buka **MySQL Workbench**, hubungkan ke instance lokal Anda (`localhost:3306`).
3. Jalankan script SQL berikut untuk membuat database `worldbuilding_db`, seluruh tabel, dan data contoh:

```sql
CREATE DATABASE worldbuilding_db;

USE worldbuilding_db;

-- 1. TABEL KARAKTER
CREATE TABLE karakter (
    id_karakter INT AUTO_INCREMENT PRIMARY KEY,
    nama_karakter VARCHAR(100) NOT NULL,
    umur INT,
    jenis_kelamin VARCHAR(20),
    peran VARCHAR(100),
    deskripsi TEXT
);

-- 2. TABEL LOKASI
CREATE TABLE lokasi (
    id_lokasi INT AUTO_INCREMENT PRIMARY KEY,
    nama_lokasi VARCHAR(100) NOT NULL,
    jenis_lokasi VARCHAR(100),
    wilayah VARCHAR(100),
    deskripsi TEXT
);

-- 3. TABEL TIMELINE
CREATE TABLE timeline (
    id_timeline INT AUTO_INCREMENT PRIMARY KEY,
    judul_peristiwa VARCHAR(150) NOT NULL,
    tanggal VARCHAR(50),
    id_lokasi INT,
    keterangan TEXT,

    FOREIGN KEY (id_lokasi)
    REFERENCES lokasi(id_lokasi)
    ON DELETE SET NULL
    ON UPDATE CASCADE
);

-- 4. TABEL RELASI
CREATE TABLE relasi (
    id_relasi INT AUTO_INCREMENT PRIMARY KEY,
    id_karakter_1 INT NOT NULL,
    id_karakter_2 INT NOT NULL,
    jenis_relasi VARCHAR(100),
    keterangan TEXT,

    FOREIGN KEY (id_karakter_1)
    REFERENCES karakter(id_karakter)
    ON DELETE CASCADE,

    FOREIGN KEY (id_karakter_2)
    REFERENCES karakter(id_karakter)
    ON DELETE CASCADE
);

-- DATA CONTOH KARAKTER
INSERT INTO karakter
(nama_karakter, umur, jenis_kelamin, peran, deskripsi)
VALUES
('Arkan', 25, 'Laki-laki', 'Pahlawan', 'Kesatria kerajaan'),
('Lyra', 22, 'Perempuan', 'Penyihir', 'Pengguna sihir'),
('Darius', 30, 'Laki-laki', 'Raja', 'Penguasa Eldoria');

-- DATA CONTOH LOKASI
INSERT INTO lokasi
(nama_lokasi, jenis_lokasi, wilayah, deskripsi)
VALUES
('Eldoria', 'Kerajaan', 'Utara', 'Kerajaan utama'),
('Dark Forest', 'Hutan', 'Barat', 'Hutan misterius'),
('Crystal Lake', 'Danau', 'Selatan', 'Danau kristal');

-- DATA CONTOH TIMELINE
INSERT INTO timeline
(judul_peristiwa, tanggal, id_lokasi, keterangan)
VALUES
('Perang Besar', '1001', 1, 'Perang kerajaan'),
('Kebangkitan Raja', '1005', 1, 'Raja kembali berkuasa');

-- DATA CONTOH RELASI
INSERT INTO relasi
(id_karakter_1, id_karakter_2, jenis_relasi, keterangan)
VALUES
(1, 2, 'Sahabat', 'Berteman sejak kecil'),
(1, 3, 'Musuh', 'Memiliki konflik kerajaan');
```

### 3. Sesuaikan Kredensial MySQL

Buka `DataStore.java` dan sesuaikan konstanta berikut jika username/password MySQL Anda berbeda dari default (`root` tanpa password):

```java
private static final String DB_URL =
        "jdbc:mysql://localhost:3306/worldbuilding_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

### 4. Jalankan Aplikasi

#### Opsi A: Dari VS Code
1. Buka folder project di VS Code.
2. Buka file `Main.java`.
3. Klik tombol **Run** (atau tekan `F5`). File `.vscode/settings.json` sudah otomatis mengaitkan `lib/mysql-connector-j-8.4.0.jar`.

#### Opsi B: Dari Terminal (Windows)
```powershell
javac -cp ".;lib\mysql-connector-j-8.4.0.jar" Main.java DataStore.java CrudPanel.java WorldbuildingFrame.java
java -cp ".;lib\mysql-connector-j-8.4.0.jar" Main
```

---

## Troubleshooting

| Pesan Error / Masalah | Penyebab | Solusi |
| :--- | :--- | :--- |
| `Communications link failure` | MySQL Server belum menyala atau port bukan `3306` | Nyalakan service MySQL (atau start MySQL di XAMPP) dan pastikan portnya `3306`. |
| `Access denied for user 'root'@'localhost'` | Username atau password MySQL tidak cocok | Perbarui `DB_USER` dan `DB_PASSWORD` di `DataStore.java`. |
| `Unknown database 'worldbuilding_db'` | Database belum dibuat | Jalankan script SQL pada langkah 2 di MySQL Workbench. |
| `Driver MySQL tidak ditemukan di classpath` | Library `.jar` belum terbaca | Pastikan file `lib/mysql-connector-j-8.4.0.jar` ada dan `.vscode/settings.json` aktif, lalu reload window VS Code (`Ctrl+Shift+P` -> `Java: Clean Java Language Server Workspace`). |
