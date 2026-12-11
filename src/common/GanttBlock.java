package common;

public class GanttBlock {
    public final String pid;   // "IDLE" when the CPU is idle
    public final int start;
    public int end;

    public GanttBlock(String pid, int start, int end) {
        this.pid = pid; this.start = start; this.end = end;
    }
}
