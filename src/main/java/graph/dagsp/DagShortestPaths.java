package graph.dagsp;

import graph.model.Graph;
import graph.topo.TopoSort;
import graph.util.Metrics;
import java.util.*;

public class DagShortestPaths {
    private final Graph dag;
    private final Metrics metrics;
    private List<Integer> topo;

    public DagShortestPaths(Graph dag, Metrics m) {
        this.dag = dag; this.metrics = m;
        this.topo = null;
    }

    public static class Result {
        public final long[] dist;
        public final int[] prev;
        public Result(long[] dist, int[] prev){ this.dist=dist; this.prev=prev; }
        public List<Integer> reconstruct(int t){
            List<Integer> path = new ArrayList<>();
            if (dist[t]==Long.MAX_VALUE) return path;
            for (int cur=t; cur!=-1; cur=prev[cur]) path.add(cur);
            Collections.reverse(path); return path;
        }
    }

    private List<Integer> topo() {
        if (topo == null) {
            TopoSort ts = new TopoSort(dag, new Metrics());
            topo = ts.kahn();
        }
        return topo;
    }

    public Result singleSourceShortest(int s) {
        long t0 = System.nanoTime();
        int n = dag.n;
        long[] dist = new long[n];
        int[] prev = new int[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[s]=0;
        for (int u: topo()) {
            if (dist[u]==Long.MAX_VALUE) continue;
            for (Graph.Edge e: dag.adj().get(u)) {
                long nd = dist[u] + e.w;
                metrics.relaxations++;
                if (nd < dist[e.v]) { dist[e.v] = nd; prev[e.v]=u; }
            }
        }
        metrics.timeNs += System.nanoTime()-t0;
        return new Result(dist, prev);
    }

    public Result longestPathFrom(int s) {
        long t0 = System.nanoTime();
        int n = dag.n;
        long[] dist = new long[n];
        int[] prev = new int[n];
        Arrays.fill(dist, Long.MIN_VALUE/4);
        Arrays.fill(prev, -1);
        dist[s]=0;
        for (int u: topo()) {
            if (dist[u]==Long.MIN_VALUE/4) continue;
            for (Graph.Edge e: dag.adj().get(u)) {
                long nd = dist[u] + e.w;
                metrics.relaxations++;
                if (nd > dist[e.v]) { dist[e.v] = nd; prev[e.v]=u; }
            }
        }
        metrics.timeNs += System.nanoTime()-t0;
        return new Result(dist, prev);
    }
}
