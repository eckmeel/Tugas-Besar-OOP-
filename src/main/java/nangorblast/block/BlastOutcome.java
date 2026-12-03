package nangorblast.block;

public enum BlastOutcome {

    PASS(true, false),

    STOPPED(false, true),

    DESTROYED(false, true);

    private final boolean partOfExplosion;
    private final boolean stopsSpread;

    BlastOutcome(boolean partOfExplosion, boolean stopsSpread) {
        this.partOfExplosion = partOfExplosion;
        this.stopsSpread = stopsSpread;
    }

    public boolean isPartOfExplosion() {
        return partOfExplosion;
    }

    public boolean stopsSpread() {
        return stopsSpread;
    }
}
