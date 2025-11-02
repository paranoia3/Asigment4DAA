package graph.util;

public class Metrics {
    public long timeNs = 0L;
    public long dfsVisits = 0L;
    public long dfsEdges = 0L;
    public long queuePushes = 0L;
    public long queuePops = 0L;
    public long relaxations = 0L;

    public void reset() {
        timeNs = dfsVisits = dfsEdges = queuePushes = queuePops = relaxations = 0L;
    }
}
