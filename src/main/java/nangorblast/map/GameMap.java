package nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import nangorblast.block.BlastOutcome;
import nangorblast.block.BlastPower;
import nangorblast.block.Block;
import nangorblast.block.BlockFactory;
import nangorblast.block.BlockListener;
import nangorblast.common.Position;

/**
 * Map permainan berukuran 14 x 10 tile (F07): terrain, Block, titik spawn,
 * pintu keluar, dan mekanisme lingkungan.
 *
 *
 * Buat objek ini lewat {@link MapLoader#load(MapTheme)} agar map selalu
 * tervalidasi (F00.3) sebelum dipakai.
 *
 * Thread-safety: perubahan kondisi (blast, update, onPlayerMoved, reset)
 * terjadi di thread game-loop dan di-synchronized. Query dari thread
 * enemy-loop tidak memakai lock; ia membaca field volatile milik Block dan
 * ConcurrentHashMap milik mekanisme, sehingga tidak ada risiko deadlock
 * dengan lock milik Enemy.
 */
public class GameMap {

    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private static final Logger LOG = Logger.getLogger(GameMap.class.getName());

    private final MapBlueprint blueprint;
    private final TileType[][] terrain = new TileType[HEIGHT][WIDTH];
    private final Block[][] blocks = new Block[HEIGHT][WIDTH];
    private final List<Block> blockList;
    private final MapMechanism mechanism;
    private final List<BlockListener> blockListeners = new CopyOnWriteArrayList<>();
    private final Position playerSpawn;
    private final Position bossSpawn;
    private final Position exit;
    private final List<Position> enemySpawns;

    private volatile Position lastPlayerPosition;

    /**
     * Bangun map dari blueprint. Hanya memeriksa struktur minimum yang
     * dibutuhkan agar objek konsisten; validasi lengkap F00.3 dilakukan
     * {@link MapLoader} sebelum constructor ini dipanggil.
     *
     * @throws IllegalArgumentException jika ukuran bukan 14 x 10, ada simbol
     *         tidak dikenal, atau jumlah Player/Boss/Exit bukan tepat satu
     */
    public GameMap(MapBlueprint blueprint) {
        this.blueprint = Objects.requireNonNull(blueprint, "blueprint");
        requireStructure(blueprint);
        List<Block> created = new ArrayList<>();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                Position p = new Position(x, y);
                char c = blueprint.terrainAt(p);
                Optional<Block> block = BlockFactory.create(c, p);
                if (block.isPresent()) {
                    blocks[y][x] = block.get();
                    created.add(block.get());
                    terrain[y][x] = TileType.FLOOR;
                } else {
                    terrain[y][x] = TileType.fromSymbol(c).orElseThrow(() ->
                            new IllegalArgumentException("Simbol '" + c + "' tidak dikenal di " + MapCoords.describe(p)));
                }
            }
        }
        this.blockList = Collections.unmodifiableList(created);
        this.playerSpawn = blueprint.playerSpawns().get(0);
        this.bossSpawn = blueprint.bossSpawns().get(0);
        this.exit = blueprint.positionsOf(TileType.EXIT.symbol()).get(0);
        this.enemySpawns = blueprint.enemySpawns();
        this.mechanism = blueprint.theme().createMechanism(blueprint);
        this.lastPlayerPosition = playerSpawn;
    }

    private static void requireStructure(MapBlueprint bp) {
        if (bp.height() != HEIGHT) {
            throw new IllegalArgumentException("Map harus " + HEIGHT + " baris, ditemukan " + bp.height());
        }
        for (int y = 0; y < HEIGHT; y++) {
            if (bp.rowLength(y) != WIDTH) {
                throw new IllegalArgumentException("Baris " + (y + 1) + " harus " + WIDTH + " kolom");
            }
        }
        if (bp.playerSpawns().size() != 1 || bp.bossSpawns().size() != 1
                || bp.positionsOf(TileType.EXIT.symbol()).size() != 1) {
            throw new IllegalArgumentException("Map harus punya tepat satu Player, Boss, dan Exit");
        }
    }

    // ------------------------------------------------------------------
    // Ukuran dan titik penting
    // ------------------------------------------------------------------

    public int width() {
        return WIDTH;
    }

    public int height() {
        return HEIGHT;
    }

    public boolean inBounds(Position p) {
        return p != null && p.x() >= 0 && p.y() >= 0 && p.x() < WIDTH && p.y() < HEIGHT;
    }

    public MapTheme theme() {
        return blueprint.theme();
    }

    public Position playerSpawn() {
        return playerSpawn;
    }

    /** Lima titik spawn Normal Enemy, urut baris lalu kolom. */
    public List<Position> enemySpawns() {
        return enemySpawns;
    }

    public Position bossSpawn() {
        return bossSpawn;
    }

    public Position exitPosition() {
        return exit;
    }

    public boolean isExit(Position p) {
        return exit.equals(p);
    }

    /** Power-Up yang ditaruh langsung di layout (kosong untuk Blue Resort). */
    public Map<Position, Character> initialPowerUps() {
        return blueprint.powerUps();
    }

    /**
     * Layout awal lengkap dengan simbol P/E/B, untuk
     * {@code EnemySpawner.spawnInto(controller, map.layoutLines(), map.theme().bossType())}.
     */
    public List<String> layoutLines() {
        return blueprint.layoutLines();
    }

    // ------------------------------------------------------------------
    // Query tile (aman dipanggil dari thread mana saja)
    // ------------------------------------------------------------------

    /** Jenis lantai di posisi tersebut, kosong jika di luar map. */
    public Optional<TileType> tileAt(Position p) {
        return inBounds(p) ? Optional.of(terrain[p.y()][p.x()]) : Optional.empty();
    }

    /** Block yang MASIH ADA di posisi tersebut. */
    public Optional<Block> blockAt(Position p) {
        if (!inBounds(p)) {
            return Optional.empty();
        }
        Block b = blocks[p.y()][p.x()];
        return b != null && b.isActive() ? Optional.of(b) : Optional.empty();
    }

    /** Seluruh block pada map, termasuk yang sudah hancur (F00.1 atribut blocks). */
    public List<Block> blocks() {
        return blockList;
    }

    /** Block yang masih ada. */
    public List<Block> activeBlocks() {
        return blockList.stream().filter(Block::isActive).toList();
    }

    /**
     * Tile bisa dilalui Player/Enemy menurut kondisi map: di dalam map, tidak
     * ada block, dan lantainya bisa dilalui (Gate CLOSED tidak bisa).
     * Entitas lain (bomb, enemy, player) dicek oleh modul pemanggil.
     */
    public boolean isWalkable(Position p) {
        if (!inBounds(p) || blockAt(p).isPresent()) {
            return false;
        }
        return mechanism.isPassable(p, terrain[p.y()][p.x()]);
    }

    /** Bomb hanya boleh di tile yang bisa dilalui (F02.3 poin 5, F04.2.1 poin 3). */
    public boolean canPlaceBomb(Position p) {
        if (!inBounds(p)) {
            return false;
        }
        Block b = blocks[p.y()][p.x()];
        return (b == null || b.canHoldBomb()) && isWalkable(p);
    }

    /** Tile menghentikan Explosion: block yang masih ada atau Gate CLOSED. Luar map dianggap menghentikan. */
    public boolean blocksExplosion(Position p) {
        if (!inBounds(p)) {
            return true;
        }
        Optional<Block> b = blockAt(p);
        if (b.isPresent()) {
            return b.get().blocksExplosion();
        }
        return mechanism.stopsExplosion(p, terrain[p.y()][p.x()]);
    }

    /**
     * Tile solid bagi serangan boss (EnemyContext#isSolid milik F05): block
     * apa pun atau Gate CLOSED, dan luar map.
     */
    public boolean isSolid(Position p) {
        return blocksExplosion(p);
    }

    /** Pengali kecepatan Player di tile ini, 0.5 pada Water Tile (F07.3.2 poin 2). */
    public double speedMultiplierAt(Position p) {
        return tileAt(p).map(TileType::speedMultiplier).orElse(1.0);
    }

    /**
     * Simbol legenda tile ini sesuai kondisi sekarang, tanpa entitas.
     *
     * @throws IllegalArgumentException jika posisi di luar map
     */
    public char symbolAt(Position p) {
        if (!inBounds(p)) {
            throw new IllegalArgumentException("Posisi di luar map: " + p);
        }
        Optional<Block> b = blockAt(p);
        if (b.isPresent()) {
            return b.get().symbol();
        }
        TileType t = terrain[p.y()][p.x()];
        return mechanism.symbolAt(p, t);
    }

    /** Salinan simbol seluruh map [baris][kolom]. Mengubah hasilnya tidak mengubah map. */
    public char[][] snapshotSymbols() {
        char[][] out = new char[HEIGHT][WIDTH];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                out[y][x] = symbolAt(new Position(x, y));
            }
        }
        return out;
    }

    public MapMechanism mechanism() {
        return mechanism;
    }

    /** Status mekanisme lingkungan untuk HUD. */
    public List<String> statusLines() {
        return mechanism.statusLines();
    }

    // ------------------------------------------------------------------
    // Perubahan kondisi (thread game-loop)
    // ------------------------------------------------------------------

    /**
     * Penyebaran Explosion mengenai tile {@code p} (dipanggil F03 per tile).
     *
     * Contoh pemakaian di modul Explosion untuk satu arah:
     * <pre>
     *   for (int i = 1; i &lt;= range; i++) {
     *       Position t = center.translate(dir, i);
     *       BlastOutcome o = map.blastAt(t, bombType);
     *       if (o.isPartOfExplosion()) area.add(t);
     *       if (o.stopsSpread()) break;
     *   }
     * </pre>
     *
     * @param power jenis ledakan; hanya yang {@code breaksReinforced()} bisa
     *              menghancurkan Reinforced Block
     */
    public BlastOutcome blastAt(Position p, BlastPower power) {
        Objects.requireNonNull(power, "power");
        if (!inBounds(p)) {
            return BlastOutcome.STOPPED;
        }
        Block block = blocks[p.y()][p.x()];
        BlastOutcome outcome;
        synchronized (this) {
            if (block != null && block.isActive()) {
                outcome = block.receiveBlast(power);
            } else if (mechanism.stopsExplosion(p, terrain[p.y()][p.x()])) {
                outcome = BlastOutcome.STOPPED;
            } else {
                outcome = BlastOutcome.PASS;
            }
        }
        if (outcome == BlastOutcome.DESTROYED) {
            LOG.info(() -> block + " hancur");
            // Listener dipanggil di luar lock agar tidak terjadi deadlock.
            for (BlockListener l : blockListeners) {
                l.onBlockDestroyed(block);
            }
        }
        return outcome;
    }

    /**
     * Beri tahu map posisi player terbaru. Aman dipanggil setiap tick atau
     * setiap kali player bergerak: mekanisme hanya bereaksi ketika posisi
     * berubah, yaitu saat player MASUK ke tile baru (misalnya Switch).
     */
    public synchronized void onPlayerMoved(Position position) {
        Position previous = lastPlayerPosition;
        lastPlayerPosition = position;
        if (!inBounds(position) || position.equals(previous)) {
            return;
        }
        mechanism.onPlayerEnter(position, terrain[position.y()][position.x()]);
    }

    /** Perbarui mekanisme lingkungan (F09.3 Bomb &amp; Map Loop). */
    public synchronized void update(double dt, TileOccupancy occupancy) {
        mechanism.update(dt, Objects.requireNonNull(occupancy, "occupancy"));
    }

    /** F00.4 Restart: semua block kembali, mekanisme kembali ke kondisi awal. */
    public synchronized void reset() {
        for (Block b : blockList) {
            b.reset();
        }
        mechanism.reset();
        lastPlayerPosition = playerSpawn;
        LOG.info("Map di-reset ke kondisi awal");
    }

    public void addBlockListener(BlockListener listener) {
        blockListeners.add(Objects.requireNonNull(listener));
    }

    public void removeBlockListener(BlockListener listener) {
        blockListeners.remove(listener);
    }
}
