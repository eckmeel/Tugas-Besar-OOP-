package nangorblast.flow.menu;

/** Pilihan menu utama (F09.1.1). */
public enum MainMenuChoice {
    START_GAME,
    HOW_TO_PLAY,
    EXIT;

    public static Menu<MainMenuChoice> createMenu() {
        return new Menu<MainMenuChoice>("MENU UTAMA")
                .add('1', "Start Game", START_GAME)
                .add('2', "How to Play", HOW_TO_PLAY)
                .add('3', "Exit", EXIT);
    }
}
