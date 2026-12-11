package common;

public class ProcessInfo {
    public final String pid;
    public final int arrival, burst, priority; // lower number = higher priority
    public int remaining;                      // used by preemptive algorithms
    public int completion;                     // set by the algorithm

    public ProcessInfo(String pid, int arrival, int burst, int priority) {
        this.pid = pid; this.arrival = arrival; this.burst = burst;
        this.priority = priority; this.remaining = burst;
    }

    public ProcessInfo copy() { return new ProcessInfo(pid, arrival, burst, priority); }
    public int turnaround() { return completion - arrival; }
    public int waiting()    { return turnaround() - burst; }
}
