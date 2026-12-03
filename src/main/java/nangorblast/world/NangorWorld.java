package nangorblast.world;

import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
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
import nangorblast.core.GameWorld;
import nangorblast.core.TickLoop;
import nangorblast.core.exception.GameInitException;
import nangorblast.enemy.DamageSource;
import nangorblast.enemy.Enemy;
import nangorblast.enemy.EnemyContext;
import nangorblast.enemy.EnemyController;
import nangorblast.enemy.EnemyLoop;
import nangorblast.enemy.EnemyScoreBridge;
import nangorblast.enemy.EnemySpawner;
import nangorblast.enemy.boss.Boss;
import nangorblast.enemy.exception.EnemySpawnException;
import nangorblast.explosion.Explosion;
import nangorblast.explosion.ExplosionContext;
import nangorblast.map.GameMap;
import nangorblast.map.MapLoader;
import nangorblast.map.MapSymbols;
import nangorblast.map.MapTheme;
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

public class NangorWorld implements GameWorld, EnemyContext, ExplosionContext {

    public static final char NORMAL_BOMB = 'o';
    public static final char PUMPED_BOMB = 'O';
    public static final char REMOTE_BOMB = '@';

    private final MapTheme theme;
    private final Random random = new Random();
    private final List<GameEventListener> listeners = new CopyOnWriteArrayList<>();
    private final List<PowerUp> powerUps = new CopyOnWriteArrayList<>();
    private final MapRenderer renderer = new MapRenderer();

    private GameMap map;
    private Player player;
    private BombManager bombs;
    private EnemyController enemies;
    private TickLoop enemyLoop;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private PowerUpDropper dropper;

    public NangorWorld(MapTheme theme) {
        this.theme = theme;
    }

    @Override
    public synchronized void initialize() throws GameInitException {
        try {
            map = MapLoader.load(difficulty.mapPath(), theme);
        } catch (MapException e) {
            throw new GameInitException("Map gagal dimuat: " + e.getMessage(), e);
        }
        player = new Player(map.playerSpawn(), difficulty.lives());
        bombs = new BombManager();
        enemies = new EnemyController(this);
        enemies.addListener(new EnemyScoreBridge(this::fireEnemyDefeated));
        try {
            EnemySpawner.spawnInto(enemies, map.layoutLines(), theme.bossType());
        } catch (EnemySpawnException e) {
            throw new GameInitException("Enemy gagal dibuat: " + e.getMessage(), e);
        }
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
        preparePowerUps();
    }

    @Override
    public synchronized void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public synchronized void reset() {
        map.reset();
        player.reset();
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

    @Override
    public synchronized void handle(GameCommand command) {
        if (command.isMove()) {
            movePlayer(command.direction().orElseThrow());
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

    private void movePlayer(Direction d) {
        Position target = player.getPosition().translate(d);
        boolean moved = player.tryMove(d, this::canPlayerEnter, map.speedMultiplierAt(target));
        if (!moved) {
            return;
        }
        Position now = player.getPosition();
        map.onPlayerMoved(now);
        for (PowerUp p : powerUps) {
            if (p.isActive() && p.getPosition().equals(now) && p.collect(player)) {
                powerUps.remove(p);
            }
        }
    }

    /** F01.2.1 poin 2: player tidak dapat melewati block, enemy, bomb aktif, Gate tertutup, atau batas map. */
    private boolean canPlayerEnter(Position p) {
        return map.isWalkable(p) && !bombs.isBombAt(p) && !enemies.isOccupied(p, null);
    }

    @Override
    public synchronized void update(double dt) {
        player.update(dt);
        bombs.update(dt, this);
        map.update(dt, this::isTileOccupied);
    }

    private boolean isTileOccupied(Position p) {
        return p.equals(player.getPosition()) || enemies.isOccupied(p, null) || bombs.isBombAt(p);
    }

    private void hitPlayer(String source) {
        synchronized (player) {
            if (player.takeDamage(source) && player.isAlive()) {
                player.respawnAt(respawnPosition());
            }
        }
    }

    /**
     * F01.2.4 poin 3: titik spawn, atau tile kosong terdekat yang dapat
     * dilalui jika titik spawn sedang ditempati enemy atau bomb.
     */
    private Position respawnPosition() {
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

    @Override
    public boolean damagePlayerIfInside(Collection<Position> area, String source) {
        if (!area.contains(player.getPosition())) {
            return false;
        }
        int before = player.getLives();
        hitPlayer(source);
        return player.getLives() < before;
    }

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

    @Override
    public Position playerPosition() {
        return player.getPosition();
    }

    @Override
    public void damagePlayer(String source) {
        hitPlayer(source);
    }

    @Override
    public boolean isOccupiedByEnemy(Position p, Enemy except) {
        return enemies.isOccupied(p, except);
    }

    @Override
    public Random random() {
        return random;
    }

    @Override
    public List<TickLoop> backgroundLoops() {
        return List.of(enemyLoop);
    }

    @Override
    public void addEventListener(GameEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public int playerLives() {
        return player.getLives();
    }

    @Override
    public boolean isPlayerAtExit() {
        return map.isExit(player.getPosition());
    }

    @Override
    public boolean allEnemiesDefeated() {
        return enemies.allDefeated();
    }

    @Override
    public synchronized List<String> mapLines() {
        SpriteBatch batch = new SpriteBatch();
        batch.addAll(SpriteLayer.POWER_UP, powerUps.stream().filter(PowerUp::isActive).toList(),
                PowerUp::getPosition, PowerUp::getSymbol);
        batch.addAll(SpriteLayer.BOMB, bombs.getBombs(), Bomb::getPosition, b -> bombSymbol(b.getType()));
        for (Enemy e : enemies.activeEnemies()) {
            batch.add(e instanceof Boss ? SpriteLayer.BOSS : SpriteLayer.ENEMY, e.getPosition(), e.symbol());
        }
        batch.addTiles(SpriteLayer.WARNING, enemies.warningTiles(), MapSymbols.WARNING);
        batch.addTiles(SpriteLayer.EXPLOSION, enemies.attackTiles(), MapSymbols.EXPLOSION);
        for (Explosion e : bombs.getExplosions()) {
            batch.addTiles(SpriteLayer.EXPLOSION, e.getArea(), MapSymbols.EXPLOSION);
        }
        batch.add(SpriteLayer.PLAYER, player.getPosition(), MapSymbols.PLAYER);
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
        return player.getSelectedBombType().label();
    }
}
