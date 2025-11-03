package graph.condense;

import graph.io.DatasetLoader.PairIntLong;

import java.util.*;

public class CondensationBuilder {

    public static class Condensation {
        public final int compN;
        public final List<List<PairIntLong>> adj;

        public Condensation(int compN, List<List<PairIntLong>> adj) {
            this.compN = compN;
            this.adj = adj;
        }
    }

    public static Condensation build(int n, List<List<PairIntLong>> edges, int[] compMap) {
        int compN = Arrays.stream(compMap).max().orElse(0) + 1;
        List<Set<PairIntLong>> tempAdj = new ArrayList<>();

        for (int i = 0; i < compN; i++) tempAdj.add(new HashSet<>());


        for (int u = 0; u < n; u++) {
            for (PairIntLong e : edges.get(u)) {
                int cu = compMap[u];
                int cv = compMap[e.to];
                if (cu != cv) {
                    tempAdj.get(cu).add(new PairIntLong(cv, e.weight));
                }
            }
        }

        List<List<PairIntLong>> adj = new ArrayList<>();
        for (Set<PairIntLong> s : tempAdj) {
            adj.add(new ArrayList<>(s));
        }

        return new Condensation(compN, adj);
    }

    // 🔹 Агрегация рёбер по минимальному весу (если есть дубликаты)
    public static List<List<PairIntLong>> aggregateMinWeights(int compN, List<List<PairIntLong>> adj) {
        List<Map<Integer, Long>> tmp = new ArrayList<>();
        for (int i = 0; i < compN; i++) tmp.add(new HashMap<>());

        for (int u = 0; u < compN; u++) {
            for (PairIntLong e : adj.get(u)) {
                tmp.get(u).merge(e.to, e.weight, Math::min);
            }
        }

        List<List<PairIntLong>> result = new ArrayList<>();
        for (int u = 0; u < compN; u++) {
            List<PairIntLong> list = new ArrayList<>();
            for (Map.Entry<Integer, Long> en : tmp.get(u).entrySet()) {
                list.add(new PairIntLong(en.getKey(), en.getValue()));
            }
            result.add(list);
        }

        return result;
    }
}
