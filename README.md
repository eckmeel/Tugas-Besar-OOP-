# Nangor Blast

Permainan Bomberman berbasis **CLI** dalam **Java** untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.

Pemain mengendalikan **Deeper** untuk menyelidiki lorong bawah tanah di Nangor Falls. Deeper harus memasang bom untuk membuka jalan, mengalahkan seluruh Normal Enemy dan Boss Enemy, lalu mencapai pintu keluar sebelum waktu 300 detik habis.

| | |
|---|---|
| Kelompok | `<nomor kelompok>` |
| Tipe map | `<Green Garden / Blue Resort / Red Mountain / White Glacier / Black Fortress>` |
| Asisten | `<nama asisten>` |

## Anggota dan pembagian tugas

| Nama | NIM | Tugas |
|---|---|---|
| Fathir | `<NIM>` | F00 Inisialisasi (kecuali F00.3), F08 Score, F09 Game Flow |
| Fawwaz | `<NIM>` | F01 Player, F02 Bomb, F03 Explosion, F06 Power-Up |
| Akmal | `<NIM>` | F05 Enemy |
| Davin | `<NIM>` | F00.3 Validasi Map, F04 Block, F07 Map, tampilan map di CLI |

## Status fitur

| Kode | Fitur | Package | Status |
|---|---|---|---|
| F00 | Inisialisasi Permainan | `nangorblast.core` | 🟨 Core selesai, menunggu integrasi |
| F01 | Player | `nangorblast.player` | ⬜ Belum |
| F02 | Bomb | `nangorblast.bomb` | ⬜ Belum |
| F03 | Explosion | `nangorblast.explosion` | ⬜ Belum |
| F04 | Block | `nangorblast.block` | ⬜ Belum |
| F05 | Enemy | `nangorblast.enemy` | ⬜ Belum |
| F06 | Power-Up | `nangorblast.powerup` | ⬜ Belum |
| F07 | Map | `nangorblast.map` | ⬜ Belum |
| F08 | Score | `nangorblast.score` | 🟨 Core selesai, menunggu integrasi |
| F09 | Game Flow | `nangorblast.flow` | 🟨 Core selesai, menunggu integrasi |
| B01 | GUI | `nangorblast.flow.gui` | ✅ Selesai (`--gui`) |
| B02 | Bomb Kick | `nangorblast.bomb`, `nangorblast.world` | ✅ Selesai |
| B03 | Map Maker | `nangorblast.map.editor`, `nangorblast.flow` | ✅ Selesai (menu 3) |
| B04 | Local Multiplayer | `nangorblast.world`, `nangorblast.flow` | ✅ Selesai (menu 2) |
| B05 | Design Pattern | | ⬜ Belum |

Keterangan: ⬜ belum, 🟨 sedang dikerjakan, ✅ selesai

## Struktur repository

```
.
├── src/main/java/nangorblast/
│   ├── Main.java          entry point
│   ├── common/            kelas bersama: Position, Direction
│   ├── core/              F00 Inisialisasi Permainan
│   ├── player/            F01 Player
│   ├── bomb/              F02 Bomb
│   ├── explosion/         F03 Explosion
│   ├── block/             F04 Block
│   ├── enemy/             F05 Enemy
│   ├── powerup/           F06 Power-Up
│   ├── map/               F07 Map
│   ├── score/             F08 Score
│   └── flow/              F09 Game Flow (menu, game loop, input, render, pause)
├── config/maps/           layout map (.txt)
├── doc/                   dokumen PDF: class diagram, pembagian tugas, buklet, log activity
├── Makefile
├── pom.xml                (opsional, kalau pakai Maven)
└── README.md
```

Setiap anggota mengerjakan di folder package fiturnya masing-masing. Kelas yang dipakai banyak fitur, misalnya `Position` dan `Direction`, ditaruh di `common/` supaya tidak ada yang dobel.

## Kebutuhan

- JDK 21 atau lebih baru
- GNU Make (di Windows bisa lewat Git Bash)
- Koneksi internet saat build pertama: `make` otomatis mengunduh library [Lanterna](https://github.com/mabe02/lanterna) 3.1.3 ke folder `lib/` (dipakai untuk membaca keyboard secara real-time)
- Maven (opsional)

## Cara compile dan menjalankan

```bash
make          # compile
make run      # compile lalu jalankan (tampilan terminal)
make gui      # compile lalu jalankan dengan GUI (bonus B01)
make jar      # bikin build/NangorBlast.jar
make clean    # hapus hasil build
```

Dengan Maven:

```bash
mvn compile exec:java
```

Di Linux/macOS game berjalan langsung di terminal. Di Windows, game membuka jendela terminal sendiri karena console Windows tidak bisa membaca tombol secara real-time. Tampilan bisa dipaksa dengan argumen `--window` atau `--terminal`, misalnya:

```bash
java -cp "build/classes:lib/lanterna-3.1.3.jar" nangorblast.Main --window
```

### GUI (bonus B01)

Argumen `--gui` membuka tampilan GUI berbasis Java Swing (bawaan JDK, tanpa library tambahan):

```bash
make gui
make run ARGS=--gui
java -jar build/NangorBlast.jar --gui
```

GUI memakai alur permainan yang sama dengan tampilan terminal. Kelas `nangorblast.flow.gui.SwingScreen`
hanya mengimplementasikan interface `GameScreen` (bagian View pada pola MVC), sehingga logika permainan tidak
berubah. Menu, pause, dan layar akhir juga bisa dipilih dengan klik mouse.

Log permainan (termasuk nama thread) ditulis ke `logs/nangorblast.log`.

### Bomb Kick (bonus B02)

Berjalan ke arah bomb akan menendang bomb tersebut. Player tetap di tempat, bomb meluncur 8 tile per detik
sampai tile berikutnya terhalang block, Gate CLOSED, batas map, bomb lain, enemy, atau player. Bomb yang
meluncur tetap mengikuti fuse dan aturan Explosion biasa, termasuk rantai ledakan. Jika tile di belakang bomb
sudah terhalang, bomb tidak bisa ditendang dan tetap menghalangi player.

### Map Maker (bonus B03)

Pilih **3. Map Maker** di menu utama. Editor dibuka dengan map bawaan Blue Resort.

| Tombol | Aksi |
|---|---|
| W A S D / panah | Geser kursor |
| Q / E | Ganti isi (lantai, block, Water, Switch, Gate, X, P, E, B, Power-Up) |
| Spasi / Enter | Pasang isi di kursor (P, B, dan X otomatis dipindah karena hanya boleh satu) |
| X | Hapus jadi lantai |
| V | Validasi (aturan F00.3 yang sama dengan map bawaan, termasuk cek map bisa diselesaikan) |
| K | Simpan ke `config/maps/custom.txt` |
| L / N / R | Muat map buatan / map kosong / map bawaan |
| Esc / P | Kembali ke menu (isi editor tetap tersimpan selama program berjalan) |

Setelah `config/maps/custom.txt` ada, Start Game dan Local Multiplayer menanyakan map mana yang dimainkan.
Map yang belum valid boleh disimpan sebagai draft, tetapi permainan tidak akan dimulai dan daftar kesalahannya
ditampilkan.

### Local Multiplayer (bonus B04)

Pilih **2. Local Multiplayer** di menu utama. Dua pemain bermain co-op di map yang sama. Player 2 (simbol `2`)
muncul di tile kosong terdekat dari spawn `P`, jadi map biasa tetap bisa dipakai.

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

Tampilan terminal hanya menerima satu tombol yang ditahan dalam satu waktu (batas terminal). Untuk bermain
berdua sambil menahan tombol bersamaan, pakai `make gui`.

## Kontrol

| Tombol | Aksi |
|---|---|
| W / A / S / D atau panah | Bergerak atas / kiri / bawah / kanan (jalan ke bomb = tendang bomb) |
| B atau spasi | Pasang bomb |
| N | Pilih Normal Bomb |
| E | Pilih Pumped Bomb |
| R | Pilih Remote Bomb |
| Q | Detonate Remote Bomb |
| P atau Esc | Pause (lanjut, restart, kembali ke menu) |

## Legenda map

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `#` | Indestructible Block | `W` | Water Tile |
| `D` | Destructible Block | `S` | Switch |
| `R` | Reinforced Block | `G` / `g` | Gate CLOSED / OPEN |
| `.` | Walkable | `H` | Lava Tile |
| `P` | Player (`2` = Player 2 pada B04) | `I` | Ice Tile |
| `E` | Normal Enemy | `L` | Laser Trap |
| `B` | Boss | `*` | Explosion |
| `X` | Exit | `!` | Warning |
| `+` `f` `s` `r` `h` | Power-Up: Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | | |

## Integrasi dengan Core

`GameManager` tidak bergantung langsung ke kelas Player, Enemy, atau Map, tetapi ke interface `nangorblast.core.GameWorld`. Saat integrasi, buat satu kelas (misalnya `nangorblast.core.World`) yang meng-implement `GameWorld` dan memanggil modul masing-masing, lalu ganti `DemoWorld` di `Main.java`.

| Method `GameWorld` | Isinya dari |
|---|---|
| `initialize()`, `reset()` | load + validasi map (Davin), spawn player (Fawwaz) dan enemy (Akmal) |
| `handle(GameCommand)` | aksi player dan bomb (Fawwaz) |
| `update(dt)` | fuse bomb, explosion (Fawwaz), mekanisme map (Davin) |
| `backgroundLoops()` | Enemy Loop (Akmal), cukup meng-extend `TickLoop` |
| `addEventListener(...)` | panggil `onEnemyDefeated(scoreValue)` saat musuh kalah (Akmal) |
| `mapLines()` | isi map dengan simbol legenda (Davin) |

`DemoWorld` hanya dunia sementara untuk mencoba menu, timer, skor, pause, restart, dan WIN/LOSE.

## Konsep OOP yang wajib

| Konsep | Diterapkan di |
|---|---|
| Inheritance | `GameLoop extends TickLoop`, `GameInitException extends GameException` |
| Abstract Class / Interface | `TickLoop` (abstract), `GameWorld`, `GameScreen`, `GameEventListener` |
| Polymorphism | `GameManager` menjalankan semua `TickLoop` lewat tipe induknya; `GameScreen` bisa diganti implementasi lain |
| Generics | `Menu<T>` (pilihan menu bertipe) |
| Exceptions | `GameInitException` (map tidak valid), `InvalidInputException` (input menu salah) |
| Collections | `BlockingQueue<GameCommand>`, `CopyOnWriteArrayList`, `EnumMap`/`HashMap` di `KeyBindings` |
| Concurrency | thread `game-loop`, `input`, dan loop dunia; pause dengan `ReentrantLock` + `Condition`; state dengan `AtomicReference` |

Design pattern (minimal 2):

- Template Method: `TickLoop` (alur loop tetap, isi tick di subclass)
- Observer: `GameEventListener` (skor), `GameStateListener` (layar WIN/LOSE)

SOLID principles (minimal 3):

- Single Responsibility: skor di `ScoreManager`, timer di `GameTimer`, tampilan di `GameScreen`
- Open/Closed: loop baru cukup meng-extend `TickLoop` tanpa mengubah `GameManager`
- Dependency Inversion: `GameManager` bergantung pada interface `GameWorld`, bukan kelas Player/Enemy/Map

## Alur kerja Git

1. Jangan push langsung ke `main`. Buat branch per fitur:
   ```bash
   git checkout -b feat/F02-bomb
   ```
2. Commit kecil dengan pesan yang jelas, misalnya `feat(F02): tambah PumpedBomb`.
3. Sebelum push, pastikan `make` berhasil, lalu ambil perubahan terbaru dari `main`:
   ```bash
   git pull origin main
   ```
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

Pada tampilan GUI, "Island Town Afternoon" diputar di lobby dan saat pause (volume sekitar 45%), sedangkan "Three Sheets To The Wind" diputar saat permainan. Kedua lagu dikonversi ke WAV mono di `config/music/` agar dapat diputar Java Sound. Efek suara menang dan kalah:

- "Success Fanfare Trumpets" oleh freesound_community (`config/music/success-fanfare-trumpets.wav`)
- "Sad Trombone Fail Wah" oleh emand_edroff, dipotong menjadi 9 detik (`config/music/sad-trombone.wav`)
