import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class History {

    public static final class Entry {
        public final BigDecimal x;
        public final BigDecimal y;
        public final BigDecimal r;

        public final String xString;
        public final String yString;
        public final String rString;

        public final boolean hit;
        public final String time;
        public final long scriptMs;

        public Entry(
                BigDecimal x, BigDecimal y, BigDecimal r,
                String xString, String yString, String rString,
                boolean hit, String time, long scriptMs) {

            this.x = x;
            this.y = y;
            this.r = r;

            this.xString = xString;
            this.yString = yString;
            this.rString = rString;

            this.hit = hit;
            this.time = time;
            this.scriptMs = scriptMs;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public synchronized void add(Entry entry) {
        entries.add(entry);
    }

    public synchronized List<Entry> snapshot() {
        return new ArrayList<>(entries);
    }

    public synchronized void clear() {
        entries.clear();
    }
}
