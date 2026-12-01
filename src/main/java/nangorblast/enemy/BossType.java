package nangorblast.enemy;

/** Jenis boss per tipe map (F07). */
public enum BossType {
    DRACO("Green Garden"),
    LEVIATHAN("Blue Resort"),
    HADES("Red Mountain"),
    MANTIS("White Glacier"),
    /** Black Fortress: Cerberus, lalu Altair setelah Cerberus kalah. */
    CERBERUS("Black Fortress");

    private final String mapName;

    BossType(String mapName) {
        this.mapName = mapName;
    }

    public String mapName() {
        return mapName;
    }
}
