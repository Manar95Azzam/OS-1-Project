package banker;

import java.util.*;

public class BankerApp {

    public static void run(Scanner sc) {
        System.out.println();
        System.out.println("===== Banker's Algorithm =====");
        int n = readInt(sc, "Number of processes: ", 1);
        int m = readInt(sc, "Number of resource types: ", 1);

        int[][] allocation = new int[n][m];
        int[][] max = new int[n][m];
        int[] available = new int[m];

        System.out.println("Enter the Allocation matrix (" + m + " values for each process):");
        for (int i = 0; i < n; i++) {
            System.out.print("  P" + i + ": ");
            for (int j = 0; j < m; j++) allocation[i][j] = readInt(sc, "", 0);
        }

        System.out.println("Enter the Maximum matrix (" + m + " values for each process):");
        for (int i = 0; i < n; i++) {
            System.out.print("  P" + i + ": ");
            for (int j = 0; j < m; j++) max[i][j] = readInt(sc, "", allocation[i][j]);
        }

        System.out.print("Enter the Available vector (" + m + " values): ");
        for (int j = 0; j < m; j++) available[j] = readInt(sc, "", 0);

        Banker banker = new Banker(allocation, max, available);
        printState(banker);
        printSafety(banker);

        while (true) {
            System.out.println();
            System.out.println("--- Banker's Menu ---");
            System.out.println("1. Check safe state");
            System.out.println("2. Make a resource request");
            System.out.println("3. Show current state");
            System.out.println("0. Back to main menu");
            int choice = readInt(sc, "Choose: ", 0);

            if (choice == 1) printSafety(banker);
            else if (choice == 2) makeRequest(sc, banker, n, m);
            else if (choice == 3) printState(banker);
            else if (choice == 0) return;
            else System.out.println("Invalid choice.");
        }
    }

    static void makeRequest(Scanner sc, Banker banker, int n, int m) {
        int p = readInt(sc, "Process number (0 to " + (n - 1) + "): ", 0);
        while (p >= n) {
            System.out.println("Process number must be between 0 and " + (n - 1) + ".");
            p = readInt(sc, "Process number (0 to " + (n - 1) + "): ", 0);
        }

        int[] req = new int[m];
        System.out.print("Request for P" + p + " (" + m + " values): ");
        for (int j = 0; j < m; j++) req[j] = readInt(sc, "", 0);

        String result = banker.request(p, req);
        System.out.println("Result: " + result);

        if (result.equals("GRANTED")) {
            printState(banker);
            printSafety(banker);
        } else if (result.equals("DENIED: unsafe")) {
            System.out.println("Granting it would make the system unsafe, so the old state was restored.");
        }
    }

    static void printState(Banker banker) {
        printMatrix("Allocation", banker.getAllocation());
        printMatrix("Maximum", banker.getMax());
        printMatrix("Need (Maximum - Allocation)", banker.getNeed());

        System.out.print("Available: ");
        for (int x : banker.getAvailable()) System.out.print(x + " ");
        System.out.println();
    }

    static void printMatrix(String title, int[][] a) {
        System.out.println(title + ":");
        System.out.print("      ");
        for (int j = 0; j < a[0].length; j++) System.out.printf("%-4s", "R" + j);
        System.out.println();
        for (int i = 0; i < a.length; i++) {
            System.out.printf("  %-4s", "P" + i);
            for (int j = 0; j < a[i].length; j++) System.out.printf("%-4d", a[i][j]);
            System.out.println();
        }
    }

    static void printSafety(Banker banker) {
        List<Integer> sequence = banker.safeSequence();
        if (sequence == null) {
            System.out.println("The system is NOT in a safe state (UNSAFE).");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (int i : sequence) {
            if (sb.length() > 0) sb.append(" -> ");
            sb.append("P").append(i);
        }
        System.out.println("The system is in a SAFE state.");
        System.out.println("Safe sequence: " + sb);
    }

    static int readInt(Scanner sc, String message, int min) {
        while (true) {
            System.out.print(message);
            if (!sc.hasNextInt()) {
                sc.next();
                System.out.println("Please enter a whole number.");
                continue;
            }
            int value = sc.nextInt();
            if (value >= min) return value;
            System.out.println("Value must be at least " + min + ".");
        }
    }
}
