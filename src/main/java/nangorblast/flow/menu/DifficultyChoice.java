package nangorblast.flow.menu;

import java.util.Optional;
import java.util.function.ToIntFunction;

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
        return createMenu(d -> 0);
    }

    public static Menu<DifficultyChoice> createMenu(ToIntFunction<Difficulty> best) {
        return new Menu<DifficultyChoice>("PILIH LEVEL")
                .add('1', label("Easy", best.applyAsInt(Difficulty.EASY)), EASY)
                .add('2', label("Medium (spesifikasi)", best.applyAsInt(Difficulty.MEDIUM)), MEDIUM)
                .add('3', label("Hard", best.applyAsInt(Difficulty.HARD)), HARD)
                .add('4', "Kembali", BACK);
    }

    private static String label(String name, int best) {
        return best > 0 ? name + "  - rekor " + best : name;
    }
}
