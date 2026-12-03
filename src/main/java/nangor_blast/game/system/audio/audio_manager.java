
package nangor_blast.game.system.audio;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.AudioDevice;
import javazoom.jl.player.Player;

public class audio_manager {

    private static final String AUDIO_PATH = "/audio/";

    private static final audio_manager instance = new audio_manager();

    public static audio_manager get_instance() {
        return instance;
    }

    private Player bgm_player;
    private audio_device bgm_device;
    private Thread bgm_thread;

    private final Set<Player> sfx_players = new CopyOnWriteArraySet<>();
    private final Set<Thread> sfx_threads = new CopyOnWriteArraySet<>();

    private audio_bgm current_bgm;

    private volatile float bgm_volume = 0.7f;
    private volatile float sfx_volume = 1.0f;

    private volatile boolean muted = false;
    private volatile boolean bgm_paused = false;
    private volatile boolean closed = false;

    private int bgm_generation = 0;

    public synchronized void play_bgm(audio_bgm bgm) {

        if (closed || muted || bgm == null) {
            return;
        }

        if (current_bgm == bgm && bgm_thread != null && bgm_thread.isAlive()) {
            return;
        }

        stop_bgm();

        current_bgm = bgm;
        bgm_paused = false;

        int generation = ++bgm_generation;

        bgm_thread = new Thread(() -> {

            while (!closed && !Thread.currentThread().isInterrupted()) {

                synchronized (audio_manager.this) {

                    if (generation != bgm_generation || muted || bgm_paused) {
                        break;
                    }
                }

                Player player = null;
                audio_device device = null;

                try {

                    String path = AUDIO_PATH + bgm.get_path();

                    InputStream stream = audio_manager.class.getResourceAsStream(path);

                    if (stream == null) {
                        System.err.println("BGM not found: " + path);
                        break;
                    }

                    BufferedInputStream input = new BufferedInputStream(stream);

                    device = new audio_device(bgm_volume);

                    player = new Player(input, device);

                    synchronized (audio_manager.this) {

                        if (generation != bgm_generation || muted || bgm_paused || closed) {
                            player.close();
                            break;
                        }

                        bgm_player = player;
                        bgm_device = device;
                    }

                    player.play();

                } catch (Exception e) {

                    if (!closed && generation == bgm_generation) {
                        System.err.println("Failed to play BGM: " + e.getMessage());
                        e.printStackTrace();
                    }

                    break;

                } finally {

                    if (player != null) {
                        player.close();
                    }

                    synchronized (audio_manager.this) {

                        if (bgm_player == player) {
                            bgm_player = null;
                            bgm_device = null;
                        }
                    }
                }

                synchronized (audio_manager.this) {

                    if (generation != bgm_generation || muted || bgm_paused || closed) {
                        break;
                    }
                }
            }

        });

        bgm_thread.setName("nangor-blast-bgm");
        bgm_thread.setDaemon(true);
        bgm_thread.start();
    }

    public synchronized void stop_bgm() {

        bgm_generation++;

        if (bgm_player != null) {
            bgm_player.close();
            bgm_player = null;
        }

        bgm_device = null;

        if (bgm_thread != null) {
            bgm_thread.interrupt();
            bgm_thread = null;
        }

        current_bgm = null;
        bgm_paused = false;
    }

    public synchronized void pause_bgm() {

        if (current_bgm == null || bgm_paused) {
            return;
        }

        bgm_paused = true;
        bgm_generation++;

        if (bgm_player != null) {
            bgm_player.close();
            bgm_player = null;
        }

        bgm_device = null;

        if (bgm_thread != null) {
            bgm_thread.interrupt();
            bgm_thread = null;
        }
    }

    public synchronized void resume_bgm() {

        if (closed || muted || !bgm_paused || current_bgm == null) {
            return;
        }

        audio_bgm bgm = current_bgm;

        bgm_paused = false;

        play_bgm(bgm);
    }

    public void play_sfx(audio_sfx sfx) {

        if (sfx == null || closed || muted) {
            return;
        }

        Thread sfx_thread = new Thread(() -> {

            Player player = null;

            try {

                String path = AUDIO_PATH + sfx.get_path();

                InputStream stream = audio_manager.class.getResourceAsStream(path);

                if (stream == null) {
                    System.err.println("SFX not found: " + path);
                    return;
                }

                BufferedInputStream input = new BufferedInputStream(stream);

                audio_device device = new audio_device(sfx_volume);

                player = new Player(input, device);

                sfx_players.add(player);

                if (!closed && !muted) {
                    player.play();
                }

            } catch (Exception e) {

                if (!closed) {
                    System.err.println("Failed to play SFX: " + e.getMessage());
                    e.printStackTrace();
                }

            } finally {

                if (player != null) {
                    player.close();
                    sfx_players.remove(player);
                }

                sfx_threads.remove(Thread.currentThread());
            }
        });

        sfx_thread.setName("nangor-blast-sfx-" + sfx.name());
        sfx_thread.setDaemon(true);

        sfx_threads.add(sfx_thread);
        sfx_thread.start();
    }

    public synchronized void set_bgm_volume(float volume) {

        bgm_volume = Math.max(0.0f, Math.min(1.0f, volume));

        if (bgm_device != null) {
            bgm_device.set_volume(bgm_volume);
        }
    }

    public synchronized void set_sfx_volume(float volume) {

        sfx_volume = Math.max(0.0f, Math.min(1.0f, volume));
    }

    public synchronized float get_bgm_volume() {

        return bgm_volume;
    }

    public synchronized float get_sfx_volume() {

        return sfx_volume;
    }

    public synchronized void set_muted(boolean muted) {

        if (this.muted == muted) {
            return;
        }

        this.muted = muted;

        if (muted) {

            if (bgm_player != null) {
                bgm_player.close();
                bgm_player = null;
            }

            bgm_device = null;

            bgm_generation++;

            if (bgm_thread != null) {
                bgm_thread.interrupt();
                bgm_thread = null;
            }

            for (Player player : sfx_players) {
                player.close();
            }

            sfx_players.clear();

        } else if (bgm_paused) {

            resume_bgm();

        } else if (current_bgm != null) {

            audio_bgm bgm = current_bgm;
            play_bgm(bgm);
        }
    }

    public synchronized void toggle_mute() {

        set_muted(!muted);
    }

    public synchronized boolean is_muted() {

        return muted;
    }

    public synchronized audio_bgm get_current_bgm() {

        return current_bgm;
    }

    public synchronized boolean is_bgm_paused() {

        return bgm_paused;
    }

    public synchronized void close() {

        if (closed) {
            return;
        }

        closed = true;

        stop_bgm();

        for (Player player : sfx_players) {
            player.close();
        }

        sfx_players.clear();

        for (Thread thread : sfx_threads) {
            thread.interrupt();
        }

        sfx_threads.clear();
    }

    private static class audio_device implements AudioDevice {

        private SourceDataLine source;

        private volatile boolean open;
        private volatile float volume;

        private Decoder decoder;

        public audio_device(float volume) {

            this.volume = volume;
        }

        public void set_volume(float volume) {

            this.volume = Math.max(0.0f, Math.min(1.0f, volume));
        }

        @Override
        public synchronized void open(Decoder decoder) throws JavaLayerException {

            if (open) {
                return;
            }

            this.decoder = decoder;

            open = true;
        }

        private synchronized void initialize_audio() throws JavaLayerException {

            if (source != null) {
                return;
            }

            if (decoder == null) {
                throw new JavaLayerException("Decoder is not initialized");
            }

            int sample_rate = decoder.getOutputFrequency();
            int channels = decoder.getOutputChannels();

            if (sample_rate <= 0 || channels <= 0) {
                throw new JavaLayerException(
                    "Invalid audio format: " + sample_rate + " Hz, " + channels + " channels"
                );
            }

            AudioFormat format = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                sample_rate,
                16,
                channels,
                channels * 2,
                sample_rate,
                false
            );

            try {

                source = AudioSystem.getSourceDataLine(format);

                source.open(format, 16384);
                source.start();

            } catch (LineUnavailableException | IllegalArgumentException e) {

                throw new JavaLayerException("Cannot open audio device", e);
            }
        }

        @Override
        public synchronized void write(short[] samples, int offs, int len)
            throws JavaLayerException {

            if (!open || len <= 0) {
                return;
            }

            initialize_audio();

            byte[] buffer = new byte[len * 2];

            float gain = volume;

            int index = 0;

            for (int i = offs; i < offs + len; i++) {

                int sample = (int) (samples[i] * gain);

                sample = Math.max(-32768, Math.min(32767, sample));

                buffer[index++] = (byte) sample;
                buffer[index++] = (byte) (sample >> 8);
            }

            int written = 0;

            while (written < buffer.length && open && source != null) {

                written += source.write(
                    buffer,
                    written,
                    buffer.length - written
                );
            }
        }

        @Override
        public synchronized void close() {

            open = false;

            if (source != null) {

                source.stop();
                source.flush();
                source.close();

                source = null;
            }

            decoder = null;
        }

        @Override
        public boolean isOpen() {

            return open;
        }

        @Override
        public synchronized void flush() {

            if (source != null) {
                source.drain();
            }
        }

        @Override
        public int getPosition() {

            if (source != null) {
                return (int) (source.getMicrosecondPosition() / 1000);
            }

            return 0;
        }
    }
}
