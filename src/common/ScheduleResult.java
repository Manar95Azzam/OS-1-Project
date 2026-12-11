package common;

import java.util.*;

public class ScheduleResult {
    public final String algorithm;
    public final List<GanttBlock> gantt = new ArrayList<>();
    public final List<ProcessInfo> processes = new ArrayList<>(); // finished copies

    public ScheduleResult(String algorithm) { this.algorithm = algorithm; }

    // Adds a Gantt block; joins it to the previous block if same process and back-to-back.
    public void addBlock(String pid, int start, int end) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            if (last.pid.equals(pid) && last.end == start) { last.end = end; return; }
        }
        gantt.add(new GanttBlock(pid, start, end));
    }

    public double avgTurnaround() {
        return processes.stream().mapToInt(ProcessInfo::turnaround).average().orElse(0);
    }

    public double avgWaiting() {
        return processes.stream().mapToInt(ProcessInfo::waiting).average().orElse(0);
    }

    // Simple console output so each member can test alone.
    public void print() {
        System.out.println("== " + algorithm + " ==");
        StringBuilder bar = new StringBuilder("|"), times = new StringBuilder();
        for (GanttBlock b : gantt) {
            bar.append(String.format(" %-5s|", b.pid));
            times.append(String.format("%-7d", b.start));
        }
        if (!gantt.isEmpty()) times.append(gantt.get(gantt.size() - 1).end);
        System.out.println(bar);
        System.out.println(times);
        System.out.printf("%-6s%-5s%-5s%-5s%-5s%-5s%n", "PID", "AT", "BT", "CT", "TAT", "WT");
        processes.sort(Comparator.comparing(p -> p.pid));
        for (ProcessInfo p : processes)
            System.out.printf("%-6s%-5d%-5d%-5d%-5d%-5d%n", p.pid, p.arrival, p.burst,
                    p.completion, p.turnaround(), p.waiting());
        System.out.printf("Avg TAT = %.2f   Avg WT = %.2f%n", avgTurnaround(), avgWaiting());
    }
}
