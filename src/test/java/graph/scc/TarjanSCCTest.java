package graph.scc;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TarjanSCCTest {

    @Test
    void testSimpleCycle() {
        int n = 4;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        // 0->1->2->0 and 3 alone
        adj.get(0).add(1);
        adj.get(1).add(2);
        adj.get(2).add(0);
        TarjanSCC t = new TarjanSCC(n, adj);
        var sccs = t.run();
        // expect two components: [0,1,2] and [3]
        assertEquals(2, sccs.size());
        boolean foundSize3 = sccs.stream().anyMatch(l -> l.size() == 3);
        assertTrue(foundSize3);
    }
}
