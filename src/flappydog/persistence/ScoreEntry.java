package flappydog.persistence;

/**
 * Una fila de la tabla de puntajes. Se ordena por puntos y,
 * en empate, por tiempo de supervivencia (y luego por fecha).
 */
public class ScoreEntry implements Comparable<ScoreEntry> {

    private final String name;
    private final int score;
    private final int timeSeconds;
    private final int bones;
    private final long timestamp;

    public ScoreEntry(String name, int score, int timeSeconds, int bones, long timestamp) {
        this.name = sanitizeName(name);
        this.score = score;
        this.timeSeconds = timeSeconds;
        this.bones = bones;
        this.timestamp = timestamp;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public int getTimeSeconds() {
        return timeSeconds;
    }

    public int getBones() {
        return bones;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public int compareTo(ScoreEntry other) {
        int byScore = Integer.compare(other.score, score);
        if (byScore != 0) {
            return byScore;
        }
        int byTime = Integer.compare(other.timeSeconds, timeSeconds);
        if (byTime != 0) {
            return byTime;
        }
        return Long.compare(timestamp, other.timestamp);
    }

    /** Limpia el nombre: sin controles, maximo 16 caracteres, nunca vacio. */
    public static String sanitizeName(String raw) {
        if (raw == null) {
            raw = "";
        }
        String cleaned = raw.replaceAll("[\\p{Cntrl}]", " ").trim();
        if (cleaned.isEmpty()) {
            return "JUGADOR";
        }
        if (cleaned.length() > 16) {
            cleaned = cleaned.substring(0, 16);
        }
        return cleaned;
    }
}
