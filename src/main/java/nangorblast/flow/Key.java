package nangorblast.flow;

/**
 * Satu tombol yang ditekan pemain, terlepas dari library terminal yang dipakai.
 * Huruf selalu disimpan dalam huruf kecil.
 */
public record Key(Kind kind, char character) {

    public enum Kind { CHARACTER, ARROW_UP, ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT, ENTER, ESCAPE, CLOSED, OTHER }

    public static Key of(char c) {
        return new Key(Kind.CHARACTER, Character.toLowerCase(c));
    }

    public static Key special(Kind kind) {
        return new Key(kind, '\0');
    }

    public boolean is(char c) {
        return kind == Kind.CHARACTER && character == Character.toLowerCase(c);
    }

    /** True jika jendela/terminal ditutup sehingga program harus berhenti. */
    public boolean isClosed() {
        return kind == Kind.CLOSED;
    }

    public String describe() {
        return kind == Kind.CHARACTER ? "'" + character + "'" : kind.name();
    }
}
