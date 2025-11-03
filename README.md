# Assignment 4 Results: Smart Scheduling Graph Analysis

## Data Summary
- **Weight model**: Edge weights used for DAG shortest paths
- **Datasets**:
    - Small: 6–10 nodes
    - Medium: 10–20 nodes
    - Large: 20–50 nodes

## Results

| Dataset   | Vertices | Edges | Source | Adjacency(ms) | SCC(ms) | DFS calls | Edges visited | Condensation(ms) | Topo(ms) | Pops | Pushes | Shortest Paths(ms) | Relaxations |
|-----------|---------|-------|--------|---------------|---------|-----------|---------------|-----------------|----------|------|--------|------------------|------------|
| small1    | 7       | 8     | 2      | 0.470         | 7.729   | 7         | 8             | 6.274           | 0.704    | 3    | 3      | 0.789            | 2          |
| small2    | 6       | 6     | 0      | 0.470         | 6.321   | 6         | 6             | 5.899           | 0.844    | 6    | 6      | 1.007            | 6          |
| small3    | 9       | 9     | 0      | 0.611         | 7.110   | 9         | 9             | 5.768           | 0.659    | 7    | 7      | 0.778            | 6          |
| medium1   | 12      | 13    | 0      | 0.478         | 7.635   | 12        | 13            | 3.974           | 0.905    | 12   | 12     | 0.923            | 0          |
| medium2   | 15      | 15    | 0      | 0.512         | 6.517   | 15        | 15            | 3.347           | 0.554    | 15   | 15     | 0.784            | 0          |
| medium3   | 18      | 17    | 0      | 0.947         | 8.153   | 18        | 17            | 3.213           | 0.794    | 18   | 18     | 0.819            | 0          |
| large1    | 25      | 34    | 0      | 0.594         | 6.817   | 25        | 34            | 3.473           | 0.528    | 1    | 1      | 0.726            | 0          |
| large2    | 30      | 32    | 0      | 0.461         | 5.990   | 30        | 32            | 7.353           | 0.842    | 16   | 16     | 0.866            | 15         |
| large3    | 40      | 25    | 0      | 0.598         | 6.739   | 40        | 25            | 5.669           | 0.717    | 40   | 40     | 0.851            | 6          |

## Analysis
- **SCC**: DFS dominates runtime for dense graphs. More vertices → proportionally more DFS calls and edges visited.
- **Topological sort (Kahn)**: Very fast, negligible time even for largest graphs. Bottleneck mainly in graphs with many SCCs.
- **Shortest Paths (DAG-SP)**: Runtime scales with number of relaxations. Sparse DAGs yield 0 relaxations, dense graphs slightly more.

**Effect of structure**:
- Graph density increases SCC and condensation time.
- Multiple SCCs slow down condensation and DFS traversal.
- Sparse DAGs have minimal shortest-path relaxations.

## Conclusions & Recommendations
- **Use TarjanSCC** when detecting cycles or preparing for DAG analysis; effective for small to medium graphs.
- **Use KahnTopologicalSort** for DAG ordering; always fast, independent of density.
- **Use DAG shortest paths** for critical path computation or scheduling tasks.
- **Recommendation**: For scheduling with mostly DAGs, focus on SCC preprocessing if cycles may exist; otherwise, topological sort + shortest paths is sufficient.  
