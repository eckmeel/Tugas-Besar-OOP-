package nangorblast.core;

/** Objek yang diperbarui setiap tick. {@code dt} adalah selisih waktu dalam detik. */
@FunctionalInterface
public interface Updatable {
    void update(double dt);
}
