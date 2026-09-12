import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

	private static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
	private static StringTokenizer st;

	private static String next() throws IOException {
		while (st == null || !st.hasMoreTokens()) {
			String line = br.readLine();
			if (line == null) {
				return null;
			}
			st = new StringTokenizer(line);
		}
		return st.nextToken();
	}

	private static int nextInt() throws IOException {
		return Integer.parseInt(next());
	}

	public static void main(String[] args) throws Exception {
		int cases = nextInt();
		StringBuilder out = new StringBuilder();

		for (int t = 0; t < cases; t++) {
			int r = nextInt();

			int sx = nextInt();
			int sy = nextInt();
			int ex = nextInt();
			int ey = nextInt();

			boolean[][] blockedNorth = new boolean[r + 1][r + 1];
			boolean[][] blockedEast = new boolean[r + 1][r + 1];

			int b = nextInt();
			for (int i = 0; i < b; i++) {
				int px = nextInt();
				int py = nextInt();
				char dir = next().charAt(0);

				if (dir == 'N' && py < r) {
					blockedNorth[px][py] = true;
				} else if (dir == 'S' && py > 1) {
					blockedNorth[px][py - 1] = true;
				} else if (dir == 'E' && px < r) {
					blockedEast[px][py] = true;
				} else if (dir == 'W' && px > 1) {
					blockedEast[px - 1][py] = true;
				}
			}

			long[][] dp = new long[r + 1][r + 1];
			dp[sx][sy] = 1;

			for (int y = sy; y <= ey; y++) {
				for (int x = sx; x <= ex; x++) {
					if (x == sx && y == sy) {
						continue;
					}

					long ways = 0;

					if (x > sx && !blockedEast[x - 1][y]) {
						ways += dp[x - 1][y];
					}

					if (y > sy && !blockedNorth[x][y - 1]) {
						ways += dp[x][y - 1];
					}

					dp[x][y] = ways;
				}
			}

			out.append(dp[ex][ey]).append('\n');
		}

		System.out.print(out);
	}
}
