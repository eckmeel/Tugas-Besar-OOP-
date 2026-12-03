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

    public Map<Position, Character> initialPowerUps() {
        return blueprint.powerUps();
    }

    public List<String> layoutLines() {
        return blueprint.layoutLines();
    }

    public Optional<TileType> tileAt(Position p) {
        return inBounds(p) ? Optional.of(terrain[p.y()][p.x()]) : Optional.empty();
    }

    public Optional<Block> blockAt(Position p) {
        if (!inBounds(p)) {
            return Optional.empty();
        }
        Block b = blocks[p.y()][p.x()];
        return b != null && b.isActive() ? Optional.of(b) : Optional.empty();
    }

    public List<Block> blocks() {
        return blockList;
    }

    public List<Block> activeBlocks() {
        return blockList.stream().filter(Block::isActive).toList();
    }

    public boolean isWalkable(Position p) {
        if (!inBounds(p) || blockAt(p).isPresent()) {
            return false;
        }
        return mechanism.isPassable(p, terrain[p.y()][p.x()]);
    }

    public boolean canPlaceBomb(Position p) {
        if (!inBounds(p)) {
            return false;
        }
        Block b = blocks[p.y()][p.x()];
        return (b == null || b.canHoldBomb()) && isWalkable(p);
    }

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

    public boolean isSolid(Position p) {
        return blocksExplosion(p);
    }

    public double speedMultiplierAt(Position p) {
        return tileAt(p).map(TileType::speedMultiplier).orElse(1.0);
    }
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

    public List<String> statusLines() {
        return mechanism.statusLines();
    }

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


    public synchronized void onPlayerMoved(Position position) {
        Position previous = lastPlayerPosition;
        lastPlayerPosition = position;
        if (!inBounds(position) || position.equals(previous)) {
            return;
        }
        mechanism.onPlayerEnter(position, terrain[position.y()][position.x()]);
    }

    public synchronized void update(double dt, TileOccupancy occupancy) {
        mechanism.update(dt, Objects.requireNonNull(occupancy, "occupancy"));
    }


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
