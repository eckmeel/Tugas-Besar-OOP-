package nangorblast.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import nangorblast.block.BlastOutcome;
import nangorblast.block.BlastPower;
import nangorblast.bomb.Bomb;
import nangorblast.bomb.BombManager;
import nangorblast.bomb.BombType;
import nangorblast.common.Direction;
import nangorblast.common.Position;
import nangorblast.core.Difficulty;
import nangorblast.core.GameCommand;
import nangorblast.core.GameEventListener;
import nangorblast.core.GameSetup;
import nangorblast.core.GameWorld;
import nangorblast.core.PlayerCommand;
import nangorblast.core.SoundCue;
import nangorblast.core.TickLoop;
import nangorblast.core.exception.GameInitException;
import nangorblast.enemy.DamageSource;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyContext;
import nangorblast.enemy.EnemyController;
import nangorblast.enemy.EnemyLoop;
import nangorblast.enemy.EnemyScoreBridge;
import nangorblast.enemy.EnemySpawner;
import nangorblast.enemy.boss.AttackPattern;
import nangorblast.enemy.boss.Boss;
import nangorblast.enemy.boss.BossState;
import nangorblast.enemy.exception.EnemySpawnException;
import nangorblast.explosion.Explosion;
import nangorblast.explosion.ExplosionContext;
import nangorblast.map.BlueResortMechanism;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import nangorblast.map.MapSymbols;
import nangorblast.map.MapTheme;
import nangorblast.map.TileType;
import nangorblast.map.exception.MapException;
import nangorblast.map.render.MapRenderer;
import nangorblast.map.render.SpriteBatch;
import nangorblast.map.render.SpriteLayer;
import nangorblast.player.Player;
import nangorblast.player.SpawnFinder;
import nangorblast.powerup.PowerUp;
import nangorblast.powerup.PowerUpDropper;
import nangorblast.powerup.PowerUpFactory;
import nangorblast.powerup.PowerUpType;

/**
 * Kelas integrasi: menggabungkan map, player, bomb, enemy, dan power-up
 * menjadi satu {@link GameWorld}.
 *
 * Bonus yang diurus di sini:
 * - B02 Bomb Kick: player yang berjalan ke tile bomb menendang bomb itu.
 * - B03 Map Maker: map dimuat dari file pada {@link GameSetup#mapFile()}.
 * - B04 Local Multiplayer: dua player (co-op) di map yang sama.
 */
public class NangorWorld implements GameWorld, EnemyContext, ExplosionContext {

    public static final char NORMAL_BOMB = 'o';
    public static final char PUMPED_BOMB = 'O';
    public static final char REMOTE_BOMB = '@';

    private static final char[] PLAYER_SYMBOLS = {MapSymbols.PLAYER, MapSymbols.PLAYER_TWO};

    private final MapTheme theme;
    private final GameSetup setup;
    private final Random random = new Random();
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<SoundCue>> soundListeners = new CopyOnWriteArrayList<>();
    private final Set<Explosion> heardExplosions = new HashSet<>();
    private final Set<Boss> attackingBosses = new HashSet<>();
    private Boss mainBoss;
    private final List<PowerUp> powerUps = new CopyOnWriteArrayList<>();
    private final MapRenderer renderer = new MapRenderer();

    private GameMap map;
    /** Tidak berubah setelah initialize(), jadi aman dibaca thread enemy-loop. */
    private volatile List<Player> players = List.of();
    private BombManager bombs;
    private EnemyController enemies;
    private TickLoop enemyLoop;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private PowerUpDropper dropper;

    public NangorWorld(MapTheme theme) {
        this(theme, new GameSetup(1, theme.layoutPath()));
    }

    public NangorWorld(MapTheme theme, GameSetup setup) {
        this.theme = theme;
        this.setup = setup;
        this.difficulty = setup.difficulty();
    }

    @Override
    public synchronized void initialize() throws GameInitException {
        try {
            map = MapLoader.load(setup.mapFile(), theme);
        } catch (MapException e) {
            throw new GameInitException("Map gagal dimuat: " + e.getMessage(), e);
        }
        bombs = new BombManager();
        enemies = new EnemyController(this);
        enemies.addListener(new EnemyScoreBridge(this::fireEnemyDefeated));
        enemies.addListener((enemy, score) -> playSound(enemy instanceof Boss ? SoundCue.BOSS_DOWN : SoundCue.ENEMY_DOWN));
        try {
            for (Enemy e : EnemySpawner.spawnInto(enemies, map.layoutLines(), theme.bossType())) {
                if (e instanceof Boss b && mainBoss == null) {
                    mainBoss = b;
                }
            }
        } catch (EnemySpawnException e) {
            throw new GameInitException("Enemy gagal dibuat: " + e.getMessage(), e);
        }
        players = createPlayers();
        EnemyController controller = enemies;
        double speed = difficulty.enemySpeed();
        enemyLoop = new TickLoop(EnemyLoop.THREAD_NAME, EnemyController.TICK_MILLIS) {
            @Override
            protected void onTick(double dt) {
                controller.tick(dt * speed);
            }
        };
        dropper = new PowerUpDropper(random, powerUps::add);
        map.addBlockListener(dropper);
        map.addBlockListener(block -> playSound(SoundCue.CHEST));
        preparePowerUps();
    }

    /**
     * Player 1 muncul di 'P'. Player 2 (B04) muncul di tile kosong terdekat
     * dari 'P' yang bukan pintu keluar dan tidak ditempati enemy, sehingga
     * map bawaan tetap bisa dipakai tanpa simbol spawn baru.
     */
    private List<Player> createPlayers() throws GameInitException {
        Position first = map.playerSpawn();
        List<Player> out = new ArrayList<>();
        out.add(new Player(first, difficulty.lives()));
        if (setup.isMultiplayer()) {
            Position second = SpawnFinder.nearestFree(first, map::isWalkable,
                            p -> p.equals(first) || map.isExit(p) || enemies.isOccupied(p, null))
                    .orElseThrow(() -> new GameInitException("Tidak ada tile kosong untuk spawn Player 2."));
            out.add(new Player(second, difficulty.lives()));
        }
        return List.copyOf(out);
    }

    @Override
    public synchronized void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public synchronized void reset() {
        heardExplosions.clear();
        attackingBosses.clear();
        map.reset();
        players.forEach(Player::reset);
        bombs.clear();
        enemies.reset();
        preparePowerUps();
    }

    private void preparePowerUps() {
        powerUps.clear();
        map.initialPowerUps().forEach((pos, symbol) ->
                PowerUpType.fromSymbol(symbol).ifPresent(type -> powerUps.add(PowerUpFactory.create(type, pos))));
        dropper.prepare(map.blocks());
    }

    // ------------------------------------------------------------------
    // Aksi pemain
    // ------------------------------------------------------------------

    @Override
    public void handle(GameCommand command) {
        handle(PlayerCommand.of(command));
    }

    @Override
    public synchronized void handle(PlayerCommand pc) {
        if (pc.player() >= players.size()) {
            return;
        }
        Player player = players.get(pc.player());
        if (!player.isAlive()) {
            return; // B04: player yang nyawanya habis tidak bisa beraksi lagi
        }
        GameCommand command = pc.command();
        if (command.isMove()) {
            movePlayer(player, command.direction().orElseThrow());
            return;
        }
        switch (command) {
            case PLACE_BOMB -> {
                if (map.canPlaceBomb(player.getPosition())) {
                    bombs.placeBomb(player);
                }
            }
            case SELECT_NORMAL_BOMB -> player.selectBomb(BombType.NORMAL);
            case SELECT_PUMPED_BOMB -> player.selectBomb(BombType.PUMPED);
            case SELECT_REMOTE_BOMB -> player.selectBomb(BombType.REMOTE);
            case DETONATE -> bombs.detonate(player);
            default -> { }
        }
    }

    private void movePlayer(Player player, Direction d) {
        Position target = player.getPosition().translate(d);
        if (bombs.isBombAt(target) && !player.isMoveCoolingDown()) {
            // B02 Bomb Kick: player tetap di tempat, bomb meluncur menjauh.
            player.face(d);
            if (bombs.kick(target, d, this::canBombEnter)) {
                player.startMoveCooldown(map.speedMultiplierAt(target));
            }
            return;
        }
        boolean moved = player.tryMove(d, this::canPlayerEnter, map.speedMultiplierAt(target));
        if (!moved) {
            return;
        }
        Position now = player.getPosition();
        map.onPlayerMoved(now);
        TileType tile = map.tileAt(now).orElse(TileType.FLOOR);
        if (tile == TileType.SWITCH) {
            boolean open = map.mechanism() instanceof BlueResortMechanism resort && resort.isGatesOpen();
            playSound(open ? SoundCue.SWITCH_OPEN : SoundCue.SWITCH_CLOSE);
        } else if (tile == TileType.WATER) {
            playSound(SoundCue.WATER);
        }
        for (PowerUp p : powerUps) {
            if (p.isActive() && p.getPosition().equals(now) && p.collect(player)) {
                powerUps.remove(p);
            }
        }
    }

    /**
     * F01.2.1 poin 2: player tidak dapat melewati block, enemy, bomb aktif,
     * Gate tertutup, atau batas map. Dua player boleh berada di tile yang sama
     * supaya tidak saling mengurung di lorong sempit.
     */
    private boolean canPlayerEnter(Position p) {
        return map.isWalkable(p) && !bombs.isBombAt(p) && !enemies.isOccupied(p, null);
    }

    /**
     * B02: bomb yang meluncur berhenti sebelum block, Gate CLOSED, batas map,
     * enemy, atau player. Bomb lain dicek oleh BombManager.
     */
    private boolean canBombEnter(Position p) {
        return map.canPlaceBomb(p) && !enemies.isOccupied(p, null) && !isActivePlayerAt(p);
    }

    @Override
    public synchronized void update(double dt) {
        players.forEach(p -> p.update(dt));
        bombs.moveKickedBombs(dt, this::canBombEnter);
        bombs.update(dt, this);
        map.update(dt, this::isTileOccupied);
        listenForExplosions();
        listenForBossAttacks();
    }

    private void listenForBossAttacks() {
        Set<Boss> now = new HashSet<>();
        for (Boss boss : enemies.activeBosses()) {
            if (boss.getState() != BossState.ATTACKING) {
                continue;
            }
            now.add(boss);
            AttackPattern pattern = boss.getAttackPattern();
            if (!attackingBosses.contains(boss) && pattern != null) {
                playSound(switch (pattern.name()) {
                    case "Tail Splash" -> SoundCue.BOSS_SPLASH;
                    case "Bubble Attack" -> SoundCue.BOSS_BUBBLE;
                    case "Tsunami" -> SoundCue.BOSS_TSUNAMI;
                    default -> SoundCue.BOSS_SMASH;
                });
            }
        }
        attackingBosses.clear();
        attackingBosses.addAll(now);
    }

    private void listenForExplosions() {
        List<Explosion> current = bombs.getExplosions();
        Set<BombType> heard = EnumSet.noneOf(BombType.class);
        for (Explosion e : current) {
            if (heardExplosions.add(e)) {
                heard.add(e.getSource().getType());
            }
        }
        heardExplosions.retainAll(current);
        for (BombType type : heard) {
            playSound(switch (type) {
                case NORMAL -> SoundCue.NORMAL_BOMB;
                case PUMPED -> SoundCue.PUMPED_BOMB;
                case REMOTE -> SoundCue.REMOTE_BOMB;
            });
        }
    }

    private void playSound(SoundCue cue) {
        for (Consumer<SoundCue> l : soundListeners) {
            l.accept(cue);
        }
    }

    @Override
    public void addSoundListener(Consumer<SoundCue> listener) {
        soundListeners.add(listener);
    }

    @Override
    public int bossHealth() {
        return mainBoss == null ? -1 : mainBoss.getHealth();
    }

    @Override
    public int bossMaxHealth() {
        return mainBoss == null ? 0 : mainBoss.getMaxHealth();
    }

    @Override
    public boolean bossVulnerable() {
        return mainBoss != null && mainBoss.isActive() && mainBoss.isVulnerable();
    }

    private boolean isTileOccupied(Position p) {
        return isActivePlayerAt(p) || enemies.isOccupied(p, null) || bombs.isBombAt(p);
    }

    private boolean isActivePlayerAt(Position p) {
        for (Player player : players) {
            if (player.isAlive() && player.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    private List<Player> activePlayers() {
        return players.stream().filter(Player::isAlive).toList();
    }

    // ------------------------------------------------------------------
    // Damage dan respawn
    // ------------------------------------------------------------------

    /** @return true jika nyawa player benar-benar berkurang */
    private boolean hitPlayer(Player player, String source) {
        synchronized (player) {
            if (!player.takeDamage(source)) {
                return false;
            }
            playSound(SoundCue.PLAYER_DOWN);
            if (player.isAlive()) {
                player.respawnAt(respawnPosition(player));
            }
            return true;
        }
    }

    /**
     * F01.2.4 poin 3: titik spawn, atau tile kosong terdekat yang dapat
     * dilalui jika titik spawn sedang ditempati enemy atau bomb.
     */
    private Position respawnPosition(Player player) {
        Position spawn = player.getSpawnPosition();
        return SpawnFinder.nearestFree(spawn, map::isWalkable,
                p -> enemies.isOccupied(p, null) || bombs.isBombAt(p)).orElse(spawn);
    }

    private void fireEnemyDefeated(int score) {
        for (GameEventListener l : listeners) {
            l.onEnemyDefeated(score);
        }
    }

    @Override
    public BlastOutcome blastAt(Position p, BlastPower power) {
        return map.blastAt(p, power);
    }

    @Override
    public void damageEnemies(Collection<Position> area, DamageSource source, Set<Enemy> alreadyHit) {
        Set<Position> targets = enemies.activeEnemies().stream()
                .filter(e -> !alreadyHit.contains(e) && area.contains(e.getPosition()))
                .map(Enemy::getPosition)
                .collect(Collectors.toSet());
        if (!targets.isEmpty()) {
            alreadyHit.addAll(enemies.damageAt(targets, source));
        }
    }

    /** F03 + B04: explosion melukai setiap player di dalam area, termasuk pemilik bomb. */
    @Override
    public boolean damagePlayers(Collection<Position> area, String source, Set<Player> alreadyHit) {
        boolean any = false;
        for (Player player : activePlayers()) {
            if (!alreadyHit.contains(player) && area.contains(player.getPosition()) && hitPlayer(player, source)) {
                alreadyHit.add(player);
                any = true;
            }
        }
        return any;
    }

    // ------------------------------------------------------------------
    // EnemyContext (F05)
    // ------------------------------------------------------------------

    @Override
    public int width() {
        return map.width();
    }

    @Override
    public int height() {
        return map.height();
    }

    @Override
    public boolean isWalkable(Position p) {
        return map.isWalkable(p) && !bombs.isBombAt(p);
    }

    @Override
    public boolean isSolid(Position p) {
        return map.isSolid(p);
    }

    /** Player aktif pertama (Player 1, atau Player 2 jika Player 1 sudah kalah). */
    @Override
    public Position playerPosition() {
        List<Player> active = activePlayers();
        return (active.isEmpty() ? players.get(0) : active.get(0)).getPosition();
    }

    @Override
    public Position nearestPlayer(Position from) {
        return activePlayers().stream()
                .map(Player::getPosition)
                .min(Comparator.comparingInt(p -> p.manhattan(from)))
                .orElseGet(this::playerPosition);
    }

    @Override
    public void damagePlayer(String source) {
        activePlayers().stream().findFirst().ifPresent(p -> hitPlayer(p, source));
    }

    @Override
    public boolean damagePlayersAt(Collection<Position> tiles, String source) {
        boolean any = false;
        for (Player player : activePlayers()) {
            if (tiles.contains(player.getPosition())) {
                hitPlayer(player, source);
                any = true;
            }
        }
        return any;
    }

    @Override
    public boolean isOccupiedByEnemy(Position p, Enemy except) {
        return enemies.isOccupied(p, except);
    }

    @Override
    public Random random() {
        return random;
    }

    // ------------------------------------------------------------------
    // GameWorld: status untuk Core dan tampilan
    // ------------------------------------------------------------------

    @Override
    public List<TickLoop> backgroundLoops() {
        return List.of(enemyLoop);
    }

    @Override
    public void addEventListener(GameEventListener listener) {
        listeners.add(listener);
    }

    /** Total nyawa seluruh player; 0 berarti semua player kalah (LOSE). */
    @Override
    public int playerLives() {
        return players.stream().mapToInt(Player::getLives).sum();
    }

    @Override
    public int playerCount() {
        return players.size();
    }

    @Override
    public int playerLives(int index) {
        return players.get(index).getLives();
    }

    /** True jika setidaknya satu player aktif berada di pintu keluar. */
    @Override
    public boolean isPlayerAtExit() {
        return activePlayers().stream().anyMatch(p -> map.isExit(p.getPosition()));
    }

    @Override
    public boolean allEnemiesDefeated() {
        return enemies.allDefeated();
    }

    /**
     * F09.4 untuk satu pemain: seluruh enemy kalah dan player di pintu keluar.
     * B04 co-op: seluruh Boss kalah dan setidaknya satu player aktif di pintu keluar.
     */
    @Override
    public boolean isWinConditionMet() {
        boolean enemiesCleared = setup.isMultiplayer() ? enemies.activeBosses().isEmpty() : allEnemiesDefeated();
        return enemiesCleared && isPlayerAtExit();
    }

    @Override
    public synchronized List<String> mapLines() {
        SpriteBatch batch = new SpriteBatch();
        batch.addAll(SpriteLayer.POWER_UP, powerUps.stream().filter(PowerUp::isActive).toList(),
                PowerUp::getPosition, PowerUp::getSymbol);
        batch.addAll(SpriteLayer.BOMB, bombs.getBombs(), Bomb::getPosition, b -> bombSymbol(b.getType()));
        for (Enemy e : enemies.activeEnemies()) {
            if (e instanceof Boss b) {
                batch.add(SpriteLayer.BOSS, e.getPosition(), b.isVulnerable() ? MapSymbols.BOSS_WEAK : e.symbol());
            } else {
                batch.add(SpriteLayer.ENEMY, e.getPosition(), e.symbol());
            }
        }
        batch.addTiles(SpriteLayer.WARNING, enemies.warningTiles(), MapSymbols.WARNING);
        batch.addTiles(SpriteLayer.EXPLOSION, enemies.attackTiles(), MapSymbols.EXPLOSION);
        for (Explosion e : bombs.getExplosions()) {
            batch.addTiles(SpriteLayer.EXPLOSION, e.getArea(), MapSymbols.EXPLOSION);
        }
        // Player 2 ditambahkan lebih dulu supaya Player 1 tampil di atas jika bertumpuk.
        for (int i = players.size() - 1; i >= 0; i--) {
            Player p = players.get(i);
            if (p.isAlive()) {
                batch.add(SpriteLayer.PLAYER, p.getPosition(), PLAYER_SYMBOLS[i]);
            }
        }
        return renderer.render(map, batch);
    }

    private static char bombSymbol(BombType type) {
        return switch (type) {
            case NORMAL -> NORMAL_BOMB;
            case PUMPED -> PUMPED_BOMB;
            case REMOTE -> REMOTE_BOMB;
        };
    }

    @Override
    public String selectedBombLabel() {
        return selectedBombLabel(0);
    }

    @Override
    public String selectedBombLabel(int index) {
        return players.get(index).getSelectedBombType().label();
    }
}
