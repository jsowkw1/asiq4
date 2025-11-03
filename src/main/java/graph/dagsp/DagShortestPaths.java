package graph.dagsp;

import graph.io.DatasetLoader.PairIntLong;
import java.util.*;

public class DagShortestPaths {

    public static final long INF = Long.MAX_VALUE / 4;

    public static class Result {
        public final long[] dist;
        public final int[] prev;

        public Result(long[] dist, int[] prev) {
            this.dist = dist;
            this.prev = prev;
        }
    }

    // ---------- Добавляем Metrics ----------
    public static class Metrics {
        public long relaxations = 0;
    }

    public static Result shortest(int n, List<List<PairIntLong>> adj, List<Integer> topo, int source, Metrics metrics) {
        long[] dist = new long[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] == INF) continue;
            for (PairIntLong e : adj.get(u)) {
                long nd = dist[u] + e.weight;
                if (nd < dist[e.to]) {
                    dist[e.to] = nd;
                    prev[e.to] = u;
                    if (metrics != null) metrics.relaxations++;
                }
            }
        }
        return new Result(dist, prev);
    }

    public static Result longest(int n, List<List<PairIntLong>> adj, List<Integer> topo, Metrics metrics) {
        long[] dist = new long[n];
        int[] prev = new int[n];
        Arrays.fill(dist, Long.MIN_VALUE);
        Arrays.fill(prev, -1);

        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (PairIntLong e : adj.get(u)) indeg[e.to]++;
        }

        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) dist[i] = 0;
        }

        for (int u : topo) {
            if (dist[u] == Long.MIN_VALUE) continue;
            for (PairIntLong e : adj.get(u)) {
                long nd = dist[u] + e.weight;
                if (nd > dist[e.to]) {
                    dist[e.to] = nd;
                    prev[e.to] = u;
                    if (metrics != null) metrics.relaxations++;
                }
            }
        }
        return new Result(dist, prev);
    }

    public static List<Integer> reconstructPath(int src, int tgt, int[] prev) {
        List<Integer> path = new ArrayList<>();
        for (int cur = tgt; cur != -1; cur = prev[cur]) {
            path.add(cur);
            if (cur == src) break;
        }
        Collections.reverse(path);
        if (path.get(0) != src && src != -1) return null;
        return path;
    }
}
