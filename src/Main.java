import common.*;
import scheduling.*;
import banker.BankerApp;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.println("===== OS-1 Project =====");
            System.out.println("1. CPU Scheduling");
            System.out.println("2. Banker's Algorithm");
            System.out.println("0. Exit");
            int choice = readInt(sc, "Choose: ", 0);

            if (choice == 1) cpuScheduling(sc);
            else if (choice == 2) BankerApp.run(sc);
            else if (choice == 0) break;
            else System.out.println("Invalid choice.");
        }
        System.out.println("Goodbye!");
    }

    static void cpuScheduling(Scanner sc) {
        List<ProcessInfo> processes = readProcesses(sc);
        int quantum = readInt(sc, "Time quantum for Round Robin: ", 1);

        while (true) {
            System.out.println();
            System.out.println("--- Choose Algorithm ---");
            System.out.println("1. FCFS");
            System.out.println("2. SJF");
            System.out.println("3. Priority (Non-Preemptive)");
            System.out.println("4. SRTF");
            System.out.println("5. Priority (Preemptive)");
            System.out.println("6. Round Robin");
            System.out.println("7. Run all 6");
            System.out.println("0. Back to main menu");
            int choice = readInt(sc, "Choose: ", 0);

            if (choice == 0) return;
            if (choice == 7) {
                runAll(processes, quantum);
            } else if (choice <= 6) {
                getScheduler(choice, quantum).schedule(processes).print();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    static Scheduler getScheduler(int choice, int quantum) {
        switch (choice) {
            case 1: return new FCFS();
            case 2: return new SJF();
            case 3: return new PriorityNP();
            case 4: return new SRTF();
            case 5: return new PriorityP();
            default: return new RoundRobin(quantum);
        }
    }

    static void runAll(List<ProcessInfo> processes, int quantum) {
        List<ScheduleResult> results = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            ScheduleResult r = getScheduler(i, quantum).schedule(processes);
            r.print();
            System.out.println();
            results.add(r);
        }

        System.out.println("===== Comparison =====");
        System.out.printf("%-28s%-10s%-10s%n", "Algorithm", "Avg TAT", "Avg WT");
        for (ScheduleResult r : results) {
            System.out.printf("%-28s%-10.2f%-10.2f%n", r.algorithm, r.avgTurnaround(), r.avgWaiting());
        }
    }

    static List<ProcessInfo> readProcesses(Scanner sc) {
        int n = readInt(sc, "Number of processes: ", 1);
        List<ProcessInfo> list = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            System.out.println("Process " + i + ":");
            String pid = readId(sc, list);
            int arrival = readInt(sc, "  Arrival time: ", 0);
            int burst = readInt(sc, "  Burst time: ", 1);
            int priority = readInt(sc, "  Priority (lower = higher): ", 0);
            list.add(new ProcessInfo(pid, arrival, burst, priority));
        }
        return list;
    }

    static String readId(Scanner sc, List<ProcessInfo> list) {
        while (true) {
            System.out.print("  Process ID: ");
            String pid = sc.next();
            boolean used = false;
            for (ProcessInfo p : list) {
                if (p.pid.equals(pid)) used = true;
            }
            if (!used) return pid;
            System.out.println("  This ID is already used, try another one.");
        }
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
