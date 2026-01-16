import java.util.*;

public class ProcessControlBlock {
    private static int idCounter = 1;
    public int pid;
    public String owner;
    public int priority;
    public int memory;
    public int parentPid;
    public List<Integer> childPids = new ArrayList<>();
    public int memoryAddress;
    public String[] registers = new String[4];
    public String processor;
    public String ioState;
    public String state;

    public ProcessControlBlock(String owner, int priority, int memory, Integer parentPid) {
        this.pid = idCounter++;
        this.owner = owner;
        this.priority = priority;
        this.memory = memory;
        this.parentPid = (parentPid != null) ? parentPid : 0;
        this.memoryAddress = new Random().nextInt(9000) + 1000;
        this.processor = "CPU-0";
        this.ioState = "Idle";
        this.state = "Ready";
        for (int i = 0; i < registers.length; i++) {
            registers[i] = "R" + i + "=0";
        }
    }

    @Override
    public String toString() {
        return "PID: " + pid +
                ", Owner: " + owner +
                ", Priority: " + priority +
                ", State: " + state +
                ", Memory: " + memory + "MB" +
                ", Parent PID: " + parentPid +
                ", Memory Addr: " + memoryAddress +
                ", CPU: " + processor +
                ", I/O: " + ioState;
    }
}
