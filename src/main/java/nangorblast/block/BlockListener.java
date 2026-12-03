package nangorblast.block;

@FunctionalInterface
public interface BlockListener {

    void onBlockDestroyed(Block block);
}
