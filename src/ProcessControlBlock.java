import java.util.ArrayList;
import java.util.List;

public class ProcessControlBlock {

    // Static counter for generating unique PIDs
    private static int pidCounter = 1000;

    // PCB Attributes as per Phase 1 requirements
    private int processId;                      // Unique identification of the process
    private String state;                        // Current state of the process
    private String owner;                        // Owner of the process
    private int priority;                        // Process's priority
    private Integer parentPid;                   // Pointer to the process parent
    private List<Integer> childPids;             // Pointers to process's child processes
    private int memoryRequirement;               // Memory requirements (in KB)
    private String allocatedMemoryPointer;       // Pointer to allocated memory
    private CPURegisters registerSaveArea;       // The register save area – CPU register
    private String processorAssigned;            // The processor it is running on
    private String ioStateInfo;                  // I/O state information

    // Constructor
    public ProcessControlBlock(String owner, int priority, int memoryRequirement, Integer parentPid) {
        this.processId = generatePID();
        this.owner = owner;
        this.priority = priority;
        this.memoryRequirement = memoryRequirement;
        this.parentPid = parentPid;

        // Initialize default values
        this.state = "NEW";
        this.childPids = new ArrayList<>();
        this.allocatedMemoryPointer = "0x0000";
        this.registerSaveArea = new CPURegisters();
        this.processorAssigned = "CPU-0";
        this.ioStateInfo = "IDLE";
    }

    // Generate unique PID
    private synchronized static int generatePID() {
        return pidCounter++;
    }

    // Getters and Setters
    public int getProcessId() {
        return processId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public Integer getParentPid() {
        return parentPid;
    }

    public void setParentPid(Integer parentPid) {
        this.parentPid = parentPid;
    }

    public List<Integer> getChildPids() {
        return childPids;
    }

    public void addChildPid(int childPid) {
        this.childPids.add(childPid);
    }

    public int getMemoryRequirement() {
        return memoryRequirement;
    }

    public void setMemoryRequirement(int memoryRequirement) {
        this.memoryRequirement = memoryRequirement;
    }

    public String getAllocatedMemoryPointer() {
        return allocatedMemoryPointer;
    }

    public void setAllocatedMemoryPointer(String allocatedMemoryPointer) {
        this.allocatedMemoryPointer = allocatedMemoryPointer;
    }

    public CPURegisters getRegisterSaveArea() {
        return registerSaveArea;
    }

    public String getProcessorAssigned() {
        return processorAssigned;
    }

    public void setProcessorAssigned(String processorAssigned) {
        this.processorAssigned = processorAssigned;
    }

    public String getIoStateInfo() {
        return ioStateInfo;
    }

    public void setIoStateInfo(String ioStateInfo) {
        this.ioStateInfo = ioStateInfo;
    }

    @Override
    public String toString() {
        return String.format("PID: %d | Owner: %s | State: %s | Priority: %d",
                processId, owner, state, priority);
    }

    public String getDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════\n");
        sb.append("           PROCESS CONTROL BLOCK\n");
        sb.append("═══════════════════════════════════════════════\n");
        sb.append(String.format("Process ID:          %d\n", processId));
        sb.append(String.format("Owner:               %s\n", owner));
        sb.append(String.format("Current State:       %s\n", state));
        sb.append(String.format("Priority:            %d\n", priority));
        sb.append(String.format("Parent PID:          %s\n", parentPid == null ? "None" : parentPid));
        sb.append(String.format("Child PIDs:          %s\n", childPids.isEmpty() ? "None" : childPids));
        sb.append(String.format("Memory Required:     %d KB\n", memoryRequirement));
        sb.append(String.format("Memory Pointer:      %s\n", allocatedMemoryPointer));
        sb.append(String.format("Processor:           %s\n", processorAssigned));
        sb.append(String.format("I/O State:           %s\n", ioStateInfo));
        sb.append("\nCPU Registers:\n");
        sb.append(registerSaveArea.toString());
        sb.append("═══════════════════════════════════════════════\n");
        return sb.toString();
    }
}

/**
 * CPU Registers - Part of PCB
 * Represents the register save area
 */
class CPURegisters {
    private int PC;     // Program Counter
    private int SP;     // Stack Pointer
    private int AX;     // Accumulator X
    private int BX;     // Base Register X
    private int CX;     // Counter Register
    private int DX;     // Data Register

    public CPURegisters() {
        this.PC = 0;
        this.SP = 0;
        this.AX = 0;
        this.BX = 0;
        this.CX = 0;
        this.DX = 0;
    }

    // Getters and Setters
    public int getPC() { return PC; }
    public void setPC(int PC) { this.PC = PC; }

    public int getSP() { return SP; }
    public void setSP(int SP) { this.SP = SP; }

    public int getAX() { return AX; }
    public void setAX(int AX) { this.AX = AX; }

    public int getBX() { return BX; }
    public void setBX(int BX) { this.BX = BX; }

    public int getCX() { return CX; }
    public void setCX(int CX) { this.CX = CX; }

    public int getDX() { return DX; }
    public void setDX(int DX) { this.DX = DX; }

    @Override
    public String toString() {
        return String.format(
                "  PC = 0x%04X    SP = 0x%04X\n  AX = 0x%04X    BX = 0x%04X\n  CX = 0x%04X    DX = 0x%04X\n",
                PC, SP, AX, BX, CX, DX
        );
    }
}