import java.io.*;
import java.util.*;



public class Main {



    private static BufferedReader br;
    private static StringTokenizer st;

    private static String next() throws IOException {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) return null;
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    private static int nextInt() throws IOException {
        String s = next();
        if (s == null) return Integer.MIN_VALUE;
        return Integer.parseInt(s);
    }

    public static void main(String[] args) throws Exception {
        br = new BufferedReader(new InputStreamReader(System.in));

        int n = nextInt();
        if (n == Integer.MIN_VALUE) return;

        String[] values = new String[n];
        for (int i = 0; i < n; i++) values[i] = next();
        Coins coinSystem = new Coins(n, values);

        int p = nextInt();

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < p; i++) {
            int amount = nextInt();
            out.append(amount).append(": [").append(coinSystem.change(amount)).append("]\n");
        }
        System.out.print(out);
    }
}




class Coins {


    private final int[] coins;
    private int[] dp;
    private int computedUpTo;
    private static final int INF = 1_000_000_000;


    public Coins(int coins, String[] values) {
        this.coins = new int[coins];
        for (int i = 0; i < coins; i++) {
            this.coins[i] = Integer.parseInt(values[i]);
        }
        this.dp = new int[1];
        this.dp[0] = 0;
        this.computedUpTo = 0;
    }

    

    public int change(int amount) {
        if (amount <= computedUpTo) return dp[amount];

        int oldMax = computedUpTo;
        ensureCapacity(amount);
        Arrays.fill(dp, oldMax + 1, amount + 1, INF);

        for (int coin : coins) {
            int start = Math.max(coin, oldMax + 1);
            for (int a = start; a <= amount; a++) {
                int prev = dp[a - coin];
                if (prev + 1 < dp[a]) dp[a] = prev + 1;
            }
        }

        computedUpTo = amount;
        return dp[amount];
    }


    private void ensureCapacity(int amount) {
        if (amount < dp.length) return;
        int newSize = dp.length;
        while (newSize <= amount) newSize = newSize * 2;
        dp = Arrays.copyOf(dp, newSize);
    }
}
