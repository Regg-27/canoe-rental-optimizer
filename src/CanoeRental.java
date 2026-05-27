import java.io.*;
import java.util.*;

public class CanoeRental {

    private static final int VERY_LARGE = Integer.MAX_VALUE / 4;

    private int postCount;           // number of posts (n)
    private int[][] directFare;      // directFare[i][j] = cost renting at i dropping at j (i < j)
    private int[][] bestCost;        // bestCost[i][j] = minimal cost to travel from i to j
    private int[][] firstHop;        // firstHop[i][j] = the first drop point k (i < k <= j) on optimal path

    public CanoeRental() { }

    // Read the triangular cost matrix from a file
    public void loadCostsFromFile(String filename) throws IOException {
        try (Scanner scanner = new Scanner(new File(filename))) {
            scanner.useLocale(Locale.US);

            // Skip non-numeric leading text, find first integer -> n
            while (scanner.hasNext() && !scanner.hasNextInt()) scanner.next();
            if (!scanner.hasNextInt()) throw new IOException("Missing integer n in input file.");
            postCount = scanner.nextInt();

            if (postCount < 2) throw new IOException("Expect n >= 2.");

            directFare = new int[postCount][postCount];
            for (int i = 0; i < postCount; i++) {
                Arrays.fill(directFare[i], VERY_LARGE);
            }

            // For rows i = 0..n-2 read (n-1-i) integers
            for (int i = 0; i <= postCount - 2; i++) {
                for (int j = i + 1; j <= postCount - 1; j++) {
                    // skip non-numeric tokens if any stray text is present
                    while (scanner.hasNext() && !scanner.hasNextInt()) scanner.next();
                    if (!scanner.hasNextInt()) {
                        throw new IOException("File ended early reading costs for row " + i + ".");
                    }
                    int cost = scanner.nextInt();
                    if (cost <= 0) throw new IOException("Costs must be positive. Found: " + cost);
                    directFare[i][j] = cost;
                }
            }
        }
    }

    public void solveDP() {
        bestCost = new int[postCount][postCount];
        firstHop = new int[postCount][postCount];

        // initialize
        for (int i = 0; i < postCount; i++) {
            Arrays.fill(bestCost[i], VERY_LARGE);
            Arrays.fill(firstHop[i], -1);
            bestCost[i][i] = 0; // not really used, but convenient
        }

        // len = distance between i and j
        for (int len = 1; len <= postCount - 1; len++) {
            for (int i = 0; i + len < postCount; i++) {
                int j = i + len;
                int currentBest = VERY_LARGE;
                int bestK = -1;

                for (int k = i + 1; k <= j; k++) {
                    int fare = directFare[i][k];
                    if (fare >= VERY_LARGE) continue; // not available
                    int rest = bestCost[k][j];
                    int candidate = fare + rest;
                    if (candidate < currentBest) {
                        currentBest = candidate;
                        bestK = k;
                    }
                }

                bestCost[i][j] = currentBest;
                firstHop[i][j] = bestK;
            }
        }
    }

    public List<int[]> reconstructPlan(int start, int end) {
        List<int[]> plan = new ArrayList<>();
        if (start < 0 || end >= postCount || start >= end) return plan;
        if (bestCost[start][end] >= VERY_LARGE) return plan;

        int at = start;
        while (at < end) {
            int k = firstHop[at][end];
            if (k == -1) break;
            plan.add(new int[] { at, k });
            at = k;
        }
        return plan;
    }


    public void prettyPrintResults() {
        System.out.println("=== Minimal cost matrix (rows = start i, cols = end j) ===");
        // header
        System.out.printf("    ");
        for (int j = 0; j < postCount; j++) System.out.printf("%8d", j);
        System.out.println();
        System.out.println("    " + "-".repeat(8 * postCount));
        for (int i = 0; i < postCount; i++) {
            System.out.printf("%3d|", i);
            for (int j = 0; j < postCount; j++) {
                if (i >= j) System.out.printf("%8s", "-");
                else {
                    int v = bestCost[i][j];
                    System.out.printf("%8d", v >= VERY_LARGE ? -1 : v);
                }
            }
            System.out.println();
        }

        System.out.println();
        int s = 0, t = postCount - 1;
        if (bestCost[s][t] >= VERY_LARGE) {
            System.out.println("No feasible route found from 0 to " + t + ".");
            return;
        }
        System.out.println("Best total cost from 0 to " + t + " = " + bestCost[s][t]);
        System.out.println("Rental plan (rent -> drop : direct cost):");
        List<int[]> plan = reconstructPlan(s, t);
        for (int[] p : plan) {
            System.out.printf("  %d -> %d : cost %d%n", p[0], p[1], directFare[p[0]][p[1]]);
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java CanoeRental <inputFile>");
            System.exit(1);
        }

        String inFile = args[0];
        CanoeRental solver = new CanoeRental();
        try {
            solver.loadCostsFromFile(inFile);
        } catch (IOException ex) {
            System.err.println("Error reading input: " + ex.getMessage());
            System.exit(2);
        }

        solver.solveDP();
        solver.prettyPrintResults();
    }
}

