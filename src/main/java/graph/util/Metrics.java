package graph.util;

import java.util.HashMap;
import java.util.Map;

public class Metrics {
    private long startNs;
    private long endNs;
    private final Map<String, Long> counters = new HashMap<>();

    public void start() { startNs = System.nanoTime(); }
    public void stop() { endNs = System.nanoTime(); }
    public long elapsedNs() { return endNs - startNs; }

    public void inc(String key) { counters.merge(key, 1L, Long::sum); }
    public void add(String key, long delta) { counters.merge(key, delta, Long::sum); }
    public long get(String key) { return counters.getOrDefault(key, 0L); }
    public Map<String, Long> getAll() { return counters; }

    @Override
    public String toString() {
        return "elapsedNs=" + elapsedNs() + ", counters=" + counters.toString();
    }
}
