package graph.topo;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class KahnTopologicalSortTest {

    @Test
    void testSimpleDAG() {
        int n = 5;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        // 0->1, 0->2, 1->3, 2->3, 3->4
        adj.get(0).add(1);
        adj.get(0).add(2);
        adj.get(1).add(3);
        adj.get(2).add(3);
        adj.get(3).add(4);
        long[] ops = new long[2];
        List<Integer> topo = KahnTopologicalSort.sort(n, (List)adj, ops);
        assertEquals(5, topo.size());
        // topo must respect edges: 0 before 1 and 2, 1 and 2 before 3, 3 before 4
        assertTrue(indexOf(topo,0) < indexOf(topo,1));
        assertTrue(indexOf(topo,0) < indexOf(topo,2));
        assertTrue(indexOf(topo,1) < indexOf(topo,3));
        assertTrue(indexOf(topo,2) < indexOf(topo,3));
        assertTrue(indexOf(topo,3) < indexOf(topo,4));
    }

    private int indexOf(List<Integer> l, int v) {
        for (int i = 0; i < l.size(); i++) if (l.get(i) == v) return i;
        return -1;
    }
}
