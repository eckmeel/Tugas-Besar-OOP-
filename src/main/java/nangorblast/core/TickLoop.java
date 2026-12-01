package nangorblast.core;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loop yang berjalan di thread sendiri dan memanggil {@link #onTick(double)}
 * secara berkala. Bisa dijeda, dilanjutkan, dan dihentikan.
 *
 * Template Method: alur loop (tunggu jika dijeda, hitung dt, panggil tick,
 * tidur) sudah tetap di sini, subclass cukup mengisi {@link #onTick(double)}.
 * Dipakai oleh GameLoop dan bisa dipakai juga untuk Enemy Loop.
 *
 * Concurrency: {@code lock} dipegang selama satu tick berjalan. Karena itu
 * {@link #pause()} baru selesai setelah tick yang sedang berjalan selesai,
 * sehingga aman me-reset dunia setelah semua loop dijeda.
 */
public abstract class TickLoop implements Runnable {

    private static final Logger LOG = Logger.getLogger(TickLoop.class.getName());

    private final String name;
    private final long tickMillis;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition unpaused = lock.newCondition();

    private volatile boolean running;
    private boolean paused;
    private Thread thread;

    protected TickLoop(String name, long tickMillis) {
        this.name = name;
        this.tickMillis = tickMillis;
    }

    /** Isi pekerjaan satu tick. {@code dt} adalah waktu sejak tick sebelumnya dalam detik. */
    protected abstract void onTick(double dt);

    public synchronized void start() {
        if (running) {
            return;
        }
        running = true;
        paused = false;
        thread = new Thread(this, name);
        thread.setDaemon(true);
        thread.start();
        LOG.info(() -> "Loop '" + name + "' dimulai");
    }

    @Override
    public final void run() {
        long last = System.nanoTime();
        while (running) {
            lock.lock();
            try {
                if (waitWhilePaused()) {
                    last = System.nanoTime();
                }
                if (!running) {
                    break;
                }
                long now = System.nanoTime();
                double dt = (now - last) / 1_000_000_000.0;
                last = now;
                onTick(dt);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Error di loop '" + name + "'", e);
            } finally {
                lock.unlock();
            }
            sleepQuietly();
        }
        LOG.info(() -> "Loop '" + name + "' berhenti");
    }

    /** @return true jika loop sempat menunggu karena dijeda */
    private boolean waitWhilePaused() throws InterruptedException {
        boolean waited = false;
        while (paused && running) {
            waited = true;
            unpaused.await();
        }
        return waited;
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(tickMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running = false;
        }
    }

    /** Jeda loop. Method ini menunggu sampai tick yang sedang berjalan selesai. */
    public void pause() {
        lock.lock();
        try {
            paused = true;
        } finally {
            lock.unlock();
        }
    }

    public void resume() {
        lock.lock();
        try {
            paused = false;
            unpaused.signalAll();
        } finally {
            lock.unlock();
        }
    }

    /** Hentikan loop. Aman dipanggil dari dalam loop itu sendiri. */
    public void stop() {
        running = false;
        resume();
        Thread t;
        synchronized (this) {
            t = thread;
        }
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isRunning() {
        return running;
    }

    public String getName() {
        return name;
    }
}
