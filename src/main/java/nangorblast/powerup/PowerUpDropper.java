package nangorblast.powerup;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

import nangorblast.block.Block;
import nangorblast.block.BlockListener;
import nangorblast.block.DestructibleBlock;

public class PowerUpDropper implements BlockListener {

    private final Random rng;
    private final Consumer<PowerUp> onSpawn;

    public PowerUpDropper(Random rng, Consumer<PowerUp> onSpawn) {
        this.rng = Objects.requireNonNull(rng);
        this.onSpawn = Objects.requireNonNull(onSpawn);
    }

    public void prepare(Collection<Block> blocks) {
        List<DestructibleBlock> destructibles = blocks.stream()
                .filter(DestructibleBlock.class::isInstance)
                .map(DestructibleBlock.class::cast)
                .filter(Block::isActive)
                .toList();
        if (destructibles.isEmpty()) {
            return;
        }
        DestructibleBlock guaranteed = destructibles.get(rng.nextInt(destructibles.size()));
        for (DestructibleBlock b : destructibles) {
            if (b == guaranteed) {
                b.hide(PowerUpType.REMOTE_DETONATOR);
            } else {
                PowerUpFactory.rollType(rng).ifPresent(b::hide);
            }
        }
    }

    @Override
    public void onBlockDestroyed(Block block) {
        block.takeDrop(PowerUpType.class)
                .map(type -> PowerUpFactory.create(type, block.getPosition()))
                .ifPresent(onSpawn);
    }
}