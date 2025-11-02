package graph.topo;

import graph.model.Graph;
import graph.util.Metrics;
import java.util.*;

public class TopoSort {
    private final Graph dag;
    private final Metrics metrics;
    public TopoSort(Graph dag, Metrics m) { this.dag = dag; this.metrics = m; }

    public List<Integer> kahn() {
        long t0 = System.nanoTime();
        int n = dag.n;
        int[] indeg = new int[n];
        for (int u=0; u<n; u++) for (Graph.Edge e: dag.adj().get(u)) indeg[e.v]++;
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0){ dq.add(i); metrics.queuePushes++; }
        List<Integer> order = new ArrayList<>();
        while (!dq.isEmpty()) {
            int u = dq.removeFirst(); metrics.queuePops++;
            order.add(u);
            for (Graph.Edge e: dag.adj().get(u)) {
                if (--indeg[e.v]==0){ dq.add(e.v); metrics.queuePushes++; }
            }
        }
        metrics.timeNs += System.nanoTime()-t0;
        return order;
    }
}
