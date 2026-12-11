package banker;

import java.util.*;

public class Banker {
    int n, m;
    int[][] allocation, max, need;
    int[] available;

    public Banker(int[][] allocation, int[][] max, int[] available) {
        n = allocation.length;
        m = available.length;
        this.allocation = new int[n][m];
        this.max = new int[n][m];
        this.need = new int[n][m];
        this.available = available.clone();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                this.allocation[i][j] = allocation[i][j];
                this.max[i][j] = max[i][j];
                need[i][j] = max[i][j] - allocation[i][j];
            }
        }
    }

    public int[][] getAllocation() { return allocation; }
    public int[][] getMax() { return max; }
    public int[][] getNeed() { return need; }
    public int[] getAvailable() { return available; }

    public List<Integer> safeSequence() {
        int[] work = available.clone();
        boolean[] finish = new boolean[n];
        List<Integer> sequence = new ArrayList<>();

        boolean found = true;
        while (found) {
            found = false;
            for (int i = 0; i < n; i++) {
                if (!finish[i] && lessOrEqual(need[i], work)) {
                    for (int j = 0; j < m; j++) work[j] += allocation[i][j];
                    finish[i] = true;
                    sequence.add(i);
                    found = true;
                }
            }
        }

        if (sequence.size() < n) return null;
        return sequence;
    }

    public String request(int p, int[] req) {
        if (!lessOrEqual(req, need[p])) return "ERROR: exceeds need";
        if (!lessOrEqual(req, available)) return "WAIT: not available";

        for (int j = 0; j < m; j++) {
            available[j] -= req[j];
            allocation[p][j] += req[j];
            need[p][j] -= req[j];
        }

        if (safeSequence() != null) return "GRANTED";

        for (int j = 0; j < m; j++) {
            available[j] += req[j];
            allocation[p][j] -= req[j];
            need[p][j] += req[j];
        }
        return "DENIED: unsafe";
    }

    private boolean lessOrEqual(int[] a, int[] b) {
        for (int j = 0; j < m; j++) {
            if (a[j] > b[j]) return false;
        }
        return true;
    }
}
