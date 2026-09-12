import java.util.*;
import java.io.*;

class Boom {
    int size; 
    int day;  

    public Boom(int size, int day) {
        this.size = size;
        this.day = day;
    }
}

class Organisation {
    private List<List<Integer>> friends;

    public Organisation(int employees) {
        friends = new ArrayList<>();
        for (int i = 0; i < employees; i++) {
            friends.add(new ArrayList<>());
        }
    }

    public void addFriend(int employee, int friend) {
        friends.get(employee).add(friend);
    }

    public Boom firstMaxBoom(int source) {
        int E = friends.size();
        boolean[] visited = new boolean[E];
        visited[source] = true;

        Queue<Integer> queue = new LinkedList<>();
        queue.add(source);

        int maxSize = 0, firstDay = 0, day = 0;

        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            day++;
            int boom = 0;

            for (int i = 0; i < levelSize; i++) {
                int current = queue.poll();
                for (int neighbor : friends.get(current)) {
                    if (!visited[neighbor]) {
                        visited[neighbor] = true;
                        queue.add(neighbor);
                        boom++;
                    }
                }
            }

            if (boom > maxSize) {
                maxSize = boom;
                firstDay = day;
            }
        }

        return new Boom(maxSize, firstDay);
    }
}

class Main {
    static String nextLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) return line;
        }
        return null;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();

        int E = Integer.parseInt(nextLine(br));
        Organisation org = new Organisation(E);

        for (int i = 0; i < E; i++) {
            StringTokenizer st = new StringTokenizer(nextLine(br));
            int n = Integer.parseInt(st.nextToken());
            for (int j = 0; j < n; j++) {
                org.addFriend(i, Integer.parseInt(st.nextToken()));
            }
        }

        int T = Integer.parseInt(nextLine(br));

        for (int t = 0; t < T; t++) {
            int source = Integer.parseInt(nextLine(br));
            Boom boom = org.firstMaxBoom(source);

            if (boom.size == 0) {
                sb.append("0\n");
            } else {
                sb.append(boom.size).append(" ").append(boom.day).append("\n");
            }
        }

        System.out.print(sb);
    }
}
