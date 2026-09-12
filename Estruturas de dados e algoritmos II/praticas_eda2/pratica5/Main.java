import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = new StringTokenizer(br.readLine());
        
        int A = Integer.parseInt(st.nextToken());
        int B = Integer.parseInt(st.nextToken());
        int E = Integer.parseInt(st.nextToken());
        int P = Integer.parseInt(st.nextToken());
        
        List<List<Integer>> adj = new ArrayList<>();   // x -> y : x outperformed y
        List<List<Integer>> rev = new ArrayList<>();
        for (int i = 0; i < E; i++) {
            adj.add(new ArrayList<>());
            rev.add(new ArrayList<>());
        }
        
        int[] inDeg = new int[E];
        for (int i = 0; i < P; i++) {
            st = new StringTokenizer(br.readLine());
            int x = Integer.parseInt(st.nextToken());
            int y = Integer.parseInt(st.nextToken());
            adj.get(x).add(y);
            rev.get(y).add(x);
            inDeg[y]++;
        }
        
        // Ordenação topológica (Kahn)
        int[] topo = new int[E];
        Queue<Integer> q = new LinkedList<>();
        for (int i = 0; i < E; i++) {
            if (inDeg[i] == 0) q.add(i);
        }
        int idx = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            topo[idx++] = u;
            for (int v : adj.get(u)) {
                inDeg[v]--;
                if (inDeg[v] == 0) q.add(v);
            }
        }
        
        // Descendentes (nós alcançáveis a partir de x, incluindo ele mesmo)
        BitSet[] fwd = new BitSet[E];
        for (int i = 0; i < E; i++) fwd[i] = new BitSet(E);
        
        for (int i = E - 1; i >= 0; i--) {
            int u = topo[i];
            fwd[u].set(u);
            for (int v : adj.get(u)) {
                fwd[u].or(fwd[v]);
            }
        }
        
        // Tamanho dos descendentes
        int[] descSize = new int[E];
        for (int i = 0; i < E; i++) {
            descSize[i] = fwd[i].cardinality();
        }
        
        // Ancestrais (nós que devem ser promovidos se este for promovido)
        BitSet[] anc = new BitSet[E];
        for (int i = 0; i < E; i++) anc[i] = new BitSet(E);
        
        for (int i = 0; i < E; i++) {
            int u = topo[i];
            anc[u].set(u);
            for (int pre : rev.get(u)) {
                anc[u].or(anc[pre]);
            }
        }
        
        // Tamanho dos ancestrais
        int[] ancSize = new int[E];
        for (int i = 0; i < E; i++) {
            ancSize[i] = anc[i].cardinality();
        }
        
        // Cálculo dos resultados
        int certainA = 0;
        int certainB = 0;
        int never = 0;
        
        for (int x = 0; x < E; x++) {
            int maxWithoutX = E - descSize[x];
            if (maxWithoutX < A) certainA++;
            if (maxWithoutX < B) certainB++;
            if (ancSize[x] > B) never++;
        }
        
        System.out.println(certainA);
        System.out.println(certainB);
        System.out.println(never);
    }
}