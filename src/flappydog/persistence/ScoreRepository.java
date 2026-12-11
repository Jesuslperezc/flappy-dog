package flappydog.persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Guarda el top 10 en un archivo binario propio. No usa serializacion de
 * objetos: el formato esta definido por nosotros, es estable entre versiones
 * y se puede inspeccionar con un editor hexadecimal.
 *
 * <p>Formato (big-endian, tal como escribe DataOutputStream):</p>
 * <pre>
 *   int  MAGIC   0x46445343  ('F','D','S','C')
 *   int  VERSION 1
 *   int  cantidad de entradas
 *   entrada:
 *     UTF  nombre (max 16 chars)
 *     int  puntos
 *     int  segundos sobrevividos
 *     int  huesos recolectados
 *     long epochMillis
 * </pre>
 */
public class ScoreRepository {

    public static final int MAX_ENTRIES = 10;

    private static final int MAGIC = 0x46445343; // 'F','D','S','C'
    private static final int VERSION = 1;

    private final File file;

    public ScoreRepository() {
        this(new File("scores.dat"));
    }

    public ScoreRepository(File file) {
        this.file = file;
    }

    public File getFile() {
        return file;
    }

    /**
     * Lee la tabla completa. Si el archivo no existe o esta danado devuelve
     * una lista vacia (el juego sigue funcionando y lo reemplaza al guardar).
     */
    public synchronized List<ScoreEntry> load() {
        if (!file.exists()) {
            return new ArrayList<ScoreEntry>();
        }
        DataInputStream in = null;
        try {
            in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)));
            int magic = in.readInt();
            if (magic != MAGIC) {
                throw new IOException("no es un archivo de Flappy Dog");
            }
            int version = in.readInt();
            if (version != VERSION) {
                throw new IOException("version no soportada: " + version);
            }
            int count = in.readInt();
            if (count < 0 || count > 1000) {
                throw new IOException("cantidad invalida: " + count);
            }
            List<ScoreEntry> entries = new ArrayList<ScoreEntry>(count);
            for (int i = 0; i < count; i++) {
                String name = in.readUTF();
                int score = in.readInt();
                int time = in.readInt();
                int bones = in.readInt();
                long timestamp = in.readLong();
                entries.add(new ScoreEntry(name, score, time, bones, timestamp));
            }
            Collections.sort(entries);
            return entries;
        } catch (IOException e) {
            System.err.println("Aviso: no se pudo leer " + file.getName()
                    + " (" + e.getMessage() + "). Se usa una tabla vacia.");
            return new ArrayList<ScoreEntry>();
        } catch (RuntimeException e) {
            System.err.println("Aviso: " + file.getName()
                    + " esta corrupto. Se usa una tabla vacia.");
            return new ArrayList<ScoreEntry>();
        } finally {
            closeQuietly(in);
        }
    }

    /** Guarda la tabla completa reemplazando el archivo. */
    public synchronized void save(List<ScoreEntry> entries) {
        DataOutputStream out = null;
        File tmp = new File(file.getAbsolutePath() + ".tmp");
        try {
            out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
            out.writeInt(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(entries.size());
            for (ScoreEntry entry : entries) {
                out.writeUTF(entry.getName());
                out.writeInt(entry.getScore());
                out.writeInt(entry.getTimeSeconds());
                out.writeInt(entry.getBones());
                out.writeLong(entry.getTimestamp());
            }
            out.flush();
            out.close();
            out = null;
            try {
                Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveError) {
                // Respaldo para sistemas de archivos que no permiten renombrar.
                Files.copy(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                tmp.delete();
            }
        } catch (IOException e) {
            System.err.println("Aviso: no se pudo guardar " + file.getName()
                    + ": " + e.getMessage());
        } finally {
            closeQuietly(out);
            if (tmp.exists()) {
                tmp.delete();
            }
        }
    }

    /**
     * Agrega una entrada, ordena, recorta al top 10 y persiste.
     *
     * @return la tabla actualizada
     */
    public synchronized List<ScoreEntry> add(ScoreEntry entry) {
        List<ScoreEntry> entries = load();
        entries.add(entry);
        Collections.sort(entries);
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        save(entries);
        return entries;
    }

    /** true si el puntaje entra en el top actual. */
    public boolean qualifies(int score) {
        List<ScoreEntry> entries = load();
        if (entries.size() < MAX_ENTRIES) {
            return true;
        }
        return score >= entries.get(entries.size() - 1).getScore();
    }

    private static void closeQuietly(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (IOException ignored) {
                // nada que hacer al cerrar
            }
        }
    }
}
