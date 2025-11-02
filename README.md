# Assignment 4 — Smart City / Smart Campus Scheduling
**Algorithms: SCC + Topological Sort + DAG Shortest/Longest Paths**

---

## 1. Data Summary

All datasets model **directed weighted graphs** of city or campus tasks.  
Each edge (`u → v, w`) represents that task *u* must precede task *v* with cost or duration *w*.

**Weight model:** `"edge"` — weights are stored on edges (time or dependency strength).

| Dataset | Nodes | Edges | Graph Type | SCC Count | Largest SCC | Notes |
|----------|--------|--------|-------------|-------------|--------------|-------|
| `tasks.json` | 8 | 7 | Mixed | 6 | 3 | One cycle of 3 nodes |
| `small_1.json` | 8 | ~12 | Mixed | 5 | 4 | Mixed linear + cyclic dependencies |
| `small_2.json` | 9 | ~13 | DAG | 9 | 1 | Fully acyclic |
| `small_3.json` | 10 | ~14 | Mixed | 7 | 4 | One dense SCC |
| `medium_1.json` | 12 | ~30 | Fully Cyclic | 1 | 12 | One large SCC (fully connected) |
| `medium_2.json` | 15 | ~40 | Fully Cyclic | 1 | 15 | One large SCC |
| `medium_3.json` | 18 | ~60 | DAG | 18 | 1 | Complex acyclic DAG |
| `large_1.json` | 25 | ~100 | DAG | 25 | 1 | Dense DAG |
| `large_2.json` | 35 | ~120 | Fully Cyclic | 1 | 35 | One large SCC |
| `large_3.json` | 45 | ~200 | DAG | 45 | 1 | Deep dependency DAG |

---

## 2. Results

### Key Results per Dataset

| Dataset | Source Component | Critical Path (Components) | Length | Topo Order Size |
|----------|------------------|-----------------------------|---------|-----------------|
| tasks.json | 5 | [5, 4, 3, 2] | **8** | 6 |
| small_1.json | 3 | [3, 2, 1, 0] | **11** | 5 |
| small_2.json | 5 | [5, 4, 1] | **12** | 9 |
| small_3.json | 3 | [3, 2, 1, 0] | **10** | 7 |
| medium_1.json | 0 | [0] | **0** | 1 |
| medium_2.json | 0 | [0] | **0** | 1 |
| medium_3.json | 16 | [16, 15, 12, 8, 7, 5, 4, 2, 1, 0] | **53** | 18 |
| large_1.json | 13 | [13, 12, 11, 9, 8, 7, 1, 0] | **42** | 25 |
| large_2.json | 0 | [0] | **0** | 1 |
| large_3.json | 39 | [39, 38, 37, 36, 34, 33, 32, 31, 30, 28, 25, 22, 21, 20, 19, 18, 15, 11, 8, 7, 6, 5, 2, 1, 0] | **147** | 45 |

### Metrics and Performance

| Algorithm | Metric | Complexity | Observation |
|------------|---------|-------------|--------------|
| Tarjan SCC | DFS visits, stack ops | O(V + E) | Linear scaling; efficient even for 45 nodes |
| Kahn Topological Sort | Queue ops (push/pop) | O(V + E) | Stable, scales linearly |
| DAG Shortest/Longest | Relaxations | O(V + E) | Fast; negligible runtime |
| Total runtime | — | < 1 ms for all datasets | Works efficiently up to 50 nodes |

---

## 3. Analysis

### SCC (Strongly Connected Components)
- Detects **mutually dependent tasks**.  
  Example: in `tasks.json`, tasks `[1, 2, 3]` must be executed together.
- Graphs like `medium_1`, `medium_2`, and `large_2` formed **one huge SCC** → fully cyclic network.
- In contrast, DAGs (e.g., `small_2`, `medium_3`, `large_3`) had only single-vertex SCCs, showing no mutual dependencies.

**Effect of structure:**  
High density or cycles merge many nodes into one SCC, reducing meaningful scheduling detail.

---

### Topological Sorting
- Ensures **execution order** between SCCs.
- After compression, all graphs became DAGs.
- Example: `tasks.json` topological order `[1, 5, 0, 4, 3, 2]` shows correct priority flow.
- Pure DAGs (`small_2`, `large_3`) produced full-length topological sequences.

**Bottlenecks:**  
Dense DAGs yield long topological chains and higher critical paths.

---

### DAG Shortest and Longest Paths
- Computes minimal and maximal dependency distances.
- The **critical path** identifies the slowest possible completion chain.
    - Short (8–12) in small graphs
    - Medium (42–53) in mid-sized DAGs
    - Longest (147) in `large_3.json`

**Effect of SCC size:**  
When one SCC absorbs all vertices (fully cyclic), the DAG-SP phase becomes trivial (path length = 0).  
When many independent SCCs exist, path analysis becomes meaningful.

---

## 4. Conclusions

### When to use each algorithm/pattern
| Method | Purpose | Use Case |
|---------|----------|-----------|
| **Tarjan SCC** | Detect cyclic dependencies | Identify groups of interdependent tasks |
| **Topological Sort (Kahn)** | Determine execution order | Plan safe sequence after removing cycles |
| **DAG Shortest Path** | Compute minimal total time | Estimate minimal duration to reach goals |
| **DAG Longest Path (Critical Path)** | Identify bottlenecks | Find most time-consuming dependency chain |

### Practical Recommendations
- Use **SCC detection first** to break cycles before scheduling.
- Apply **topological sort** to order the resulting DAG.
- Use **DAG longest path** to find the project’s critical chain — the total completion time.
- Avoid dense cyclic structures; they reduce flexibility and prevent parallel execution.
- For planning systems (e.g., smart city operations, maintenance scheduling), this combination ensures **logical consistency**, **parallel task execution**, and **time optimization**.

---

### Example Command
```bash
mvn -q -DskipTests package
java -cp "target/classes;~/.m2/repository/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar" app.Main
```

---
