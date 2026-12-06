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
- **Sistem Operasi**: Windows (skrip `compile.bat` dan `run.bat` ditulis untuk Windows; untuk Linux/macOS lihat catatan pada bagian 7).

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

## 3. Atribut Tabel Database

Data pemain disimpan pada database `dbecowarrior`, tabel `tachievement`. Tabel ini dibuat otomatis oleh `dbecowarrior.sql` dan diakses melalui `PlayerDAO`.

| Atribut | Tipe Data | Nilai Awal | Keterangan |
| --- | --- | --- | --- |
| `username` | `VARCHAR(255)` | (diisi pemain) | **Primary Key.** Nama agen/pemain. Satu username hanya muncul satu kali di tabel. |
| `achievement` | `INT` | `1` | Level tertinggi yang berhasil dicapai pemain. |
| `destroyer` | `INT` | `0` | Total skor akhir pemain. |
| `fire` | `INT` | `10` | *Firepower*: kapasitas maksimal peluru pemain (jumlah tembakan sebelum *reload*) sekaligus kekuatan serangan minion penyerang. |

### Penjelasan Atribut

- **`username`**: Identitas pemain. Pada halaman Leaderboard, pemain dapat mengetik username baru atau mengklik salah satu baris tabel untuk mengisi username secara otomatis. Jika username belum ada, baris baru dibuat dengan nilai awal (`achievement` = 1, `destroyer` = 0, `fire` = 10). Jika sudah ada, data lama dipakai kembali.
- **`achievement`**: Bertambah setiap pemain berhasil menembus wave atau level berikutnya. Nilai ini menentukan tingkat kesulitan saat permainan dilanjutkan: semakin tinggi levelnya, semakin banyak sel organ yang dilindungi, semakin banyak bakteri yang muncul, dan semakin kuat bakteri tersebut.
- **`destroyer`**: Akumulasi skor dari seluruh permainan. Skor didapat dari beberapa sumber:
  - membunuh bakteri: nilai `fire` × 10 per bakteri,
  - menyembuhkan sel organ yang terinfeksi: +150,
  - menyelesaikan satu wave: +300,
  - naik ke level berikutnya (setelah wave ke-3): +500,
  - mengambil kapsul power-up: +50 sampai +100, ditambah +100 per sel yang sembuh pada kapsul penyembuh semua sel.
- **`fire`**: Bertambah permanen saat pemain mengambil kapsul penambah firepower (+2 atau +3). Semakin besar nilainya, semakin banyak peluru dalam satu *magazine*, semakin besar poin per bakteri yang dibunuh, dan semakin kuat tembakan antibodi Minion Penyerang.

### Manfaat Achievement pada Permainan Berikutnya

Saat pemain memulai permainan dengan username yang sudah ada, permainan tidak dimulai dari awal. Level diambil dari `achievement`, skor dari `destroyer`, dan kapasitas peluru dari `fire` (minimal 10). Dengan demikian, pemain yang sering bermain memiliki firepower lebih besar tetapi juga menghadapi musuh yang lebih sulit.

### Penyimpanan Data

- Data disimpan saat permainan berakhir (*Game Over*) atau saat memilih **SAVE & QUIT**.
- Penyimpanan memakai `INSERT ... ON DUPLICATE KEY UPDATE` dengan `GREATEST(...)` pada ketiga atribut, sehingga nilai di database **hanya naik, tidak pernah turun**, walaupun permainan terakhir lebih buruk dari sebelumnya.
- Leaderboard diurutkan berdasarkan `achievement` terbesar, lalu `destroyer` terbesar.
- Jika MySQL tidak aktif, data disimpan sementara di *cache* offline selama aplikasi masih terbuka.
- Berkas `dbecowarrior.sql` sudah menyertakan 5 data awal pemain (`CellCommander`, `ImmunoAgent`, `LeukoHero`, `MacroFighter`, `NanoDefender`) sebagai contoh isi leaderboard.

## 4. Analisis Berkas & Penerapan OOP

Setiap komponen dalam proyek ini menerapkan prinsip Pemrograman Berorientasi Objek agar kode mudah dipelihara dan dikembangkan.

### 4.1 Paket `model` (Data & Logika Permainan)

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

### 4.2 Paket `presenter` (Logika Penghubung)

- **MenuPresenter.java**: Mengatur alur menu: halaman Home, halaman Leaderboard, validasi username, pembuatan pemain baru, lalu memulai permainan.
- **GamePresenter.java**: Menjalankan *game loop* 60 FPS pada `Thread`, menangani input keyboard dan mouse, AI minion dan bakteri, tabrakan, progres wave, dan penyimpanan hasil ke database.
- **SoundManager.java**: Pengelola audio (BGM dan SFX, volume master/BGM/SFX, mute) dengan pola **Singleton**.
- **KontrakPresenterGame.java / KontrakPresenterMenu.java**: *Interface* kontrak Presenter.

### 4.3 Paket `view` (Antarmuka Pengguna)

- **MenuView.java**: Tampilan menu utama (Home dan Leaderboard) beserta pemuatan font dan gaya tombol.
- **GameView.java**: Kanvas utama yang hanya bertugas merender data permainan dan HUD.
- **GameViewState.java**: Objek *snapshot* data yang dikirim Presenter ke View untuk digambar, sehingga View tidak mengakses Model secara langsung.
- **PauseDialog.java**: Dialog jeda (lanjutkan, settings, simpan dan keluar).
- **SettingsDialog.java**: Pengaturan volume, panduan permainan, daftar kontrol, dan halaman Credits.
- **KontrakViewGame.java / KontrakViewMenu.java**: *Interface* kontrak View.

## 5. Alur Program (Program Flow)

Berikut adalah alur eksekusi program secara berurutan dari awal aplikasi dijalankan hingga kembali ke menu atau keluar:

1. **Inisialisasi Awal (`Main.java`)**:
   - Aplikasi dimulai dari `Main.main()` yang menjalankan antarmuka Swing di dalam *Event Dispatch Thread* (`SwingUtilities.invokeLater`).
   - `Main` mengatur *Look and Feel* lintas platform, lalu merakit 3 komponen MVP utama untuk menu melalui kontrak interface:
     - `KontrakModelMenu playerDAO = new PlayerDAO()` (Model akses database)
     - `KontrakViewMenu menuView = new MenuView()` (View halaman Home & Leaderboard)
     - `KontrakPresenterMenu menuPresenter = new MenuPresenter(menuView, playerDAO)` (Presenter menu)
   - `Main` memanggil `menuPresenter.start()`.

2. **Halaman Utama / Home (`MenuPresenter` → `MenuView`)**:
   - `MenuPresenter.start()` memanggil `loadLeaderboard()` untuk mengambil data pemain dari MySQL melalui `playerDAO.getAllPlayers()`, menampilkan halaman Home (`view.showHomePage()`), memunculkan jendela (`view.setVisible(true)`), dan memutar musik menu utama via `SoundManager.getInstance().playMainMenuBGM()`.
   - Di halaman Home terdapat 3 aksi tombol:
     - **PLAY**: Memuat ulang data leaderboard terbaru dari MySQL lalu berpindah ke halaman Leaderboard (`view.showLeaderboardPage()`).
     - **SETTINGS**: Membuka dialog modal `SettingsDialog` (pengaturan volume Master/BGM/SFX, mute, panduan, kontrol, dan halaman Credits).
     - **QUIT**: Menghentikan seluruh audio (`SoundManager.getInstance().stopAll()`), menutup koneksi database (`DBConnection.closeConnection()`), dan keluar dari aplikasi (`System.exit(0)`).

3. **Halaman Leaderboard & Pemilihan Pemain (`MenuPresenter` → `MenuView` & `PlayerDAO`)**:
   - Pemain dapat mengklik salah satu baris di `JTable` Leaderboard untuk mengisi kolom username secara otomatis, atau mengetik username baru pada input teks.
   - Tombol **BACK** mengembalikan tampilan ke halaman Home (`view.showHomePage()`).
   - Saat tombol **START GAME** ditekan (`handleStartGame()`):
     - `MenuPresenter` memvalidasi bahwa username tidak kosong, lalu mengecek ke database via `playerDAO.getPlayerByUsername(username)`.
     - Jika pemain belum terdaftar, `playerDAO.insertPlayer(username)` membuat data baru dengan nilai awal (`achievement = 1`, `destroyer = 0`, `fire = 10`).
     - Setelah objek `Player` siap, `MenuPresenter.launchGame(player)` dijalankan.

4. **Transisi ke Layar Permainan (`MenuPresenter.launchGame` → `GamePresenter`)**:
   - Musik Main Menu dihentikan (`SoundManager.getInstance().stopBGM()`) dan `MenuView` disembunyikan (`view.setVisible(false)`).
   - `MenuPresenter` merakit komponen MVP untuk modul gameplay:
     - `GameState gameState = new GameState(player)` (Model status permainan)
     - `KontrakViewGame gameView = new GameView()` (View kanvas permainan)
     - `KontrakPresenterGame gamePresenter = new GamePresenter(gameView, gameState, playerDAO, callback)` (Presenter gameplay dengan *callback* untuk kembali ke Leaderboard saat game selesai/keluar).
   - `gamePresenter.start()` dipanggil: `GameView` ditampilkan, fokus diarahkan ke kanvas, musik *in-game* diputar, dan *thread* `GameLoopThread` dijalankan pada target **60 FPS**.

5. **Siklus Game Loop 60 FPS (`GamePresenter.run()` → `update()` → `GameView`)**:
   - Setiap frame (`update(1.0 / 60.0)`), `GamePresenter` memperbarui:
     - Cooldown spawner minion, timer reload peluru (2,5 detik), efek flash/ripple, dan teks melayang.
     - Gerakan `PlayerHero` (`W A S D` / panah) serta pengambilan `Potion` / *power-up* (`PERMANENT_FIRE`, `HEAL_ALL_CELLS`, dan bonus sementara).
     - Jeda istirahat 2 detik di awal wave (`waveStarting`), lalu pembaruan status `OrganCell`, *spawner* musuh, AI `Bacteria`, AI `MinionHealer` (dipanggil dengan `[Q]`), AI `MinionFighter` (dipanggil dengan `[E]`), pergerakan & tabrakan `Projectile` (tembakan klik mouse & reload `[R]`), serta pembersihan entitas yang mati.
   - Setelah update selesai, `GamePresenter.buildRenderState()` mengemas kondisi permainan ke dalam DTO `GameViewState` dan mengirimkannya ke `gameView.updateView(renderState)` agar `GameView` merender kanvas tanpa menyentuh package `model`.

6. **Pause, Progres Wave, dan Game Over**:
   - **Pause (`ESC` / `P` / `SPACE`)**: `GamePresenter.openPauseMenu()` menjeda loop dan membuka `PauseDialog` dengan pilihan **RESUME** (lanjut bermain), **SETTINGS** (`SettingsDialog`), atau **SAVE & QUIT** (memanggil `stop()`).
   - **Wave Cleared**: Jika seluruh bakteri pada wave telah dikalahkan, pemain mendapat bonus skor (+300) dan dapat mengklik layar untuk lanjut ke wave berikutnya (atau naik level setelah wave ke-3 dengan bonus +500).
   - **Game Over**: Jika seluruh `OrganCell` mati (`getAliveCellsCount() == 0`), `GamePresenter` menandai `gameOver`, memutar SFX kalah, menyimpan progres ke database, dan menampilkan overlay **RETRY** (mengulang lewat `retry()`) atau **MENU (SPACE)** (memanggil `stop()`).

7. **Penyimpanan & Kembali ke Leaderboard (`GamePresenter.stop()` → Callback `MenuPresenter`)**:
   - Saat `GamePresenter.stop()` dipanggil (baik dari **SAVE & QUIT** maupun **MENU** saat Game Over), loop dihentikan, audio dimatikan, dan `saveProgressToDatabase()` menyimpan level, skor, dan firepower via `playerDAO.updateGameResult(...)` (menggunakan `INSERT ... ON DUPLICATE KEY UPDATE` dengan `GREATEST(...)`, atau ke *cache* offline jika MySQL tidak aktif).
   - Jendela `GameView` ditutup (`view.dispose()`), lalu *callback* `onGameOverOrExit` di `MenuPresenter` dijalankan untuk menyegarkan tabel Leaderboard (`loadLeaderboard()`), menampilkan kembali `MenuView` di halaman Leaderboard, dan memutar ulang musik Main Menu.

## 6. Fitur Permainan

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

## 7. Panduan Kompilasi dan Eksekusi

### 7.1 Siapkan Database MySQL (XAMPP)

1. Buka **XAMPP Control Panel**, lalu klik **Start** pada modul **Apache** dan **MySQL**.
2. Buka `http://localhost/phpmyadmin` di browser.
3. Buat/import database dengan meng-import file `dbecowarrior.sql` (otomatis membuat database `dbecowarrior` dan tabel `tachievement`).

> Konfigurasi default koneksi di `DBConnection.java`: `localhost:3306`, user `root`, password kosong.

### 7.2 Kompilasi Program

Pastikan Java JDK sudah terinstal, lalu jalankan `compile.bat` (atau ketik di terminal/CMD pada folder proyek):

```bat
compile.bat
```

Perintah ini otomatis membuat folder `bin/` dan mengompilasi seluruh file `.java` di `src/` menggunakan driver MySQL di `lib/`.

### 7.3 Jalankan Game

Setelah kompilasi sukses tanpa error, jalankan `run.bat`:

```bat
run.bat
```

Atau lewat terminal:

```bat
java -cp "bin;lib/*;." Main
```

> **Catatan:** Langkah 7.2 (`compile.bat`) cukup dilakukan 1 kali di awal (atau setiap kali ada perubahan kode `.java`). Selanjutnya untuk bermain lagi, cukup jalankan 7.1 (nyalakan MySQL) lalu 7.3 (`run.bat`).
>
> Pengguna Linux/macOS: gunakan titik dua `:` sebagai pemisah classpath, misalnya `java -cp "bin:lib/*:." Main`.

## 8. Credits

Terima kasih kepada komunitas open-source dan pixel art atas aset gratis yang digunakan.

- **BGM**: Adventure Chiptunes (Stealth), RoccoW (Party's Cancelled)
- **Sound Effects**: NCSFX, Eccentric Sounds, hopefulsham, nick080989
- **Visual dan Sprite**: AxulArt, bdragon1727
- Aset lainnya dibuat oleh **r4zz**.

Daftar lengkap juga tersedia di berkas `CREDITS.txt`.