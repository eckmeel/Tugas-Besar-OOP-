package nangorblast.flow.menu;

import java.util.ArrayList;
import java.util.List;

import nangorblast.core.exception.InvalidInputException;
import nangorblast.flow.Key;

/**
 * Menu berisi pilihan bernomor. Generic: {@code T} adalah tipe nilai yang
 * dikembalikan ketika pilihan dipilih, misalnya {@link MainMenuChoice}.
 *
 * @param <T> tipe nilai setiap pilihan
 */
public class Menu<T> {

    /** Satu pilihan menu: tombol, teks yang ditampilkan, dan nilainya. */
    public record Option<T>(char key, String label, T value) { }

    private final String title;
    private final List<Option<T>> options = new ArrayList<>();

    public Menu(String title) {
        this.title = title;
    }

    public Menu<T> add(char key, String label, T value) {
        options.add(new Option<>(key, label, value));
        return this;
    }

    /**
     * Cari pilihan sesuai tombol yang ditekan.
     *
     * @throws InvalidInputException jika tidak ada pilihan untuk tombol tersebut (F09.1.2)
     */
    public T choose(Key key) throws InvalidInputException {
        for (Option<T> option : options) {
            if (key.is(option.key())) {
                return option.value();
            }
        }
        String valid = String.join("/", options.stream().map(o -> String.valueOf(o.key())).toList());
        throw new InvalidInputException("Input " + key.describe() + " tidak valid, pilih " + valid + ".");
    }

    public String getTitle() {
        return title;
    }

    /** Baris yang ditampilkan, misalnya "1. Start Game". */
    public List<String> lines() {
        return options.stream().map(o -> o.key() + ". " + o.label()).toList();
    }
}
