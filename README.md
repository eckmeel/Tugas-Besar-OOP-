# Nangor Blast

Permainan Bomberman berbasis **CLI** dalam **Java** untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026, dilengkapi tampilan GUI bertema bajak laut sebagai bonus.

Pemain mengendalikan **Deeper** di Blue Resort, Nangor Falls. Deeper memasang bomb untuk membuka jalan, mengalahkan seluruh Normal Enemy dan boss Leviathan, lalu mencapai pintu keluar sebelum waktu habis. Lama waktu, jumlah nyawa, dan bentuk map bergantung pada level yang dipilih.

| | |
|---|---|
| Kelompok | H |
| Tipe map | Blue Resort |
| Asisten | Rana |

## Anggota dan pembagian tugas

| Nama | NIM | Tugas |
|---|---|---|
| Fawwaz Aydin Mustofa | 18222109 | F01 Player, F02 Bomb, F03 Explosion, F06 Power-Up |
| Fathir Mulya Gibran | 18225019 | F00 Inisialisasi (kecuali F00.3), F08 Score, F09 Game Flow, integrasi modul |
| Akmal Nararya Hasan | 18225035 | F05 Enemy |
| Davin Manuel Halim | 18225067 | F00.3 Validasi Map, F04 Block, F07 Map, tampilan map di CLI |

## Status fitur

| Kode | Fitur | Package | Status |
|---|---|---|---|
| F00 | Inisialisasi Permainan | `nangorblast.core`, `nangorblast.world` | ✅ Selesai |
| F01 | Player | `nangorblast.player` | ✅ Selesai |
| F02 | Bomb | `nangorblast.bomb` | ✅ Selesai |
| F03 | Explosion | `nangorblast.explosion` | ✅ Selesai |
| F04 | Block | `nangorblast.block` | ✅ Selesai |
| F05 | Enemy | `nangorblast.enemy` | ✅ Selesai |
| F06 | Power-Up | `nangorblast.powerup` | ✅ Selesai |
| F07 | Map | `nangorblast.map` | ✅ Selesai |
| F08 | Score | `nangorblast.score` | ✅ Selesai |
| F09 | Game Flow | `nangorblast.flow` | ✅ Selesai |
| B01 | GUI | `nangorblast.flow.gui` | ✅ Selesai (`--gui`) |
| B02 | Bomb Kick | `nangorblast.bomb`, `nangorblast.world` | ✅ Selesai |
| B03 | Map Maker | `nangorblast.map.editor`, `nangorblast.flow` | ✅ Selesai (menu 3) |
| B04 | Local Multiplayer | `nangorblast.world`, `nangorblast.flow` | ✅ Selesai (menu 2) |
| B05 | Design Pattern | seluruh package | ✅ Selesai (lihat bagian Design Pattern) |
| BXX | Kreativitas | `nangorblast.core`, `nangorblast.flow`, `nangorblast.score` | ✅ Level, musik dan efek suara, coba lagi, bar HP boss, high score |

Keterangan: ⬜ belum, 🟨 sedang dikerjakan, ✅ selesai

## Struktur repository

| Lokasi | Isi |
|---|---|
| `src/main/java/nangorblast/Main.java` | Entry point |
| `common/` | Kelas bersama: `Position`, `Direction` |
| `core/` | F00 Inisialisasi: `GameManager`, `GameTimer`, `GameState`, `TickLoop`, `Difficulty`, `GameSetup` |
| `world/` | `NangorWorld`, penghubung semua modul ke `GameManager` |
| `player/` | F01 Player |
| `bomb/` | F02 Bomb dan Bomb Kick |
| `explosion/` | F03 Explosion |
| `block/` | F04 Block |
| `enemy/` | F05 Normal Enemy dan Boss |
| `powerup/` | F06 Power-Up |
| `map/` | F07 Map, validasi map, dan Map Maker |
| `score/` | F08 Score dan high score |
| `flow/` | F09 Game Flow: menu, game loop, input, tampilan terminal |
| `flow/gui/` | B01 GUI, musik, dan efek suara |
| `flow/menu/` | Menu utama, pilih level, menu pause |
| `config/maps/` | Layout map Blue Resort untuk level Easy, Medium, dan Hard |
| `config/music/` | Lagu lobby, lagu permainan, dan suara menang/kalah |
| `doc/` | Dokumen PDF: class diagram, pembagian tugas, buklet, log activity |

## Kebutuhan

- JDK 21 atau lebih baru
- GNU Make (di Windows bisa lewat Git Bash)
- Koneksi internet saat build pertama, karena `make` mengunduh library [Lanterna](https://github.com/mabe02/lanterna) 3.1.3 ke folder `lib/`
- Maven (opsional)

## Cara compile dan menjalankan

| Perintah | Fungsi |
|---|---|
| `make` | Compile |
| `make run` | Compile lalu jalankan tampilan terminal |
| `make gui` | Compile lalu jalankan tampilan GUI |
| `make jar` | Membuat `build/NangorBlast.jar` |
| `make clean` | Menghapus hasil build |
| `mvn compile exec:java` | Menjalankan lewat Maven |

Tanpa Make, di Windows PowerShell:

```powershell
$files = Get-ChildItem -Recurse src\main\java -Filter *.java | ForEach-Object FullName
javac -d build\classes -cp "lib\lanterna-3.1.3.jar" $files
java -cp "build/classes;lib/lanterna-3.1.3.jar" nangorblast.Main --gui
```

Di Linux/macOS pemisah classpath memakai `:`, bukan `;`.

| Argumen | Tampilan |
|---|---|
| tanpa argumen | Terminal. Di Windows otomatis membuka jendela terminal sendiri karena console Windows tidak bisa membaca tombol secara real-time |
| `--terminal` | Memaksa tampilan di terminal tempat program dijalankan |
| `--window` | Memaksa jendela terminal terpisah |
| `--gui` | Tampilan GUI Java Swing (bonus B01) |

Log permainan, termasuk nama thread, ditulis ke `logs/nangorblast.log`.

## Cara bermain

1. Pilih **Start Game** (1 pemain) atau **Local Multiplayer** (2 pemain).
2. Pilih level. Rekor tertinggi tiap level ditampilkan di menu ini.
3. Jika sudah ada map buatan dari Map Maker, pilih map bawaan atau map buatan.
4. Kalahkan seluruh Normal Enemy dan Leviathan, lalu capai pintu keluar.
5. Di layar akhir, tekan **R** untuk main lagi dengan pengaturan yang sama atau **Enter** untuk kembali ke menu.

### Level

| Level | Nyawa | Waktu | Kecepatan musuh dan boss | Map |
|---|---|---|---|---|
| Easy | 5 | 7 menit | 0,7× | Lorong lebar, sedikit Destructible Block, musuh jauh dari spawn |
| Medium | 3 | 5 menit | Normal | Map Blue Resort sesuai spesifikasi |
| Hard | 2 | 4 menit | 1,35× | Labirin rapat, banyak Destructible Block, ada musuh dekat spawn |

Medium memakai seluruh nilai sesuai spesifikasi. Map Easy dan Hard tetap lolos validasi F00.3 (ukuran 14×10, 5 Normal Enemy, 1 Boss, Water, Switch, Gate, dan seluruh map bisa diselesaikan). Aturan skor F08 sama untuk semua level.

### Kontrol

| Tombol | Aksi |
|---|---|
| W / A / S / D atau panah | Bergerak (berjalan ke arah bomb akan menendang bomb) |
| B atau spasi | Pasang bomb |
| N / E / R | Pilih Normal / Pumped / Remote Bomb |
| Q | Ledakkan semua Remote Bomb |
| P atau Esc | Pause (lanjut, restart, kembali ke menu) |
| M | Suara on/off (GUI) |
| R / Enter di layar akhir | Main lagi / kembali ke menu |

### Boss Leviathan

Leviathan memiliki 8 HP dan hanya bisa dilukai beberapa detik setelah serangan **Tail Splash** atau **Tsunami**. Normal Bomb dan Remote Bomb memberi damage 1, Pumped Bomb memberi damage 2. Serangan pertama baru dimulai setelah cooldown 5 detik.

Di bawah map ditampilkan bar HP Leviathan. Saat boss bisa dilukai, bar berwarna kuning, Leviathan dikelilingi cincin emas, dan muncul tulisan **"LEMAH! Serang sekarang!"**. Tampilan terminal menampilkan status yang sama dalam satu baris.

### High score

Skor tertinggi disimpan ke `highscores.properties` dan dipisah per level, jumlah pemain, serta map bawaan atau map buatan. Layar akhir menampilkan **REKOR BARU!** jika rekor terpecahkan. File ini tidak di-commit ke repository.

## Legenda map

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `#` | Indestructible Block | `W` | Water Tile (gerak melambat) |
| `D` | Destructible Block | `S` | Switch |
| `.` | Walkable | `G` / `g` | Gate CLOSED / OPEN |
| `P` | Player (`2` = Player 2) | `X` | Exit |
| `E` | Normal Enemy | `*` | Explosion |
| `B` | Boss | `!` | Peringatan serangan boss |
| `b` | Boss sedang bisa dilukai | `o` / `O` / `@` | Normal / Pumped / Remote Bomb |
| `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | | |

## GUI (bonus B01)

Argumen `--gui` membuka tampilan Java Swing bertema bajak laut: Deeper digambarkan sebagai bajak laut, Normal Enemy sebagai perompak, Destructible Block sebagai peti harta, Switch sebagai tuas, Gate sebagai pagar kayu, dan pintu keluar sebagai kapal. Hanya gambarnya yang berubah, aturan dan simbol map tetap sesuai spesifikasi.

GUI memakai alur permainan yang sama dengan tampilan terminal. `SwingScreen` hanya mengimplementasikan interface `GameScreen` (bagian View pada pola MVC), sehingga logika permainan tidak berubah. Menu, pause, dan layar akhir juga bisa dipilih dengan klik mouse.

### Musik dan efek suara

| Saat | Suara |
|---|---|
| Lobby, menu, How to Play | Lagu lobby |
| Bermain | Lagu permainan |
| Pause | Lagu lobby dengan volume sekitar 45% |
| Menang / kalah | Fanfare / trombone sedih |
| Bomb meledak | Berbeda untuk Normal, Pumped, dan Remote Bomb |
| Peti hancur, tuas dibuka/ditutup, lewat air | Efek suara masing-masing |
| Serangan boss | Berbeda untuk Tail Splash, Angler Smash, Bubble Attack, dan Tsunami |
| Player terkena, musuh kalah, boss kalah | Efek suara masing-masing |
| Memilih menu | Suara klik |

Seluruh efek suara selain suara menang/kalah dibuat langsung oleh kode di `SoundEffects` tanpa file audio. Tekan **M** untuk menyalakan atau mematikan semua suara.

## Bomb Kick (bonus B02)

Berjalan ke arah bomb akan menendang bomb tersebut. Player tetap di tempat, bomb meluncur 8 tile per detik sampai tile berikutnya terhalang block, Gate CLOSED, batas map, bomb lain, enemy, atau player. Bomb yang meluncur tetap mengikuti fuse dan aturan Explosion biasa, termasuk rantai ledakan. Jika tile di belakang bomb sudah terhalang, bomb tidak bisa ditendang dan tetap menghalangi player.

## Map Maker (bonus B03)

Pilih **3. Map Maker** di menu utama. Editor dibuka dengan map bawaan Blue Resort.

| Tombol | Aksi |
|---|---|
| W A S D / panah | Geser kursor |
| Q / E | Ganti isi (lantai, block, Water, Switch, Gate, X, P, E, B, Power-Up) |
| Spasi / Enter | Pasang isi di kursor (P, B, dan X otomatis dipindah karena hanya boleh satu) |
| X | Hapus jadi lantai |
| V | Validasi dengan aturan F00.3 yang sama dengan map bawaan, termasuk cek map bisa diselesaikan |
| K | Simpan ke `config/maps/custom.txt` |
| L / N / R | Muat map buatan / map kosong / map bawaan |
| Esc / P | Kembali ke menu (isi editor tetap tersimpan selama program berjalan) |

Setelah `config/maps/custom.txt` ada, Start Game dan Local Multiplayer menanyakan map mana yang dimainkan setelah memilih level. Map yang belum valid boleh disimpan sebagai draft, tetapi permainan tidak akan dimulai dan daftar kesalahannya ditampilkan.

## Local Multiplayer (bonus B04)

Pilih **2. Local Multiplayer** di menu utama. Dua pemain bermain co-op di map yang sama. Player 2 (simbol `2`) muncul di tile kosong terdekat dari spawn `P`.

| Aksi | Player 1 (`P`) | Player 2 (`2`) |
|---|---|---|
| Gerak / tendang bomb | W A S D | Panah atau I J K L |
| Pasang bomb | B / Spasi | O / Enter |
| Pilih Normal / Pumped / Remote | N / E / R | 7 / 8 / 9 |
| Detonate Remote Bomb | Q | U |

- Nyawa, bomb, dan Power-Up dihitung per pemain. Skor dan timer dipakai bersama.
- Explosion melukai kedua pemain, termasuk pemilik bomb. Enemy mengejar pemain terdekat.
- Pemain yang nyawanya habis hilang dari map, pemain lain tetap lanjut.
- **WIN**: seluruh Boss kalah dan minimal satu pemain aktif mencapai pintu keluar.
- **LOSE**: timer habis atau nyawa kedua pemain habis.

Tampilan terminal hanya menerima satu tombol yang ditahan dalam satu waktu. Untuk bermain berdua sambil menahan tombol bersamaan, gunakan `make gui`.

## Integrasi modul

`GameManager` tidak bergantung langsung ke kelas Player, Enemy, atau Map, tetapi ke interface `nangorblast.core.GameWorld`. Kelas `nangorblast.world.NangorWorld` mengimplementasikan interface tersebut dan menghubungkan seluruh modul.

| Method `GameWorld` | Isinya |
|---|---|
| `initialize()`, `reset()` | Memuat dan memvalidasi map, membuat player, enemy, dan boss |
| `handle(PlayerCommand)` | Gerak, Bomb Kick, pasang bomb, pilih bomb, detonate |
| `update(dt)` | Fuse bomb, explosion, mekanisme Switch dan Gate |
| `backgroundLoops()` | Enemy Loop di thread terpisah, kecepatannya mengikuti level |
| `addEventListener(...)` | Memberi tahu `ScoreManager` saat musuh kalah |
| `addSoundListener(...)` | Memberi tahu GUI saat bomb meledak, peti hancur, boss menyerang, dan sebagainya |
| `mapLines()` | Isi map dengan simbol legenda untuk ditampilkan |

## Konsep OOP yang wajib

| Konsep | Diterapkan di |
|---|---|
| Inheritance | `NormalBomb`, `PumpedBomb`, `RemoteBomb` extends `Bomb`; `PatrolEnemy` dan `ChaseEnemy` extends `NormalEnemy` extends `Enemy`; `Leviathan` extends `Boss`; subclass `Block` dan `PowerUp`; `GameLoop` extends `TickLoop` |
| Abstract Class / Interface | `TickLoop`, `Enemy`, `NormalEnemy`, `Boss`, `Bomb`, `Block`, `PowerUp` (abstract); `GameWorld`, `GameScreen`, `AttackPattern`, `MapMechanism`, `ValidationRule` (interface) |
| Polymorphism | `GameManager` menjalankan semua `TickLoop` lewat tipe induknya; `GameScreen` diimplementasikan `LanternaScreen` dan `SwingScreen`; ledakan memanggil `takeDamage` pada semua `Enemy` tanpa membedakan jenisnya |
| Generics | `Menu<T>`, `ValidationRule<MapBlueprint>` |
| Exceptions | `GameInitException`, `InvalidInputException`, `InvalidMapException`, `MapLoadException`, `EnemySpawnException` |
| Collections | `BlockingQueue`, `CopyOnWriteArrayList`, `EnumMap`, `HashMap`, `HashSet` |
| Concurrency | Thread `game-loop`, `input`, dan `enemy-loop`; pause dengan `ReentrantLock` + `Condition`; state dengan `AtomicReference`; skor dengan `AtomicInteger` |

## Design Pattern (bonus B05)

| Pattern | Diterapkan di | Alasan |
|---|---|---|
| Observer | `GameEventListener` → `ScoreManager`, `GameStateListener` → layar akhir, `BlockListener` → `PowerUpDropper`, listener suara di `NangorWorld` | Modul yang mengalami kejadian tidak perlu tahu siapa yang bereaksi, sehingga skor, tampilan, dan suara bisa ditambah tanpa mengubah modul asal |
| Template Method | `TickLoop` dengan subclass `GameLoop` dan loop enemy | Alur loop, pause, dan stop sama untuk semua thread, subclass cukup mengisi `onTick` |
| Factory | `BombFactory`, `BlockFactory`, `EnemyFactory`, `PowerUpFactory` | Pembuatan objek berdasarkan simbol atau tipe dikumpulkan di satu tempat |
| Strategy | `AttackPattern` (`AreaAttack`, `ProjectileAttack`, dan lainnya), `MapMechanism` (`BlueResortMechanism`) | Serangan boss dan mekanisme map bisa ditukar tanpa mengubah kelas `Boss` atau `GameMap` |
| Adapter | `EnemyScoreBridge` | Mengubah event musuh kalah dari modul Enemy menjadi event skor yang dipahami `ScoreManager` |
| Facade | `NangorWorld` | `GameManager` cukup memanggil satu interface `GameWorld` tanpa mengenal map, player, bomb, dan enemy satu per satu |
| MVC | `GameManager` dan `NangorWorld` (Model), `GameScreen` (View), `InputHandler` dan `GameApp` (Controller) | Tampilan terminal dan GUI memakai logika permainan yang sama |

## SOLID principles

- **Single Responsibility**: skor di `ScoreManager`, timer di `GameTimer`, rekor di `HighScoreTable`, tampilan di `GameScreen`
- **Open/Closed**: loop baru cukup meng-extend `TickLoop`, serangan boss baru cukup mengimplementasikan `AttackPattern`
- **Liskov Substitution**: setiap `Bomb` dan `Enemy` dapat dipakai lewat tipe induknya tanpa perlakuan khusus
- **Dependency Inversion**: `GameManager` bergantung pada interface `GameWorld`, bukan kelas Player, Enemy, atau Map

## Alur kerja Git

1. Jangan push langsung ke `main`. Buat branch per fitur, misalnya `git checkout -b feat/F02-bomb`.
2. Commit kecil dengan pesan yang jelas, misalnya `feat(F02): tambah PumpedBomb`.
3. Sebelum push, pastikan `make` berhasil, lalu ambil perubahan terbaru dengan `git pull origin main`.
4. Push branch, buat Pull Request ke `main`, minta satu anggota lain review, lalu merge.

## Timeline

| Kegiatan | Deadline |
|---|---|
| Asistensi 1 | 16 November 2026, 20.10 WIB |
| Milestone 1: link repo, pembagian tugas (PDF), class diagram (PDF) | 17 November 2026, 20.10 WIB |
| Asistensi 2 | 3 Desember 2026, 20.10 WIB |
| Milestone 2: release berisi source code, buklet, log activity (repo publik) | 4 Desember 2026, 20.10 WIB |

## Kredit

Music: 'Three Sheets To The Wind' by Scott Buckley – released under CC-BY 4.0. www.scottbuckley.com.au

Music: “Island Town Afternoon” by ziniyeons (niftyshelf.com/music/island-town-afternoon)

Efek suara menang dan kalah:

- "Success Fanfare Trumpets" oleh freesound_community (`config/music/success-fanfare-trumpets.wav`)
- "Sad Trombone Fail Wah" oleh emand_edroff, dipotong menjadi 9 detik (`config/music/sad-trombone.wav`)

Kedua lagu dan kedua efek suara di atas dikonversi ke WAV mono agar dapat diputar Java Sound. Efek suara lainnya dibuat sendiri oleh kelompok melalui kode.
