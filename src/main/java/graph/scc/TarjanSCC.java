package graph.scc;

import java.util.*;

public class TarjanSCC {
    private final int n;
    private final List<List<Integer>> adj;

    private int index;
    private int[] indices;
    private int[] low;
    private boolean[] onStack;
    private Deque<Integer> stack;

    private final List<List<Integer>> sccs = new ArrayList<>();


    public static class Metrics {
        public long dfsCalls = 0;
        public long edgesVisited = 0;
    }
    public final Metrics metrics = new Metrics();

    public TarjanSCC(int n, List<List<Integer>> adj) {
        this.n = n;
        this.adj = adj;
    }

    public List<List<Integer>> run() {
        indices = new int[n];
        Arrays.fill(indices, -1);
        low = new int[n];
        onStack = new boolean[n];
        stack = new ArrayDeque<>();
        index = 0;
        sccs.clear();

        for (int v = 0; v < n; v++) {
            if (indices[v] == -1) {
                dfs(v);
            }
        }

        sccs.sort(Comparator.comparingInt(a -> Collections.min(a)));
        return sccs;
    }

    private void dfs(int v) {
        metrics.dfsCalls++;

        indices[v] = index;
        low[v] = index;
        index++;
        stack.push(v);
        onStack[v] = true;

        for (int w : adj.get(v)) {
            metrics.edgesVisited++;
            if (indices[w] == -1) {
                dfs(w);
                low[v] = Math.min(low[v], low[w]);
            } else if (onStack[w]) {
                low[v] = Math.min(low[v], indices[w]);
            }
        }

        // Root of SCC found
        if (low[v] == indices[v]) {
            List<Integer> component = new ArrayList<>();
            while (true) {
                int w = stack.pop();
                onStack[w] = false;
                component.add(w);
                if (w == v) break;
            }
            Collections.sort(component);
            sccs.add(component);
        }
    }


    public static int[] buildComponentMap(List<List<Integer>> sccs, int n) {
        int[] map = new int[n];
        for (int i = 0; i < sccs.size(); i++) {
            for (int node : sccs.get(i)) {
                map[node] = i;
            }
        }
        return map;
    }
}
