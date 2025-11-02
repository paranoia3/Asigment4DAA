package graph.scc;

import graph.model.Graph;
import java.util.*;

public class CondensationGraph {
    public final Graph dag;
    public final int compCount;
    public final List<List<Integer>> compMembers;

    public CondensationGraph(Graph original, int[] compId, int compCount) {
        this.compCount = compCount;
        this.dag = new Graph(compCount, true);
        this.compMembers = new ArrayList<>(compCount);
        for (int i=0;i<compCount;i++) compMembers.add(new ArrayList<>());
        for (int v=0; v<original.n; v++) compMembers.get(compId[v]).add(v);

        Set<Long> seen = new HashSet<>();
        for (int u=0; u<original.n; u++) {
            int cu = compId[u];
            for (graph.model.Graph.Edge e: original.adj().get(u)) {
                int cv = compId[e.v];
                if (cu != cv) {
                    long key = (((long)cu)<<32) ^ (cv & 0xffffffffL);
                    if (seen.add(key)) { dag.addEdge(cu, cv, e.w); }
                }
            }
        }
    }
}
