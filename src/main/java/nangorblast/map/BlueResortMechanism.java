package nangorblast.map;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import nangorblast.common.Position;

/**
 * Mekanisme Blue Resort (F07.3.2) beserta Aturan Umum Gate.
 *
 * - Water Tile: bisa dilalui, kecepatan player 50% (lewat {@link TileType#WATER}).
 * - Semua Gate dimulai CLOSED.
 * - Setiap kali player MASUK ke tile Switch (Switch mana pun), seluruh Gate
 *   berganti kondisi secara bersamaan, dan kondisi itu bertahan sampai Switch
 *   dimasuki lagi.
 * - Gate yang berubah menjadi CLOSED menunggu tile-nya kosong (state
 *   {@link GateState#CLOSING}); penutupan diselesaikan di {@link #update}.
 *
 * Concurrency: kondisi Gate dibaca thread enemy-loop (cek tile bisa dilalui)
 * dan diubah thread game-loop, jadi disimpan di ConcurrentHashMap dengan
 * kunci yang tetap. Method yang mengubah kondisi di-synchronized agar
 * toggle dan update tidak saling menimpa.
 */
public class BlueResortMechanism implements MapMechanism {

    private static final Logger LOG = Logger.getLogger(BlueResortMechanism.class.getName());

    private final Map<Position, GateState> gates = new ConcurrentHashMap<>();
    private volatile boolean gatesOpen;
    private volatile int switchActivations;

    public BlueResortMechanism(Collection<Position> gatePositions) {
        for (Position p : gatePositions) {
            gates.put(p, GateState.CLOSED);
        }
    }

    @Override
    public String name() {
        return "Blue Resort";
    }

    @Override
    public boolean isPassable(Position p, TileType tile) {
        return tile == TileType.GATE ? gateState(p).isPassable() : tile.isPassableByDefault();
    }

    @Override
    public boolean stopsExplosion(Position p, TileType tile) {
        return tile == TileType.GATE && gateState(p).stopsExplosion();
    }

    @Override
    public char symbolAt(Position p, TileType tile) {
        return tile == TileType.GATE ? gateState(p).symbol() : tile.symbol();
    }

    @Override
    public void onPlayerEnter(Position p, TileType tile) {
        if (tile == TileType.SWITCH) {
            toggleGates();
        }
    }

    /** Ganti kondisi seluruh Gate secara bersamaan (F07.3.2 poin 4-7). */
    public synchronized void toggleGates() {
        gatesOpen = !gatesOpen;
        switchActivations++;
        for (Map.Entry<Position, GateState> e : gates.entrySet()) {
            if (gatesOpen) {
                e.setValue(GateState.OPEN);
            } else if (e.getValue() != GateState.CLOSED) {
                e.setValue(GateState.CLOSING);
            }
        }
        LOG.info(() -> "Switch diaktifkan, seluruh Gate " + (gatesOpen ? "OPEN" : "menutup"));
    }

    /** Selesaikan penutupan Gate yang tile-nya sudah kosong. */
    @Override
    public synchronized void update(double dt, TileOccupancy occupancy) {
        if (gatesOpen) {
            return;
        }
        for (Map.Entry<Position, GateState> e : gates.entrySet()) {
            if (e.getValue() == GateState.CLOSING && !occupancy.isOccupied(e.getKey())) {
                e.setValue(GateState.CLOSED);
            }
        }
    }

    @Override
    public synchronized void reset() {
        gatesOpen = false;
        switchActivations = 0;
        gates.replaceAll((p, s) -> GateState.CLOSED);
    }

    @Override
    public List<String> statusLines() {
        long waiting = gates.values().stream().filter(s -> s == GateState.CLOSING).count();
        String state = gatesOpen ? "TERBUKA" : "TERTUTUP";
        return List.of("Gate: " + state + (waiting > 0 ? " (" + waiting + " menunggu tile kosong)" : ""));
    }

    /** Kondisi Gate di posisi tersebut; posisi yang bukan Gate dianggap CLOSED. */
    public GateState gateState(Position p) {
        return gates.getOrDefault(p, GateState.CLOSED);
    }

    /** True jika Switch terakhir memerintahkan Gate terbuka. */
    public boolean isGatesOpen() {
        return gatesOpen;
    }

    public int getSwitchActivations() {
        return switchActivations;
    }
}
