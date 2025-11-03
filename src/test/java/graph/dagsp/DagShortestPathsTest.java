package graph.dagsp;

import graph.io.DatasetLoader.PairIntLong;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DagShortestPathsTest {

    @Test
    void testShortestSimple() {
        // DAG with 4 nodes 0->1 (3), 0->2 (1), 2->1 (1), 1->3 (2)
        int n = 4;
        List<List<PairIntLong>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        adj.get(0).add(new PairIntLong(1, 3));
        adj.get(0).add(new PairIntLong(2, 1));
        adj.get(2).add(new PairIntLong(1,1));
        adj.get(1).add(new PairIntLong(3,2));
        List<Integer> topo = List.of(0,2,1,3);
        DagShortestPaths.Result res = DagShortestPaths.shortest(n, adj, topo, 0);
        assertEquals(0, res.dist[0]);
        assertEquals(2, res.dist[1]); // via 0->2->1 = 1+1
        assertEquals(1, res.dist[2]);
        assertEquals(4, res.dist[3]); // 0->2->1->3 = 1+1+2
        // reconstruct path to 3
        List<Integer> path = DagShortestPaths.reconstructPath(0, 3, res.prev);
        assertNotNull(path);
        assertEquals(List.of(0,2,1,3), path);
    }
}
