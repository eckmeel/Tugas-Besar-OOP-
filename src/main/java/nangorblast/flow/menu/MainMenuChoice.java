package nangorblast.flow.menu;

/** Pilihan menu utama (F09.1.1, ditambah bonus B03 dan B04). */
public enum MainMenuChoice {
    START_GAME,
    MULTIPLAYER,
    MAP_MAKER,
    HOW_TO_PLAY,
    EXIT;

    public static Menu<MainMenuChoice> createMenu() {
        return new Menu<MainMenuChoice>("MENU UTAMA")
                .add('1', "Start Game", START_GAME)
                .add('2', "Local Multiplayer (2 pemain)", MULTIPLAYER)
                .add('3', "Map Maker", MAP_MAKER)
                .add('4', "How to Play", HOW_TO_PLAY)
                .add('5', "Exit", EXIT);
    }
}
