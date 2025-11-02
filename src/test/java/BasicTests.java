import graph.model.Graph;
import graph.scc.TarjanSCC;
import graph.scc.CondensationGraph;
import graph.topo.TopoSort;
import graph.dagsp.DagShortestPaths;
import graph.util.Metrics;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BasicTests {

    @Test
    public void testSCCSimpleCycle() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1); g.addEdge(1,2,1); g.addEdge(2,0,1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        int[] cid = t.run();
        int max = -1;
        for (int v: cid) max = Math.max(max, v);
        assertEquals(1, max+1, "Whole graph is one SCC");
    }

    @Test
    public void testTopoOnDAG() {
        Graph dag = new Graph(4, true);
        dag.addEdge(0,1,1); dag.addEdge(1,2,1); dag.addEdge(0,3,1);
        Metrics m = new Metrics();
        TopoSort ts = new TopoSort(dag, m);
        var order = ts.kahn();
        assertEquals(4, order.size());
        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(1) < order.indexOf(2));
    }

    @Test
    public void testDAGSP() {
        Graph dag = new Graph(4, true);
        dag.addEdge(0,1,2); dag.addEdge(1,2,3); dag.addEdge(0,3,10);
        Metrics m = new Metrics();
        DagShortestPaths sp = new DagShortestPaths(dag, m);
        var res = sp.singleSourceShortest(0);
        assertEquals(0L, res.dist[0]);
        assertTrue(res.dist[1] <= 2 && res.dist[3] <= 10);
        var longRes = sp.longestPathFrom(0);
        assertTrue(longRes.dist[3] >= 10);
    }

    @Test
    public void testCondensation() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1); g.addEdge(1,0,1);
        g.addEdge(1,2,1); g.addEdge(2,3,1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g, m);
        int[] cid = t.run();
        int cc = 0; for (int v: cid) cc = Math.max(cc, v+1);
        CondensationGraph cg = new CondensationGraph(g, cid, cc);
        assertTrue(cg.dag.n >= 2);
    }
}
