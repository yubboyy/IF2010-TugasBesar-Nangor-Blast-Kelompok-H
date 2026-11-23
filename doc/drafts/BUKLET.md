<!--
DRAF BUKLET (A-07). Hasil akhirnya PDF A5, paling banyak 15 halaman, di folder doc/.
Setiap judul "Halaman N" adalah satu halaman.
Semua tanda [LENGKAPI: ...] harus diisi anggota yang tahu kejadiannya. Jangan dikarang.
Fakta di draf ini berasal dari kode, riwayat Git, dan dokumen per 23 November 2026.
-->

# Halaman 1. Sampul

**Nangor Blast: White Glacier**

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026

Kelompok K2-H

| Nama | NIM |
| --- | --- |
| Muhammad Alfath Yubi Sanovan | 18225100 |
| Almer Elrasha Putra Kartaga | 18225012 |
| Leonardo Christian Lie | 18225114 |
| Ayu Nagita Cahyaning Wulan | 18225024 |

Gambar: potret Deeper dan Mantis dari `build/gui-preview/`, dibuat dengan `./gradlew guiPreview`.

# Halaman 2. Selamat datang di White Glacier

Anomali muncul di Nangor Falls. Deeper dikirim ke White Glacier, kawasan es yang licin dan dijaga Mantis. Tugas pemain adalah mengalahkan lima Normal Enemy dan Mantis, lalu mencapai pintu keluar dalam 300 detik.

Nangor Blast dapat dimainkan di terminal. Permainan ini juga punya tampilan jendela dengan pixel art dan efek suara yang kami buat sendiri lewat kode.

Gambar: layar menu utama.

# Halaman 3. Cara menjalankan

Siapkan JDK 21 atau yang lebih baru, lalu buka folder utama repositori.

```text
make run          # tampilan terminal
make run-gui      # tampilan jendela
```

Tanpa Make, jalankan perintah berikut.

```text
./gradlew jar
java -jar build/libs/nangor-blast.jar
java -jar build/libs/nangor-blast.jar --gui
```

Di Windows, Make dari MinGW-w64 bernama `mingw32-make`. Tampilan terminal membutuhkan ukuran paling kecil 80 x 24 karakter.

# Halaman 4. Kontrol

| Tombol | Fungsi |
| --- | --- |
| W A S D atau tombol panah | Bergerak |
| B | Memasang bom |
| N, E, R | Memilih Normal, Pumped, atau Remote Bomb |
| Q | Meledakkan Remote Bomb |
| P | Menjeda permainan |
| Angka | Memilih menu |
| Enter atau Esc | Meninggalkan layar akhir |
| M | Menyalakan atau mematikan suara (khusus jendela) |
| F11 | Layar penuh (khusus jendela) |

# Halaman 5. Jalannya permainan

1. Pilih Start Game. Deeper mulai dengan 3 nyawa, 1 bom, dan jangkauan ledakan 1 tile.
2. Buka jalan dan kalahkan musuh dengan bom. Ledakan juga dapat melukai Deeper.
3. Pancing Mantis, hindari serangannya, lalu serang saat rentan.
4. Setelah semua musuh kalah, termasuk Hatchling, pergi ke pintu keluar.

Pemain kalah jika nyawa atau waktunya habis. Setelah kehilangan nyawa, Deeper kembali ke titik awal dan kebal selama 1,5 detik.

Gambar: layar permainan, dengan keterangan untuk peta dan HUD.

[LENGKAPI setelah B-02: pastikan langkah 2 sampai 4 sudah benar-benar dapat dimainkan, lalu pakai tangkapan layarnya.]

# Halaman 6. Es dan Mantis

Di atas Ice Tile, Deeper terus meluncur ke arah terakhir. Tombol arah baru berlaku lagi setelah Deeper berhenti di lantai biasa atau di depan penghalang.

Mantis punya 8 health dan masuk fase kedua saat health tersisa 4. Setiap serangannya didahului peringatan selama 1 detik.

| Serangan | Fase 1 | Fase 2 |
| --- | --- | --- |
| Scythe Swipe | 3 tile di depan | Area 3 x 2 |
| Jump Slam | Area 3 x 3 | Area 5 x 5 |
| Spiderling | Memanggil 3 Hatchling | Memanggil 4 Hatchling |
| Wall Crawl | Berpindah di sepanjang dinding | Disusul Scythe Swipe |

Mantis rentan selama 4 detik setelah Scythe Swipe atau Jump Slam.

# Halaman 7. Bom dan Power-Up

| Bom | Cara meledak | Keistimewaan |
| --- | --- | --- |
| Normal | Setelah 3 detik | Tersedia sejak awal |
| Pumped | Setelah 4,5 detik | Jangkauan +2, menghancurkan Reinforced Block, damage 2 ke Mantis |
| Remote | Saat pemain menekan Q | Butuh Remote Detonator |

| Power-Up | Efek |
| --- | --- |
| Bomb Up | Kapasitas bom +1, paling banyak 3 |
| Fire Up | Jangkauan ledakan +1, paling jauh 5 |
| Speed Up | Kecepatan +50 persen, paling banyak +100 persen |
| Remote Detonator | Membuka Remote Bomb |
| Heart | Nyawa +1, paling banyak 5 |

[LENGKAPI oleh Almer: cocokkan halaman ini dengan B-02, B-04, B-05, B-06, dan B-08 setelah selesai.]

# Halaman 8. Map Maker

Pilih Map Maker dari menu utama. Geser kursor dengan tombol panah, lalu ketik simbol untuk menaruh tile. Huruf besar dan kecil dibedakan. Spasi mengubah tile menjadi lantai, sedangkan Enter atau Esc membuka menu.

Masalah pada peta langsung terlihat saat disunting. Peta baru bisa dimainkan setelah semua masalahnya beres. Ada lima tempat penyimpanan, dan permainan meminta konfirmasi sebelum menimpa atau membuang perubahan.

Gambar: layar Map Maker.

# Halaman 9. Tim dan pembagian tugas

| Nama | Peran | Bagian |
| --- | --- | --- |
| Yubi | Arsitek dan integrator | Kontrak sistem, game loop, player, alur permainan, rilis |
| Almer | Bom dan item | Bom, ledakan, blok, Power-Up, skor |
| Leon | Musuh dan aturan | Normal Enemy, Mantis, aturan menang dan kalah |
| Nagita | Peta dan tampilan | Map, Ice Tile, CLI, GUI, Map Maker, dokumen |

Gambar: foto tim. [LENGKAPI oleh semua anggota.]

# Halaman 10. Struktur objek

[LENGKAPI: class diagram final (A-09), setelah kode Almer masuk `main`.]

Entitas pada peta mewarisi `Entity`. Model permainan dipisahkan dari tampilan lewat `GameView`, sehingga CLI dan GUI membaca model yang sama tanpa mengulang aturan permainan.

# Halaman 11. Konsep OOP dan SOLID

| Konsep | Penerapan |
| --- | --- |
| Inheritance | `Entity`, `Enemy`, `NormalEnemy`, `Boss`, `Block` |
| Abstract class dan interface | `Entity`, `Block`, `GameView`, `InputSource` |
| Polymorphism | `tick`, `takeDamage`, `isDestroyedBy` |
| Generics | `EventBus`, `EntityFactory`, `ValidationRule`, `Grid` |
| Exceptions | `InvalidMapException`, `ConfigException`, `InvalidInputException` |
| Collections | `List`, `Set`, `Map`, `LinkedBlockingQueue` |
| Concurrency | Lima thread, satu lock untuk dunia permainan, snapshot yang tidak dapat diubah |

| Prinsip SOLID | Contoh |
| --- | --- |
| Single Responsibility | `Player` menyimpan keadaan, sedangkan `PlayerController` menggerakkannya |
| Open/Closed | Aturan peta baru cukup menjadi `ValidationRule` baru |
| Interface Segregation | `WorldView` terpisah dari `WorldMutator` |
| Dependency Inversion | Engine bergantung pada `GameView`, bukan pada Lanterna atau LibGDX |

# Halaman 12. Design pattern

| Pattern | Alasan | Kelas |
| --- | --- | --- |
| Observer | Sistem dapat bereaksi tanpa saling memanggil | `EventBus`, `PowerUpDropper` |
| Command | Tombol dipisahkan dari aksi dan dapat diantrekan antarthread | `Command`, `KeyBindings` |
| State | Perilaku berubah sesuai tahap | `Boss.Stage`, `ChaseEnemy.Mode` |
| Strategy | Cara bergerak dan menyerang dapat diganti | `MovementStrategy`, `BossAttack` |
| Factory | Pembuatan entitas tidak mengikat paket map ke paket lain | `BlockFactory`, `EntityFactory` |

[LENGKAPI oleh Yubi: periksa pilihan dan alasan untuk bonus B05 (X-01).]

# Halaman 13. Cerita pengembangan

- **13 November:** kerangka proyek dan pembagian paket dibuat.
- **15 sampai 16 November:** kontrak inti, map, CLI, blok, bom dasar, Power-Up, musuh, dan engine masuk melalui pull request.
- **17 November:** integrasi dan dokumen Milestone 1 masuk ke `main`.
- **22 sampai 23 November:** dokumen dirapikan. GUI dan Map Maker dikerjakan, fitur yang sudah ada diuji bersama, dan bug yang ditemukan diperbaiki untuk ditinjau pemiliknya.

Pada tahap terakhir, Nagita memakai agen AI untuk membantu penulisan kode, pengujian, aset, dan dokumen.

[LENGKAPI oleh semua anggota: cerita rapat, ideasi, asistensi, kendala, cara kalian menyelesaikannya, dan pemakaian AI masing-masing.]

# Halaman 14. Rancangan awal dan perubahannya

| Awalnya | Menjadi | Alasan |
| --- | --- | --- |
| Tampilan dan teks bersama berada di paket CLI | Dipindah ke paket `view` | Dipakai CLI dan GUI |
| Suara di luar cakupan | GUI memakai efek suara sintesis | Memberi umpan balik tanpa berkas aset pihak ketiga |
| Tombol apa pun menutup layar akhir | Hanya Enter atau Esc | Tombol gerak yang ditahan membuat skor akhir langsung hilang |
| Kecepatan gerak dibulatkan ke tick | Sisa waktu antartick ikut dihitung | Kecepatan nyata lebih rendah daripada konfigurasi |
| Teks tombol ditulis manual | Dibaca dari `KeyBindings` | Petunjuk di layar mengikuti tombol yang benar-benar berlaku |

[LENGKAPI oleh semua anggota: bandingkan class diagram Milestone 1 dengan class diagram final, lalu jelaskan setiap perubahan besar.]

# Halaman 15. Dari kami

[LENGKAPI oleh semua anggota: dokumentasi rapat, pelajaran yang didapat, dan pesan singkat dari tim.]
