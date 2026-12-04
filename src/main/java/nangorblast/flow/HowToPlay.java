package nangorblast.flow;

import java.util.List;

public final class HowToPlay {

    public static final String TITLE = "HOW TO PLAY";

    public static final List<String> LINES = List.of(
            "Tujuan:",
            "  Kalahkan seluruh Normal Enemy dan Boss, lalu capai pintu keluar (X)",
            "  sebelum waktu habis.",
            "Level (dipilih setelah Start Game):",
            "  Easy    5 nyawa, 7 menit, musuh lebih lambat, map lebih terbuka",
            "  Medium  3 nyawa, 5 menit, sesuai spesifikasi (map asli Blue Resort)",
            "  Hard    2 nyawa, 4 menit, musuh lebih cepat, map penuh peti",
            "Kontrol:",
            "  W A S D / panah   bergerak (jalan ke bomb = tendang bomb)",
            "  B / spasi         pasang bomb",
            "  N / E / R         pilih Normal / Pumped / Remote Bomb",
            "  Q                 ledakkan semua Remote Bomb",
            "  P / Esc           pause (lanjut, restart, menu utama)",
            "  M                 musik dan efek suara on/off (tampilan GUI)",
            "Simbol:",
            "  P player   2 player kedua   E musuh   B boss   X pintu keluar",
            "  # dinding  D block bisa hancur   W air   S switch   G/g gate",
            "  * ledakan  ! peringatan serangan boss",
            "  + f s r h  power-up: Bomb Up, Fire Up, Speed Up, Remote, Heart",
            "",
            "Tekan tombol apa saja untuk halaman berikutnya (fitur tambahan).");

    public static final String BONUS_TITLE = "HOW TO PLAY: FITUR TAMBAHAN";

    public static final List<String> BONUS_LINES = List.of(
            "Bomb Kick:",
            "  Jalan ke arah bomb untuk menendangnya. Bomb meluncur lurus sampai",
            "  menabrak block, gate tertutup, musuh, pemain, bomb lain, atau tepi",
            "  map, lalu tetap meledak sesuai waktunya.",
            "Local Multiplayer (2 pemain co-op):",
            "  P1: WASD gerak, B/Spasi bomb, N/E/R pilih bomb, Q detonate",
            "  P2: panah/IJKL gerak, O/Enter bomb, 7/8/9 pilih bomb, U detonate",
            "  Skor dan waktu dipakai bersama, power-up hanya untuk yang mengambil.",
            "  Ledakan melukai kedua pemain, termasuk pemilik bomb.",
            "  Menang: semua Boss kalah dan minimal satu pemain sampai di exit.",
            "  Kalah: waktu habis atau nyawa kedua pemain habis.",
            "Map Maker:",
            "  WASD/panah gerak kursor, Q/E ganti isi, Spasi/Enter pasang,",
            "  X hapus, N map kosong, V validasi, K simpan, L muat map buatan,",
            "  R muat map bawaan, P/Esc kembali ke menu.",
            "  Map yang sudah disimpan bisa dipilih setelah memilih level.",
            "Boss Leviathan:",
            "  Hanya bisa dilukai beberapa detik setelah serangan Tail Splash",
            "  (area di sekeliling boss) atau Tsunami (satu baris/kolom penuh).",
            "",
            "Tekan tombol apa saja untuk kembali ke menu.");

    private HowToPlay() { }
}
