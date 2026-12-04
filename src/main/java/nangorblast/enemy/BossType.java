package nangorblast.enemy;

public enum BossType {
    DRACO("Green Garden"),
    LEVIATHAN("Blue Resort"),
    HADES("Red Mountain"),
    MANTIS("White Glacier"),
    CERBERUS("Black Fortress");

    private final String mapName;

    BossType(String mapName) {
        this.mapName = mapName;
    }

    public String mapName() {
        return mapName;
    }
}
