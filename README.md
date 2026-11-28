# JANJI

Saya **Faridchi Trianda Safaraz** dengan NIM **2506827** mengerjakan **Tugas Masa Depan** dalam mata kuliah **Desain dan Pemrograman Berorientasi Objek** untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.

## Panic at T-Cell!

**Panic at T-Cell!** adalah aplikasi permainan desktop berbasis Java (Swing) bertema sistem imun tubuh. Pemain berperan sebagai **Komandan Sel Imun** yang bermarkas di Kelenjar Getah Bening (*Lymph Core*) dan bertugas melindungi sel-sel organ dari serangan bakteri. Permainan berjalan dalam gelombang (*wave*) yang semakin sulit, dengan bantuan dua jenis minion otomatis: **Minion Pemadam** (Helper T-Cell) dan **Minion Penyerang** (Killer T-Cell).

Proyek ini dirancang menggunakan arsitektur **Model-View-Presenter (MVP)** berbasis kontrak *interface* untuk memisahkan data dan logika permainan, antarmuka pengguna, serta pengatur alur. Data pemain dan papan peringkat (*leaderboard*) disimpan di database **MySQL**.

## 1. Persyaratan Sistem

Untuk memastikan aplikasi berjalan dengan baik, perangkat harus memenuhi persyaratan berikut:

- **Java Development Kit (JDK)**: Versi 8 atau yang lebih tinggi.
- **MySQL Server**: Disediakan melalui **XAMPP** (modul Apache dan MySQL).
- **Driver Konektivitas**: `mysql-connector-j-26.7.0.jar` (sudah tersedia di folder `lib/`).
- **Sistem Operasi**: Windows (skrip `compile.bat` dan `run.bat` ditulis untuk Windows; untuk Linux/macOS lihat catatan pada bagian 6).

## 2. Struktur Proyek

Berikut adalah representasi struktur direktori proyek:

```
Panic-at-T-Cell/
├── CREDITS.txt
├── compile.bat
├── run.bat
├── dbecowarrior.sql
├── lib/
│   └── mysql-connector-j-26.7.0.jar
├── assets/
│   ├── fonts/
│   ├── images/
│   │   ├── character/
│   │   │   └── cell_animation/
│   │   ├── fx/
│   │   └── ui/
│   └── sounds/
│       ├── bgm/
│       └── sfx/
└── src/
    ├── Main.java
    ├── model/
    │   ├── Bacteria.java
    │   ├── BunkerCore.java
    │   ├── DBConnection.java
    │   ├── GameObject.java
    │   ├── GameState.java
    │   ├── KontrakModelGame.java
    │   ├── KontrakModelMenu.java
    │   ├── MinionFighter.java
    │   ├── MinionHealer.java
    │   ├── OrganCell.java
    │   ├── Player.java
    │   ├── PlayerDAO.java
    │   ├── PlayerHero.java
    │   ├── Potion.java
    │   └── Projectile.java
    ├── presenter/
    │   ├── GamePresenter.java
    │   ├── KontrakPresenterGame.java
    │   ├── KontrakPresenterMenu.java
    │   ├── MenuPresenter.java
    │   └── SoundManager.java
    └── view/
        ├── GameView.java
        ├── GameViewState.java
        ├── KontrakViewGame.java
        ├── KontrakViewMenu.java
        ├── MenuView.java
        ├── PauseDialog.java
        └── SettingsDialog.java
```

## 3. Analisis Berkas & Penerapan OOP

Setiap komponen dalam proyek ini menerapkan prinsip Pemrograman Berorientasi Objek agar kode mudah dipelihara dan dikembangkan.

### 3.1 Paket `model` (Data & Logika Permainan)

- **GameObject.java**: Kelas abstrak induk seluruh entitas (posisi, ukuran, kecepatan, status hidup, deteksi tabrakan). Menjadi dasar **Inheritance** dan **Polymorphism**.
- **PlayerHero.java**: Komandan Sel Imun yang digerakkan pemain. Mengelola arah hadap, gerak diagonal ternormalisasi, dan jeda tembakan.
- **OrganCell.java**: Sel organ yang harus dilindungi, dengan tiga status: `HEALTHY`, `INFECTED`, dan `DEAD`. Memiliki timer racun, masa kebal setelah sembuh, dan animasi kematian.
- **Bacteria.java**: Musuh dengan AI yang memprioritaskan sel sehat, lalu berpindah ke sel terinfeksi untuk mempercepat kematiannya.
- **MinionHealer.java / MinionFighter.java**: Minion otomatis. Healer mencari dan menyembuhkan sel terinfeksi, Fighter mencari dan menembak bakteri terdekat.
- **BunkerCore.java**: Markas Lymph Core di tengah arena, tempat komandan dan minion muncul.
- **Projectile.java**: Peluru bertipe `ANTIBODY` (dari Minion Penyerang) dan `HEAL_ANTIDOTE` (dari pemain dan Minion Pemadam).
- **Potion.java**: Kapsul power-up yang jatuh dari bakteri dan hilang dalam 20 detik jika tidak diambil.
- **GameState.java**: Menyimpan seluruh keadaan permainan (level, skor, amunisi, wave, daftar entitas, cooldown).
- **Player.java**: Entitas data pemain dari tabel `tachievement` dengan **Enkapsulasi** (atribut `private` dan *getter/setter*).
- **PlayerDAO.java**: Penerapan pola **DAO** sebagai **Abstraksi** akses database (ambil leaderboard, tambah pemain, simpan hasil permainan).
- **DBConnection.java**: Pengelola koneksi JDBC ke MySQL.
- **KontrakModelGame.java / KontrakModelMenu.java**: *Interface* kontrak yang menghubungkan Model dengan Presenter.

### 3.2 Paket `presenter` (Logika Penghubung)

- **MenuPresenter.java**: Mengatur alur menu: halaman Home, halaman Leaderboard, validasi username, pembuatan pemain baru, lalu memulai permainan.
- **GamePresenter.java**: Menjalankan *game loop* 60 FPS pada `Thread`, menangani input keyboard dan mouse, AI minion dan bakteri, tabrakan, progres wave, dan penyimpanan hasil ke database.
- **SoundManager.java**: Pengelola audio (BGM dan SFX, volume master/BGM/SFX, mute) dengan pola **Singleton**.
- **KontrakPresenterGame.java / KontrakPresenterMenu.java**: *Interface* kontrak Presenter.

### 3.3 Paket `view` (Antarmuka Pengguna)

- **MenuView.java**: Tampilan menu utama (Home dan Leaderboard) beserta pemuatan font dan gaya tombol.
- **GameView.java**: Kanvas utama yang hanya bertugas merender data permainan dan HUD.
- **GameViewState.java**: Objek *snapshot* data yang dikirim Presenter ke View untuk digambar, sehingga View tidak mengakses Model secara langsung.
- **PauseDialog.java**: Dialog jeda (lanjutkan, settings, simpan dan keluar).
- **SettingsDialog.java**: Pengaturan volume, panduan permainan, daftar kontrol, dan halaman Credits.
- **KontrakViewGame.java / KontrakViewMenu.java**: *Interface* kontrak View.

## 4. Alur Kerja Aplikasi (Workflow)

1. **Siklus Awal**: `Main.java` merakit komponen MVP (`PlayerDAO`, `MenuView`, `MenuPresenter`) di dalam *Event Dispatch Thread*, lalu menampilkan menu utama.
2. **Menu & Leaderboard**: Setelah menekan **PLAY**, pemain melihat tabel leaderboard dari MySQL (diurutkan berdasarkan level, lalu skor). Klik sebuah baris untuk mengisi username otomatis, atau ketik username baru. Pemain baru otomatis ditambahkan ke database.
3. **Inti Permainan**: `GamePresenter` memperbarui posisi seluruh entitas, menjalankan AI, mendeteksi tabrakan (`Rectangle.intersects()`), menangani amunisi, reload, dan pengambilan power-up.
4. **Progres Wave**: Setelah semua bakteri pada wave dimusnahkan, pemain mendapat bonus skor dan klik layar untuk lanjut. Setelah wave ke-3, permainan naik level dan wave kembali ke 1.
5. **Game Over & Penyimpanan**: Permainan berakhir jika **seluruh sel organ mati**. Hasil (level, skor, firepower) disimpan ke MySQL dengan `INSERT ... ON DUPLICATE KEY UPDATE` dan hanya menimpa jika nilainya lebih tinggi. Jika MySQL tidak aktif, data disimpan sementara di *cache* offline selama aplikasi terbuka.

## 5. Fitur Permainan

- **Sistem Wave & Level**: Jumlah bakteri, kecepatan, dan HP bakteri meningkat seiring level dan wave. Jumlah sel organ yang dilindungi bertambah mengikuti level.
- **Dua Tipe Minion Otomatis**:
  1. **Minion Pemadam**: menyembuhkan sel terinfeksi secara bertahap.
  2. **Minion Penyerang**: menembakkan antibodi ke bakteri terdekat.
  3. Keduanya memiliki *cooldown* pemanggilan 3 detik.
- **Tembakan Penawar**: Klik mouse menembakkan penawar yang dapat melukai bakteri sekaligus menyembuhkan sel terinfeksi, dengan sistem kapasitas peluru dan *reload* 2,5 detik.
- **Sistem Infeksi Sel**: Sel yang terinfeksi akan mati (nekrosis) jika tidak segera disembuhkan. Sel yang baru sembuh mendapat masa kebal singkat.
- **Power-Up**: Bakteri yang dimusnahkan berpeluang menjatuhkan kapsul penambah kapasitas peluru (firepower) atau kapsul penyembuh seluruh sel.
- **Sistem Skor**: Poin diperoleh dari membunuh bakteri, menyembuhkan sel, menyelesaikan wave, naik level, dan mengambil power-up.
- **Leaderboard MySQL**: Menampilkan peringkat pemain (Rank, Username, Level, Total Score, Firepower).
- **Pengaturan Suara**: Volume master, BGM, SFX, dan opsi mute.
- **Menu Jeda**: Lanjutkan, buka settings, atau simpan dan keluar.

### Kontrol

| Tombol | Fungsi |
| --- | --- |
| `W` `A` `S` `D` (atau tombol panah) | Menggerakkan Komandan |
| Klik Mouse | Menembakkan penawar ke arah kursor |
| `Q` | Memanggil Minion Pemadam |
| `E` | Memanggil Minion Penyerang |
| `R` | Reload peluru |
| `ESC` / `SPACE` | Pause dan Settings |

## 6. Panduan Kompilasi dan Eksekusi

### 6.1 Siapkan Database MySQL (XAMPP)

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada modul **Apache** dan **MySQL**.
2. Buka `http://localhost/phpmyadmin` di browser.
3. Buat/import database dengan meng-import file `dbecowarrior.sql` (otomatis membuat database `dbecowarrior` dan tabel `tachievement`).

> Konfigurasi default koneksi di `DBConnection.java`: `localhost:3306`, user `root`, password kosong.

### 6.2 Kompilasi Program

Pastikan Java JDK sudah terinstal, lalu jalankan `compile.bat` (atau ketik di terminal/CMD pada folder proyek):

```bat
compile.bat
```

Perintah ini otomatis membuat folder `bin/` dan mengompilasi seluruh file `.java` di `src/` menggunakan driver MySQL di `lib/`.

### 6.3 Jalankan Game

Setelah kompilasi sukses tanpa error, jalankan `run.bat`:

```bat
run.bat
```

Atau lewat terminal:

```bat
java -cp "bin;lib/*;." Main
```

> **Catatan:** Langkah 6.2 (`compile.bat`) cukup dilakukan 1 kali di awal (atau setiap kali ada perubahan kode `.java`). Selanjutnya untuk bermain lagi, cukup jalankan 6.1 (nyalakan MySQL) lalu 6.3 (`run.bat`).
>
> Pengguna Linux/macOS: gunakan titik dua `:` sebagai pemisah classpath, misalnya `java -cp "bin:lib/*:." Main`.

## 7. Credits

Terima kasih kepada komunitas open-source dan pixel art atas aset gratis yang digunakan.

- **BGM**: Adventure Chiptunes (Stealth), RoccoW (Party's Cancelled)
- **Sound Effects**: NCSFX, Eccentric Sounds, hopefulsham, nick080989
- **Visual dan Sprite**: AxulArt, bdragon1727
- Aset lainnya dibuat oleh **r4zz**.

Daftar lengkap juga tersedia di berkas `CREDITS.txt`.