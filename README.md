# Nangor Blast

Game Bomberman berbasis CLI (terminal) yang dibuat dengan Java untuk Tugas Besar **IF2010 Pemrograman Berorientasi Objek 2026**.

Pemain mengendalikan **Deeper** di kawasan **White Glacier**. Untuk menang, Deeper harus mengalahkan kelima Normal Enemy dan boss **Mantis**, lalu mencapai pintu keluar sebelum waktu 300 detik habis. Di map ini ada **Ice Tile**: begitu menginjaknya, Deeper terus meluncur searah gerak terakhir sampai menemukan tile biasa atau penghalang.

| | |
| --- | --- |
| **Kelompok** | K2 – H |
| **Map** | Type D – White Glacier (boss Mantis, mekanisme Ice Tile) |
| **Bahasa** | Java 21 |
| **Build** | Gradle (lewat Gradle Wrapper) + Makefile |
| **Terminal** | Lanterna |
| **Logging** | SLF4J + Logback, ditulis ke file `logs/nangor-blast.log` |

---

## Daftar Isi

1. [Kebutuhan](#kebutuhan)
2. [Kompilasi](#kompilasi)
3. [Menjalankan Program](#menjalankan-program)
4. [Cara Bermain](#cara-bermain)
5. [Pembagian Tugas](#pembagian-tugas)
6. [Daftar Fitur dan Status](#daftar-fitur-dan-status)
7. [Struktur Repository](#struktur-repository)
8. [Konsep OOP, Design Pattern, dan SOLID](#konsep-oop-design-pattern-dan-solid)
9. [Alur Kerja Tim](#alur-kerja-tim)
10. [Linimasa](#linimasa)

---

## Kebutuhan

| Perangkat lunak | Versi | Keterangan |
| --- | --- | --- |
| JDK | **21 atau lebih baru** | Cek dengan `java -version` |
| Gradle | — | Tidak perlu dipasang. Repo sudah berisi Gradle Wrapper (`gradlew`) yang mengunduh Gradle 9.1 otomatis |
| GNU Make | — | Opsional. Windows: tersedia di Git Bash / WSL; kalau tidak ada, pakai perintah Gradle langsung |
| Terminal | minimal 80 × 24 | Terminal Linux/macOS, atau PowerShell/cmd di Windows (lihat catatan di bagian Menjalankan Program). Jangan dijalankan dari panel output IDE |

Saat build pertama, Gradle mengunduh library (Lanterna, SLF4J, Logback, JUnit), jadi butuh koneksi internet.

---

## Kompilasi

Jalankan dari **root repository** (folder yang berisi `Makefile`).

**Dengan Make**

```bash
make compile   # kompilasi source Java saja
make build     # kompilasi + membuat build/libs/nangor-blast.jar
make test      # menjalankan unit test
make clean     # menghapus folder build/ dan logs/
```

**Tanpa Make**

```bash
./gradlew build          # Linux, macOS, Git Bash
.\gradlew.bat build      # Windows PowerShell / CMD
```

`./gradlew build` sekaligus menjalankan semua unit test. Build berhasil jika muncul `BUILD SUCCESSFUL`; laporan test ada di `build/reports/tests/test/index.html`.

---

## Menjalankan Program

```bash
make run
```

atau tanpa Make:

```bash
./gradlew jar
java -jar build/libs/nangor-blast.jar
```

Catatan:

- **Kondisi saat ini:** `make run` baru menampilkan pesan bahwa program siap. Map, renderer, dan layar menu sudah ada, tetapi belum dirakit menjadi game yang bisa dimainkan (C-05).
- Jalankan dari **root repository**, karena program membaca file di folder `config/`: `white_glacier.properties` (rute enemy, arena Mantis, Remote Detonator), `maps/white_glacier.txt` (layout), dan `how-to-play.txt` (teks How to Play).
- Di Windows, Lanterna 3.1.5 tidak bisa memakai console PowerShell/cmd secara langsung, sehingga game membuka jendela terminal Lanterna sendiri (tetap berbasis teks).
- Log permainan ditulis ke `logs/nangor-blast.log`, bukan ke layar.

---

## Cara Bermain

### Tujuan

1. Kalahkan kelima **Normal Enemy** (`E`) dengan ledakan bomb.
2. Kalahkan boss **Mantis** (`B`). Mantis hanya bisa dilukai saat sedang rentan, yaitu sesaat setelah menyerang dengan Scythe Swipe atau Jump Slam.
3. Capai **pintu keluar** (`X`) sebelum waktu habis.

Permainan kalah jika nyawa habis atau timer mencapai 0.

### Kontrol

| Tombol | Aksi |
| --- | --- |
| `W` `A` `S` `D` | Bergerak |
| `B` | Pasang bomb |
| `N` | Pilih Normal Bomb |
| `E` | Pilih Pumped Bomb |
| `R` | Pilih Remote Bomb (setelah mendapat Remote Detonator) |
| `Q` | Ledakkan semua Remote Bomb |
| `P` | Pause (lanjut / restart / kembali ke menu; belum diimplementasikan) |

### Simbol di Layar

| Simbol | Arti | Simbol | Arti |
| --- | --- | --- | --- |
| `P` | Player | `#` | Indestructible Block |
| `E` | Normal Enemy / Hatchling | `D` | Destructible Block |
| `B` | Boss Mantis | `R` | Reinforced Block |
| `X` | Pintu keluar | `I` | Ice Tile |
| `o` / `O` / `@` | Normal / Pumped / Remote Bomb | `.` | Tile kosong |
| `*` | Ledakan | `!` | Peringatan serangan boss |
| `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | | |

### Aturan Penting

| Hal | Nilai |
| --- | --- |
| Nyawa | Awal 3, maksimum 5. Setelah kehilangan nyawa, kebal selama 1,5 detik |
| Kapasitas bomb | Awal 1, maksimum 3 |
| Jangkauan ledakan | Awal 1 tile, maksimum 5 |
| Normal Bomb | Meledak setelah 3 detik |
| Pumped Bomb | Meledak setelah 4,5 detik, jangkauan +2 (maks. 7), 2 damage ke boss |
| Remote Bomb | Meledak saat tombol detonate ditekan |
| Ledakan | Berlangsung 0,5 detik, menyebar ke 4 arah |
| Power-Up | 30% kemungkinan muncul saat Destructible Block hancur |
| Skor | Normal Enemy 100, Mantis 500. Saat menang: +100 per nyawa tersisa, +10 per detik tersisa |

---

## Pembagian Tugas

| Nama | NIM | Peran | Tanggung jawab | Package |
| --- | --- | --- | --- | --- |
| Muhammad Alfath Yubi Sanovan | 18225100 | System Architect & Orchestrator | Kontrak antarsistem, game loop & concurrency, gerak/nyawa/respawn player, menu & alur game, integrasi, asistensi, release | `App.java`, `core`, `engine`, `input`, `player` |
| Almer Elrasha Putra Kartaga | 18225012 | Bomb, Explosion, Block, Power-Up & Score | Tiga jenis bomb, ledakan & chain reaction, tiga jenis block, Power-Up, skor | `bomb`, `block`, `powerup`, `score` |
| Leonardo Christian Lie | 18225114 | Enemy, Boss & Combat | Patrol & Chase Enemy, boss Mantis (2 fase, 4 serangan, Hatchling), cek menang/kalah | `enemy`, `enemy.boss`, `rules` |
| Ayu Nagita Cahyaning Wulan | 18225024 | Map, Environment, Renderer, GUI & Dokumentasi | Loader & validator map, Ice Tile, file konfigurasi, tampilan CLI & HUD, How to Play, buklet, log activity | `map`, `view.cli`, `view.gui`, `config/`, `doc/` |

Rincian tugas per ID, tenggat, dan kriteria selesai dicatat di tracker tim yang dibagikan di grup.

---

## Daftar Fitur dan Status

**Status:** ✅ Selesai · 🟡 Sedang dikerjakan · ⬜ Belum dimulai

### Fitur Wajib

| Kode | Fitur | PIC | Status |
| --- | --- | --- | --- |
| — | Kontrak bersama: tipe inti, interface antarsistem, `Player` (C-01) | Yubi | ✅ |
| — | Renderer CLI, HUD, layar menu / How to Play / pause / game over (C-03) | Nagita | ✅ |
| F00 | Inisialisasi permainan, validasi map, restart | Yubi, Nagita | 🟡 |
| F01 | Player: gerak, nyawa, respawn, interaksi dengan bomb | Yubi | ⬜ |
| F02 | Bomb: Normal, Pumped, Remote | Almer | ⬜ |
| F03 | Explosion dan chain reaction | Almer | ⬜ |
| F04 | Block: Indestructible, Destructible, Reinforced | Almer | 🟡 |
| F05 | Enemy: Patrol, Chase, boss Mantis | Leon | ⬜ |
| F06 | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | Almer | ⬜ |
| F07 | Map White Glacier dan Ice Tile | Nagita | 🟡 |
| F08 | Score | Almer | ⬜ |
| F09 | Game Flow: menu, state, pause, game over | Yubi, Leon, Nagita | 🟡 |

Catatan status 🟡:

- **F00:** loader dan validator map sudah ada (ukuran, jumlah spawn, posisi spawn, jalur ke boss dan exit). Inisialisasi dunia game dan restart belum.
- **F04:** tiga kelas block dan `BlockFactory` sudah ada. Interaksi dengan ledakan menunggu F03.
- **F07:** layout, config, dan aturan Ice Tile (`IceTileRule`, `SlideSimulator`) sudah ada. Pemanggilannya dari gerak player menunggu C-04.
- **F09:** layar menu, How to Play, pause, dan game over sudah ada di CLI. Alur state dan game loop belum.

### Bonus (target, dikerjakan setelah fitur wajib selesai)

| Kode | Bonus | PIC | Status |
| --- | --- | --- | --- |
| B01 | GUI (libGDX, MVC) | Nagita | ⬜ |
| B02 | Bomb Kick | Almer | ⬜ |
| B03 | Map Maker | Nagita | ⬜ |
| B04 | Local Multiplayer | Almer | ⬜ |
| B05 | Design Pattern tambahan (target 5 pattern) | Yubi | ⬜ |
| BXX | Kreativitas | Leon | ⬜ |

---

## Struktur Repository

```
.
├── src/
│   ├── main/java/com/nangorblast/
│   │   ├── App.java      Entry point dan perakitan objek            (Yubi)
│   │   ├── core/         Tipe inti dan kontrak bersama              (Yubi)
│   │   ├── engine/       Game loop, thread, GameSnapshot            (Yubi)
│   │   ├── input/        Command, KeyInput, InputSource             (Yubi)
│   │   ├── player/       Player                                     (Yubi)
│   │   ├── bomb/         Bomb dan Explosion                         (Almer)
│   │   ├── block/        Block, tiga jenis block, BlockFactory      (Almer)
│   │   ├── powerup/      Power-Up                                   (Almer)
│   │   ├── score/        ScoreService                               (Almer)
│   │   ├── enemy/        Normal Enemy, Hatchling                    (Leon)
│   │   │   └── boss/     Mantis dan serangannya                     (Leon)
│   │   ├── rules/        Cek menang/kalah                           (Leon)
│   │   ├── map/          GameMap, Ice Tile, EntityFactory           (Nagita)
│   │   │   └── loading/  Loader dan validator map + config          (Nagita)
│   │   └── view/         GameView · cli/ renderer · gui/ (bonus)    (Nagita)
│   ├── main/resources/   logback.xml
│   └── test/java/        Unit test (JUnit 5)
├── config/              white_glacier.properties, how-to-play.txt
│   └── maps/             white_glacier.txt
├── doc/                  PDF: pembagian tugas, class diagram, buklet, log activity
├── Makefile
├── build.gradle
└── README.md
```

---

## Konsep OOP, Design Pattern, dan SOLID

Tabel ini diperbarui seiring pengerjaan. Kolom **Lokasi** menunjuk kelas yang sudah ada di `main` atau yang direncanakan. Status 🟡 berarti kelasnya sudah ada tetapi belum dipakai dalam game yang berjalan.

### Tujuh Konsep Wajib

| Konsep | Penerapan | Lokasi |
| --- | --- | --- |
| Inheritance | Semua benda di map turunan `Entity`; tiga jenis block turunan `Block`; semua exception turunan `GameException` | `core.Entity`, `player.Player`, `block.Block`, `core.GameException` |
| Abstract Class / Interface | `Entity`, `Block`, `GameException` (abstract); `Tickable`, `Damageable`, `WorldView`, `GameView`, `InputSource`, `TerrainRule`, `ValidationRule` (interface) | `core`, `block`, `map`, `view`, `input` |
| Polymorphism | `kind()`, `tick(dt)`, `takeDamage(...)`, dan `Block.isDestroyedBy(BombType)` dipanggil tanpa perlu tahu jenis konkretnya | `core.Entity`, `core.Damageable`, `block.Block` |
| Generics | `EventBus.subscribe(Class<E>, Consumer<? super E>)`, `WorldView.entitiesOf(Class<T>)`, `EntityFactory<B, E, U>`, `ValidationRule<T>` | `core.EventBus`, `core.WorldView`, `map.EntityFactory`, `map.loading` |
| Exceptions | Checked exception untuk map/config rusak dan input menu tidak valid (F00.3.7, F09.1.2.6) | `core.InvalidMapException`, `core.ConfigException`, `core.InvalidInputException` |
| Collections | `List`, `Set`, `Map`, `ConcurrentHashMap`, `CopyOnWriteArrayList` | `core.EventBus`, `engine.GameSnapshot` |
| Concurrency | `GameSnapshot` immutable untuk render, `AtomicLong` untuk ID serangan, koleksi concurrent di `EventBus`, akses layar Lanterna di-`synchronized` agar thread render dan input tidak bentrok; direncanakan (C-02): thread bernama untuk input, logika, enemy, bomb/map, dan render dengan satu lock untuk dunia game | `engine`, `core.DamageSource`, `core.EventBus`, `view.cli.TerminalSession` |

### Design Pattern

| Pattern | Penerapan | Status |
| --- | --- | --- |
| Observer | `EventBus` + `GameEvent` (contoh: musuh kalah → skor bertambah) | 🟡 |
| Command | `input.Command` dikirim dari thread input ke thread logika | 🟡 |
| MVC | Model terpisah dari `GameView`; CLI dan GUI memakai model yang sama | 🟡 |
| State | Perilaku Mantis per fase / alur menu–playing–paused | ⬜ |
| Factory | `BlockFactory` membuat block sesuai jenis; `EntityFactory` membuat entitas dari map tanpa bergantung pada package lain | 🟡 |
| Strategy | Aturan validasi map dapat ditukar (`ValidationRule`); pola gerak enemy (direncanakan) | 🟡 |

### Prinsip SOLID

| Prinsip | Contoh |
| --- | --- |
| Single Responsibility | `Player` hanya menyimpan keadaan; gerak dan respawn akan diatur `PlayerController` (direncanakan) |
| Open/Closed | Jenis entitas dan event baru ditambahkan tanpa mengubah `core`; aturan validasi map baru cukup menambah `ValidationRule` |
| Interface Segregation | `WorldView` (baca saja) dipisah dari `WorldMutator` (baca + ubah) |
| Dependency Inversion | Engine bergantung pada interface `GameView` dan `WorldView`; `EntityFactory` menerima fungsi pembuat entitas, sehingga `map` tidak bergantung pada `block` atau `enemy` |

---

## Alur Kerja Tim

- `main` hanya berisi kode yang sudah di-review. Tidak ada push langsung ke `main`.
- Setiap tugas dikerjakan di branch sesuai kolom **Branch** di tracker tim, misalnya `feat/B-01-normal-bomb`.
- Masuk ke `main` lewat Pull Request, di-review minimal satu anggota lain, dan `./gradlew build` harus berhasil.
- Pesan commit dalam bahasa Inggris: `feat(bomb): add Normal Bomb with 3s fuse (B-01)`.
- Setiap anggota hanya mengubah package miliknya. Perubahan pada kontrak bersama (`core`, `engine`) dibahas dulu dengan Yubi.

---

## Linimasa

| Tanggal (WIB) | Kegiatan |
| --- | --- |
| 16 Nov 2026, 20.10 | Asistensi 1 |
| 17 Nov 2026, 20.10 | **Milestone 1**: repository, PDF pembagian tugas, PDF class diagram |
| 26 Nov 2026 | Target internal: semua fitur wajib berjalan di CLI |
| 1 Des 2026 | Target internal: batas pengerjaan bonus |
| 3 Des 2026, 20.10 | Asistensi 2 |
| 4 Des 2026, 20.10 | **Milestone 2**: release GitHub (repo publik) berisi source code, buklet, dan log activity |
