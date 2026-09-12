import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.StringTokenizer;



public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));


        
        int c = Integer.parseInt(br.readLine());   

        int max = Integer.MIN_VALUE;
        

        for (int i = 0; i < c; i++) {                                                   //loop pra processar cada crianca
            StringTokenizer st = new StringTokenizer(br.readLine());
            int s = Integer.parseInt(st.nextToken());
            
        for (int j = 0; j < s; j++) {                                                   
                int num = Integer.parseInt(st.nextToken());
                max = Math.max(max, num);
            }
        }
        


        System.out.println(max);
        br.close();
    }
}
