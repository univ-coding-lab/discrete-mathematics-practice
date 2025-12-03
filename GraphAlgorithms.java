import java.io.*;
import java.util.*;

public class GraphAlgorithms {

    public static void main(String[] args) {
        try {
            System.out.println("1. 그래프 탐방 수행 결과");
            System.out.println();
            List<Graph> graphs1 = parseInput1("input1.txt");

            for (int i = 0; i < graphs1.size(); i++) {
                Graph graph = graphs1.get(i);
                System.out.println("그래프 [" + (i + 1) + "]");
                System.out.println("----------------------------");

                DFS dfs = new DFS(graph);
                List<Integer> dfsResult = dfs.traverse(1);
                System.out.println("깊이 우선 탐색");
                System.out.println(formatPath(dfsResult));

                BFS bfs = new BFS(graph);
                List<Integer> bfsResult = bfs.traverse(1);
                System.out.println("너비 우선 탐색");
                System.out.println(formatPath(bfsResult));

                System.out.println("============================");
                System.out.println();
            }

            System.out.println("2. 최단 경로 구하기 수행 결과");
            System.out.println();
            List<Graph> graphs2 = parseInput2("input2.txt");

            for (int i = 0; i < graphs2.size(); i++) {
                Graph graph = graphs2.get(i);
                System.out.println("그래프 [" + (i + 1) + "]");
                System.out.println("----------------------------");
                System.out.println("시작점: 1");

                Dijkstra dijkstra = new Dijkstra(graph);
                dijkstra.findShortestPaths(1);

                for (int dest = 2; dest <= graph.vertices; dest++) {
                    List<Integer> path = dijkstra.getPath(dest);
                    int distance = dijkstra.getDistance(dest);

                    System.out.println("정점 [" + dest + "]: " +
                            formatPath(path) + ", 길이: " + distance);
                }

                System.out.println("=========================");
                if (i < graphs2.size() - 1) {
                    System.out.println();
                }
            }

        } catch (IOException e) {
            System.out.println("파일을 읽을 수 없습니다: " + e.getMessage());
        }
    }

    private static List<Graph> parseInput1(String filename) throws IOException {
        List<Graph> graphs = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                int n = Integer.parseInt(line);
                Graph g = new Graph(n);

                for (int i = 1; i <= n; i++) {
                    line = br.readLine().trim();
                    String[] parts = line.split("\\s+");
                    int vertex = Integer.parseInt(parts[0]);

                    for (int j = 1; j < parts.length; j++) {
                        int neighbor = Integer.parseInt(parts[j]);
                        g.addEdge(vertex, neighbor);
                    }
                }
                graphs.add(g);
            }
        }
        return graphs;
    }

    private static List<Graph> parseInput2(String filename) throws IOException {
        List<Graph> graphs = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                int n = Integer.parseInt(line);
                Graph graph = new Graph(n);

                for (int i = 1; i <= n; i++) {
                    line = br.readLine().trim();
                    String[] parts = line.split("\\s+");
                    int vertex = Integer.parseInt(parts[0]);

                    for (int j = 1; j < parts.length; j += 2) {
                        int neighbor = Integer.parseInt(parts[j]);
                        int weight = Integer.parseInt(parts[j + 1]);
                        graph.addWeightedEdge(vertex, neighbor, weight);
                    }
                }
                graphs.add(graph);
            }
        }
        return graphs;
    }

    private static String formatPath(List<Integer> path) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i));
            if (i < path.size() - 1) {
                sb.append(" – ");
            }
        }
        return sb.toString();
    }

    private static class Graph {

        int vertices;
        int[][] adjMatrix;

        public Graph(int n) {
            this.vertices = n;
            this.adjMatrix = new int[n + 1][n + 1];
        }

        public void addEdge(int u, int v) {
            adjMatrix[u][v] = 1;
        }

        public void addWeightedEdge(int u, int v, int weight) {
            adjMatrix[u][v] = weight;
        }
    }

    private static class DFS {

        private final boolean[] visited;
        private final List<Integer> result;
        private final Graph graph;

        public DFS(Graph graph) {
            this.graph = graph;
            this.visited = new boolean[graph.vertices + 1];
            this.result = new ArrayList<>();
        }

        public List<Integer> traverse(int start) {
            dfs(start);
            return result;
        }

        private void dfs(int v) {
            visited[v] = true;
            result.add(v);

            for (int i = 1; i <= graph.vertices; i++) {
                if (graph.adjMatrix[v][i] == 1 && !visited[i]) {
                    dfs(i);
                }
            }
        }
    }

    private static class BFS {

        private final boolean[] visited;
        private final List<Integer> result;
        private final Graph graph;

        public BFS(Graph graph) {
            this.graph = graph;
            this.visited = new boolean[graph.vertices + 1];
            this.result = new ArrayList<>();
        }

        public List<Integer> traverse(int start) {
            Queue<Integer> queue = new LinkedList<>();
            visited[start] = true;
            queue.offer(start);
            result.add(start);

            while (!queue.isEmpty()) {
                int v = queue.poll();

                for (int i = 1; i <= graph.vertices; i++) {
                    if (graph.adjMatrix[v][i] == 1 && !visited[i]) {
                        visited[i] = true;
                        queue.offer(i);
                        result.add(i);
                    }
                }
            }
            return result;
        }
    }

    private static class Dijkstra {

        private final Graph graph;
        private final int[] dist;
        private final int[] parent;
        private final boolean[] visited;

        public Dijkstra(Graph graph) {
            this.graph = graph;
            this.dist = new int[graph.vertices + 1];
            this.parent = new int[graph.vertices + 1];
            this.visited = new boolean[graph.vertices + 1];
        }

        public void findShortestPaths(int start) {
            Arrays.fill(dist, Integer.MAX_VALUE);
            Arrays.fill(parent, -1);

            dist[start] = 0;

            for (int count = 0; count < graph.vertices; count++) {
                int u = minDistance();
                if (u == -1) break;

                visited[u] = true;

                for (int v = 1; v <= graph.vertices; v++) {
                    if (!visited[v] && graph.adjMatrix[u][v] > 0) {
                        int newDist = dist[u] + graph.adjMatrix[u][v];
                        if (newDist < dist[v]) {
                            dist[v] = newDist;
                            parent[v] = u;
                        }
                    }
                }
            }
        }

        private int minDistance() {
            int min = Integer.MAX_VALUE;
            int minIndex = -1;

            for (int v = 1; v <= graph.vertices; v++) {
                if (!visited[v] && dist[v] < min) {
                    min = dist[v];
                    minIndex = v;
                }
            }
            return minIndex;
        }

        public List<Integer> getPath(int dest) {
            List<Integer> path = new ArrayList<>();
            if (parent[dest] == -1 && dest != 1) {
                return path;
            }

            int current = dest;
            while (current != -1) {
                path.addFirst(current);
                current = parent[current];
            }
            return path;
        }

        public int getDistance(int dest) {
            return dist[dest];
        }
    }
}
