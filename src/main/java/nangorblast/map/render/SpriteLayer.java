package nangorblast.map.render;

/**
 * Lapisan gambar di atas map, urut dari bawah ke atas. Jika beberapa entitas
 * atau efek berada di tile yang sama pada siklus yang sama, simbol dari
 * lapisan yang lebih atas yang tampil.
 *
 * Urutan dipilih supaya informasi paling penting tidak tertutup:
 * Player selalu terlihat, lalu Explosion/serangan aktif, lalu Warning
 * serangan boss, baru entitas lain.
 */
public enum SpriteLayer {
    POWER_UP,
    BOMB,
    ENEMY,
    BOSS,
    WARNING,
    EXPLOSION,
    PLAYER
}
