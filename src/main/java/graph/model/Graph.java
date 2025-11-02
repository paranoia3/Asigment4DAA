package graph.model;

import java.util.*;

public class Graph {
    public final int n;
    public final boolean directed;
    private final List<List<Edge>> adj;
    private final List<List<Edge>> radj;

    public static class Edge {
        public final int u, v;
        public final int w;
        public Edge(int u, int v, int w) { this.u=u; this.v=v; this.w=w; }
    }

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.adj = new ArrayList<>(n);
        this.radj = new ArrayList<>(n);
        for (int i=0;i<n;i++){ adj.add(new ArrayList<>()); radj.add(new ArrayList<>()); }
    }

    public void addEdge(int u, int v, int w) {
        adj.get(u).add(new Edge(u,v,w));
        radj.get(v).add(new Edge(v,u,w));
        if (!directed) {
            adj.get(v).add(new Edge(v,u,w));
            radj.get(u).add(new Edge(u,v,w));
        }
    }

    public List<List<Edge>> adj() { return adj; }
    public List<List<Edge>> radj() { return radj; }

    public List<int[]> edgesAsIntTriples(){
        List<int[]> res = new ArrayList<>();
        for (int u=0; u<n; u++){
            for (Edge e: adj.get(u)) {
                res.add(new int[]{e.u, e.v, e.w});
            }
        }
        return res;
    }
}
