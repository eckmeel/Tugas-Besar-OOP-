package nangorblast.block;

@FunctionalInterface
public interface BlastPower {
    BlastPower STANDARD = () -> false;
    BlastPower PIERCING = () -> true;
    boolean breaksReinforced();
}
