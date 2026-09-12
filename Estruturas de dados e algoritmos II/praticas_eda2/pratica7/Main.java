import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.StringTokenizer;
import java.util.ArrayList;
import java.util.Collections;

class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line = br.readLine();
        if (line == null || line.trim().isEmpty()) return;
        
        StringTokenizer st = new StringTokenizer(line);
        int p = Integer.parseInt(st.nextToken());
        int r = Integer.parseInt(st.nextToken());

        SocialNetwork sn = new SocialNetwork(p);

        for (int i = 0; i < r; i++) {
            st = new StringTokenizer(br.readLine());
            int u = Integer.parseInt(st.nextToken());
            int v = Integer.parseInt(st.nextToken());
            int w = Integer.parseInt(st.nextToken());
            sn.addRelation(u, v, w);
        }

        System.out.println(sn.maximumBackboneWeight());
    }
}

class SocialNetwork {
 
    private static class Edge implements Comparable<Edge> {
        int u, v, weight;
        
        public Edge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }
        
        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.weight, other.weight);
        }
    }

    private int nPersons;
    private ArrayList<Edge> edges;
    private int[] parent;
    private int[] rank;
    public SocialNetwork(int nPersons) {
        this.nPersons = nPersons;
        this.edges = new ArrayList<>();
        this.parent = new int[nPersons + 1];
        this.rank = new int[nPersons + 1];
    }

    public void addRelation(int person1, int person2, int days) {
     
        edges.add(new Edge(person1, person2, -days));
    }

    private int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]); 
    }

    private boolean union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        
        if (rootI != rootJ) {
            if (rank[rootI] < rank[rootJ]) {
                parent[rootI] = rootJ;
            } else if (rank[rootI] > rank[rootJ]) {
                parent[rootJ] = rootI;
            } else {
                parent[rootJ] = rootI;
                rank[rootI]++;
            }
            return true;
        }
        return false;
    }

    public int maximumBackboneWeight() {

        for (int i = 1; i <= nPersons; i++) {
            parent[i] = i;
            rank[i] = 0;
        }

        Collections.sort(edges);

        int minimumNegativeWeight = 0;
        int edgesAdded = 0;
        for (Edge edge : edges) {
            if (union(edge.u, edge.v)) {
                minimumNegativeWeight += edge.weight;
                edgesAdded++;
    
                if (edgesAdded == nPersons - 1) {
                    break;
                }
            }
        }

        return -minimumNegativeWeight;
    }
}