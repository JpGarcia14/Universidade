import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        
        // Lê N (número de tarefas) e M (número de regras)
        StringTokenizer st = new StringTokenizer(br.readLine());
        int N = Integer.parseInt(st.nextToken());
        int M = Integer.parseInt(st.nextToken());
        
        // adj[Ti] = lista de tarefas que dependem de Ti (Ti deve vir antes delas)
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= N; i++) {
            adj.add(new ArrayList<>());
        }
        
        // indeg[T0] = quantas tarefas ainda precisam ser feitas antes de T0
        int[] indeg = new int[N + 1];
        
        // Lê as M regras
        for (int i = 0; i < M; i++) {
            st = new StringTokenizer(br.readLine());
            int T0 = Integer.parseInt(st.nextToken());  // tarefa que depende de outras
            int k = Integer.parseInt(st.nextToken());   // quantidade de dependências
            
            for (int j = 0; j < k; j++) {
                int Ti = Integer.parseInt(st.nextToken());  // Ti deve vir ANTES de T0
                adj.get(Ti).add(T0);
                indeg[T0]++;
            }
        }
        
        // Fila de prioridade (min-heap) para sempre escolher o menor número possível
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int i = 1; i <= N; i++) {
            if (indeg[i] == 0) {
                pq.add(i);
            }
        }
        
        // Lista com a ordem final
        List<Integer> order = new ArrayList<>();
        
        // Kahn's algorithm (topological sort)
        while (!pq.isEmpty()) {
            int u = pq.poll();           // pega sempre o menor número disponível
            order.add(u);
            
            // diminui o indegree das tarefas que dependiam de u
            for (int v : adj.get(u)) {
                indeg[v]--;
                if (indeg[v] == 0) {
                    pq.add(v);           // agora v pode ser feito
                }
            }
        }
        
        // Imprime a ordem (separada por espaço)
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(order.get(i));
        }
        System.out.println();
    }
}