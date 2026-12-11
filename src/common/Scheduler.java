package common;

import java.util.List;

public interface Scheduler {
    String name();

    // Must NOT change the input list: work on p.copy() of each process.
    ScheduleResult schedule(List<ProcessInfo> input);
}
