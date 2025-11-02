package app;

import com.google.gson.*;
import graph.model.Graph;
import graph.scc.*;
import graph.topo.TopoSort;
import graph.dagsp.DagShortestPaths;
import graph.util.Metrics;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    static class InputGraph {
        boolean directed;
        int n;
        static class E { int u,v,w; }
        List<E> edges;
        Integer source;
        String weight_model;
    }

    static InputGraph readJson(Path p) throws IOException {
        try (Reader r = Files.newBufferedReader(p)) {
            return new Gson().fromJson(r, InputGraph.class);
        }
    }

    static Graph toGraph(InputGraph ig){
        Graph g = new Graph(ig.n, ig.directed);

        for (InputGraph.E e : ig.edges) g.addEdge(e.u, e.v, e.w);
        return g;
    }

    public static void main(String[] args) throws Exception {
        Path jsonPath;
        if (args.length==0) {
            jsonPath = Paths.get("data", "large_3.json");
            System.out.println("[Info] No argument provided. Using default: " + jsonPath.toString());
            if (!Files.exists(jsonPath)) {
                System.err.println("[Error] Default file not found: " + jsonPath.toAbsolutePath());
                System.err.println("Tip: ensure Working Directory is project root or pass a path explicitly.");
                return;
            }
        } else {
            jsonPath = Paths.get(args[0]);
        }

        InputGraph ig = readJson(jsonPath);
        Graph g = toGraph(ig);

        Metrics m = new Metrics();
        TarjanSCC tarjan = new TarjanSCC(g, m);
        int[] compId = tarjan.run();
        int compCount = 0;
        for (int v=0; v<g.n; v++) compCount = Math.max(compCount, compId[v]+1);

        CondensationGraph cg = new CondensationGraph(g, compId, compCount);
        Metrics mTopo = new Metrics();
        TopoSort ts = new TopoSort(cg.dag, mTopo);
        List<Integer> order = ts.kahn();

        System.out.println("=== Strongly Connected Components ===");
        List<List<Integer>> comps = cg.compMembers;
        for (int i=0;i<comps.size();i++) {
            System.out.println("SCC #" + i + " (size=" + comps.get(i).size() + "): " + comps.get(i));
        }

        System.out.println("\n=== Condensation DAG edges (u->v) ===");
        for (int u=0; u<cg.dag.n; u++) {
            for (Graph.Edge e: cg.dag.adj().get(u)) {
                System.out.println(u + " -> " + e.v + " (w=" + e.w + ")");
            }
        }

        System.out.println("\n=== Topological Order of Components ===");
        System.out.println(order);

        System.out.println("\n=== One valid order of original tasks ===");
        List<Integer> tasksOrder = new ArrayList<>();
        for (int cid : order) {
            List<Integer> members = new ArrayList<>(comps.get(cid));
            Collections.sort(members);
            tasksOrder.addAll(members);
        }
        System.out.println(tasksOrder);

        int sComp = ig.source != null ? compId[ig.source] : 0;
        Metrics mSP = new Metrics();
        DagShortestPaths dsp = new DagShortestPaths(cg.dag, mSP);
        var sp = dsp.singleSourceShortest(sComp);

        System.out.println("\n=== Shortest distances from component " + sComp + " ===");
        System.out.println(Arrays.toString(sp.dist));

        var lp = dsp.longestPathFrom(sComp);
        long bestLen = Long.MIN_VALUE;
        int bestT = -1;
        for (int i=0;i<lp.dist.length;i++){
            if (lp.dist[i] > bestLen) { bestLen = lp.dist[i]; bestT = i; }
        }
        List<Integer> crit = lp.reconstruct(bestT);
        System.out.println("\n=== Critical path (components) ===");
        System.out.println(crit + ", length=" + bestLen);

        int target = order.get(order.size()-1);
        List<Integer> shortestPath = sp.reconstruct(target);
        System.out.println("\n=== One shortest path to last topo component ===");
        System.out.println(shortestPath + (shortestPath.isEmpty() ? " (unreachable)" : ""));
    }
}
