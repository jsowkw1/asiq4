package graph.topo;

import graph.io.DatasetLoader.PairIntLong;
import java.util.*;

public class KahnTopologicalSort {

    public static List<Integer> sort(int n, List<List<PairIntLong>> adj, long[] ops) {
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (PairIntLong e : adj.get(u)) {
                indeg[e.to]++;
            }
        }

        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) {
                q.add(i);
                ops[1]++; // push
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            ops[0]++; // pop
            order.add(u);
            for (PairIntLong e : adj.get(u)) {
                indeg[e.to]--;
                if (indeg[e.to] == 0) {
                    q.add(e.to);
                    ops[1]++; // push
                }
            }
        }

        if (order.size() != n) {
            System.err.println("Warning: Graph is not a DAG (contains cycles)");
        }
        return order;
    }
}
