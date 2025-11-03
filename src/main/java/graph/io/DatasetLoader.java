package graph.io;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.*;

public class DatasetLoader {

    public static class Edge {
        public int u;
        public int v;
        public long w;
    }

    public static class GraphData {
        public boolean directed;
        public int n;
        public List<Edge> edges;
        public int source;
        public String weight_model;
    }

    public static GraphData loadFromFile(String path) throws Exception {
        Gson gson = new Gson();
        try (FileReader fr = new FileReader(path)) {
            return gson.fromJson(fr, GraphData.class);
        }
    }

    // Helper to build adjacency lists (weights and simple)
    public static List<List<Integer>> buildAdjSimple(int n, List<Edge> edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) adj.get(e.u).add(e.v);
        return adj;
    }

    public static List<List<PairIntLong>> buildAdjWeighted(int n, List<Edge> edges) {
        List<List<PairIntLong>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) adj.get(e.u).add(new PairIntLong(e.v, e.w));
        return adj;
    }

    public static class PairIntLong {
        public int to;
        public long weight;

        public PairIntLong(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

}
