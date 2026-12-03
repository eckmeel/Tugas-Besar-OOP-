package nangorblast.flow.menu;

import java.util.Optional;

import nangorblast.core.Difficulty;

public enum DifficultyChoice {
    EASY(Difficulty.EASY),
    MEDIUM(Difficulty.MEDIUM),
    HARD(Difficulty.HARD),
    BACK(null);

    private final Difficulty difficulty;

    DifficultyChoice(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Optional<Difficulty> difficulty() {
        return Optional.ofNullable(difficulty);
    }

    public static Menu<DifficultyChoice> createMenu() {
        return new Menu<DifficultyChoice>("PILIH LEVEL")
                .add('1', "Easy", EASY)
                .add('2', "Medium (spesifikasi)", MEDIUM)
                .add('3', "Hard", HARD)
                .add('4', "Kembali", BACK);
    }
}
