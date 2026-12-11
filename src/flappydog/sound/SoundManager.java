package flappydog.sound;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Efectos de sonido generados por codigo (sin archivos de audio): tonos con
 * envolvente y frecuencia variable. Si el sistema no tiene audio disponible,
 * el juego sigue funcionando en silencio.
 */
public class SoundManager {

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor(new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "flappy-dog-audio");
                    thread.setDaemon(true);
                    return thread;
                }
            });

    private final AtomicBoolean supported = new AtomicBoolean(true);
    private volatile boolean muted;

    public void playJump() {
        tone(520f, 780f, 0.09f, 0.35f);
    }

    public void playBone() {
        tone(1046f, 1568f, 0.08f, 0.30f);
    }

    public void playPoint() {
        tone(880f, 880f, 0.05f, 0.18f);
    }

    public void playCrash() {
        tone(160f, 55f, 0.28f, 0.40f);
    }

    public void toggleMute() {
        muted = !muted;
    }

    public boolean isMuted() {
        return muted;
    }

    private void tone(final float startFreq, final float endFreq,
                      final float seconds, final float volume) {
        if (muted || !supported.get()) {
            return;
        }
        executor.submit(new Runnable() {
            @Override
            public void run() {
                if (muted) {
                    return;
                }
                try {
                    float sampleRate = 44100f;
                    int samples = (int) (sampleRate * seconds);
                    byte[] buffer = new byte[samples * 2];
                    for (int i = 0; i < samples; i++) {
                        float time = i / sampleRate;
                        float progress = (float) i / samples;
                        float frequency = startFreq + (endFreq - startFreq) * progress;
                        // Envolvente: ataque corto y caida suave para no ser molesto.
                        float envelope = Math.min(1f, time / 0.008f) * (1f - progress * 0.85f);
                        float value = (float) Math.sin(2.0 * Math.PI * frequency * time)
                                * envelope * volume;
                        int sample = (int) (value * Short.MAX_VALUE);
                        if (sample > Short.MAX_VALUE) {
                            sample = Short.MAX_VALUE;
                        }
                        if (sample < Short.MIN_VALUE) {
                            sample = Short.MIN_VALUE;
                        }
                        buffer[2 * i] = (byte) (sample & 0xFF);
                        buffer[2 * i + 1] = (byte) ((sample >> 8) & 0xFF);
                    }
                    AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
                    SourceDataLine line = AudioSystem.getSourceDataLine(format);
                    try {
                        line.open(format, 4096);
                        line.start();
                        line.write(buffer, 0, buffer.length);
                        line.drain();
                    } finally {
                        line.close();
                    }
                } catch (Exception e) {
                    // Sin audio (p. ej. servidor sin tarjeta de sonido): el juego sigue.
                    supported.set(false);
                }
            }
        });
    }
}
