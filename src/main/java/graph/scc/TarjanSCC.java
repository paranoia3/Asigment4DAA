package graph.scc;

import graph.model.Graph;
import graph.util.Metrics;
import java.util.*;

public class TarjanSCC {
    private final Graph g;
    private final Metrics metrics;
    private int timer = 0, compCount = 0;
    private final int[] disc, low, compId;
    private final boolean[] inStack;
    private final Deque<Integer> st = new ArrayDeque<>();

    public TarjanSCC(Graph g, Metrics m) {
        this.g = g; this.metrics = m;
        disc = new int[g.n]; Arrays.fill(disc, -1);
        low = new int[g.n];
        compId = new int[g.n]; Arrays.fill(compId, -1);
        inStack = new boolean[g.n];
    }

    public int[] run() {
        long t0 = System.nanoTime();
        for (int v=0; v<g.n; v++) if (disc[v]==-1) dfs(v);
        metrics.timeNs += System.nanoTime() - t0;
        return compId;
    }

    private void dfs(int u){
        metrics.dfsVisits++;
        disc[u] = low[u] = timer++;
        st.push(u); inStack[u] = true;

        for (Graph.Edge e: g.adj().get(u)) {
            metrics.dfsEdges++;
            int v = e.v;
            if (disc[v] == -1){
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u] == disc[u]) {
            while (true) {
                int v = st.pop();
                inStack[v] = false;
                compId[v] = compCount;
                if (v==u) break;
            }
            compCount++;
        }
    }

    public int components() { return compCount; }
}
