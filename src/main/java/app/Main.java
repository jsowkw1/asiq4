package app;

import graph.condense.CondensationBuilder;
import graph.dagsp.DagShortestPaths;
import graph.io.DatasetLoader;
import graph.io.DatasetLoader.PairIntLong;
import graph.scc.TarjanSCC;
import graph.topo.KahnTopologicalSort;
import graph.util.Metrics;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        String path = "data/large3.json";
        if (args.length >= 1) path = args[0];

        if (!Files.exists(Paths.get(path))) {
            System.err.println("Data file not found: " + path);
            System.exit(1);
        }

        DatasetLoader.GraphData gd = DatasetLoader.loadFromFile(path);
        System.out.printf("Loaded graph: vertices=%d, edges=%d, source=%d%n",
                gd.n, gd.edges.size(), gd.source);

        Metrics metrics = new Metrics();

        // ---------- Step 1: Build adjacency ----------
        metrics.start();
        List<List<Integer>> adj = DatasetLoader.buildAdjSimple(gd.n, gd.edges);
        List<List<PairIntLong>> adjWeighted = DatasetLoader.buildAdjWeighted(gd.n, gd.edges);
        metrics.stop();
        System.out.printf("Adjacency build time: %.3f ms%n", metrics.elapsedNs() / 1_000_000.0);

        // ---------- Step 2: SCC ----------
        metrics.start();
        TarjanSCC scc = new TarjanSCC(gd.n, adj);
        List<List<Integer>> sccs = scc.run();
        metrics.stop();
        System.out.printf("SCC time: %.3f ms, DFS calls=%d, edges visited=%d%n",
                metrics.elapsedNs() / 1_000_000.0, scc.metrics.dfsCalls, scc.metrics.edgesVisited);

        int[] compMap = TarjanSCC.buildComponentMap(sccs, gd.n);

        // ---------- Step 3: Condensation ----------
        metrics.start();
        CondensationBuilder.Condensation cond = CondensationBuilder.build(gd.n, adjWeighted, compMap);
        List<List<PairIntLong>> condAgg = CondensationBuilder.aggregateMinWeights(cond.compN, cond.adj);
        metrics.stop();
        System.out.printf("Condensation time: %.3f ms%n", metrics.elapsedNs() / 1_000_000.0);

        // ---------- Step 4: Topological Sort ----------
        metrics.start();
        long[] ops = new long[2];
        List<Integer> topo = KahnTopologicalSort.sort(cond.compN, condAgg, ops);
        metrics.stop();
        System.out.printf("Topological sort time: %.3f ms, pops=%d, pushes=%d%n",
                metrics.elapsedNs() / 1_000_000.0, ops[0], ops[1]);

        // ---------- Step 5: Shortest Paths ----------
        int srcComp = compMap[gd.source];
        DagShortestPaths.Metrics spMetrics = new DagShortestPaths.Metrics();
        metrics.start();
        DagShortestPaths.Result sp = DagShortestPaths.shortest(cond.compN, condAgg, topo, srcComp, spMetrics);
        metrics.stop();
        System.out.printf("Shortest paths time: %.3f ms, relaxations=%d%n",
                metrics.elapsedNs() / 1_000_000.0, spMetrics.relaxations);

        // ---------- Optional: print results ----------
        System.out.println("\nShortest Distances by Component:");
        for (int i = 0; i < sp.dist.length; i++) {
            System.out.printf("  Component %d -> %s%n", i,
                    sp.dist[i] >= DagShortestPaths.INF ? "INF" : sp.dist[i]);
        }
    }

}
