package nangorblast.flow.menu;

/** Pilihan saat permainan dijeda (F09.5). */
public enum PauseChoice {
    RESUME,
    RESTART,
    MAIN_MENU;

    public static Menu<PauseChoice> createMenu() {
        return new Menu<PauseChoice>("PAUSED")
                .add('1', "Lanjutkan", RESUME)
                .add('2', "Restart", RESTART)
                .add('3', "Kembali ke menu utama", MAIN_MENU);
    }
}
