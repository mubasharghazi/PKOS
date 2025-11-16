import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProcessManagementPanel extends JFrame {

    private List<ProcessControlBlock> processes;
    private DefaultTableModel tableModel;
    private JTable processTable;

    // Input fields
    private JTextField ownerField;
    private JTextField priorityField;
    private JTextField memoryField;
    private JTextField parentPidField;

    public ProcessManagementPanel() {
        processes = new ArrayList<>();
        initializeFrame();
        createComponents();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle("Process Management");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void createComponents() {
        setLayout(new BorderLayout(10, 10));

        // Top panel - Input form
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);

        // Center panel - Process table
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // Bottom panel - Operation buttons
        JPanel operationPanel = createOperationPanel();
        add(operationPanel, BorderLayout.SOUTH);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Create New Process"));
        panel.setBackground(new Color(236, 240, 241));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Owner
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Owner:"), gbc);
        gbc.gridx = 1;
        ownerField = new JTextField(15);
        panel.add(ownerField, gbc);

        // Priority
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Priority (0-10):"), gbc);
        gbc.gridx = 3;
        priorityField = new JTextField(5);
        priorityField.setText("5");
        panel.add(priorityField, gbc);

        // Memory
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Memory (KB):"), gbc);
        gbc.gridx = 1;
        memoryField = new JTextField(15);
        memoryField.setText("1024");
        panel.add(memoryField, gbc);

        // Parent PID
        gbc.gridx = 2; gbc.gridy = 1;
        panel.add(new JLabel("Parent PID (optional):"), gbc);
        gbc.gridx = 3;
        parentPidField = new JTextField(5);
        panel.add(parentPidField, gbc);

        // Create button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 4;
        JButton createBtn = new JButton("Create Process");
        createBtn.setBackground(new Color(46, 204, 113));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFocusPainted(false);
        createBtn.addActionListener(e -> createProcess());
        panel.add(createBtn, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Process List"));

        String[] columnNames = {
                "PID", "Owner", "State", "Priority", "Memory (KB)",
                "Parent PID", "Children", "CPU", "I/O State"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        processTable = new JTable(tableModel);
        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        processTable.setRowHeight(25);
        processTable.getTableHeader().setBackground(new Color(52, 73, 94));
        processTable.getTableHeader().setForeground(Color.WHITE);
        processTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(processTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOperationPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(2, 5, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(236, 240, 241));

        // Create operation buttons
        JButton destroyBtn = createOperationButton("Destroy", new Color(231, 76, 60));
        JButton suspendBtn = createOperationButton("Suspend", new Color(241, 196, 15));
        JButton resumeBtn = createOperationButton("Resume", new Color(52, 152, 219));
        JButton blockBtn = createOperationButton("Block", new Color(230, 126, 34));
        JButton wakeupBtn = createOperationButton("Wakeup", new Color(26, 188, 156));
        JButton dispatchBtn = createOperationButton("Dispatch", new Color(155, 89, 182));
        JButton priorityBtn = createOperationButton("Change Priority", new Color(52, 73, 94));
        JButton commBtn = createOperationButton("Communication", new Color(22, 160, 133));
        JButton viewPCBBtn = createOperationButton("View PCB", new Color(41, 128, 185));
        JButton refreshBtn = createOperationButton("Refresh", new Color(149, 165, 166));

        // Add action listeners
        destroyBtn.addActionListener(e -> destroyProcess());
        suspendBtn.addActionListener(e -> changeProcessState("SUSPENDED"));
        resumeBtn.addActionListener(e -> changeProcessState("READY"));
        blockBtn.addActionListener(e -> changeProcessState("BLOCKED"));
        wakeupBtn.addActionListener(e -> changeProcessState("READY"));
        dispatchBtn.addActionListener(e -> changeProcessState("RUNNING"));
        priorityBtn.addActionListener(e -> changeProcessPriority());
        commBtn.addActionListener(e -> processCommunication());
        viewPCBBtn.addActionListener(e -> viewPCBDetails());
        refreshBtn.addActionListener(e -> refreshTable());

        // Add buttons to panel
        panel.add(destroyBtn);
        panel.add(suspendBtn);
        panel.add(resumeBtn);
        panel.add(blockBtn);
        panel.add(wakeupBtn);
        panel.add(dispatchBtn);
        panel.add(priorityBtn);
        panel.add(commBtn);
        panel.add(viewPCBBtn);
        panel.add(refreshBtn);

        return panel;
    }

    private JButton createOperationButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // ========== PROCESS OPERATIONS ==========

    private void createProcess() {
        try {
            String owner = ownerField.getText().trim();
            if (owner.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter process owner!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int priority = Integer.parseInt(priorityField.getText().trim());
            if (priority < 0 || priority > 10) {
                JOptionPane.showMessageDialog(this, "Priority must be between 0-10!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int memory = Integer.parseInt(memoryField.getText().trim());
            if (memory <= 0) {
                JOptionPane.showMessageDialog(this, "Memory must be positive!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Integer parentPid = null;
            String parentText = parentPidField.getText().trim();
            if (!parentText.isEmpty()) {
                parentPid = Integer.parseInt(parentText);

                // Validate parent exists
                ProcessControlBlock parent = findProcessByPid(parentPid);
                if (parent == null) {
                    JOptionPane.showMessageDialog(this, "Parent PID " + parentPid + " does not exist!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            // Create new process
            ProcessControlBlock pcb = new ProcessControlBlock(owner, priority, memory, parentPid);
            processes.add(pcb);

            // Update parent's child list if applicable
            if (parentPid != null) {
                ProcessControlBlock parent = findProcessByPid(parentPid);
                parent.addChildPid(pcb.getProcessId());
            }

            // Add to table
            addProcessToTable(pcb);

            // Clear input fields
            ownerField.setText("");
            priorityField.setText("5");
            memoryField.setText("1024");
            parentPidField.setText("");

            JOptionPane.showMessageDialog(this,
                    "Process created successfully!\nPID: " + pcb.getProcessId(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void destroyProcess() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a process to destroy!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pid = (int) tableModel.getValueAt(selectedRow, 0);
        ProcessControlBlock pcb = findProcessByPid(pid);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to destroy process " + pid + "?\nAll child processes will also be destroyed.",
                "Confirm Destroy", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            destroyProcessAndChildren(pcb);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Process " + pid + " destroyed successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void destroyProcessAndChildren(ProcessControlBlock pcb) {
        // Recursively destroy all children first
        for (int childPid : new ArrayList<>(pcb.getChildPids())) {
            ProcessControlBlock child = findProcessByPid(childPid);
            if (child != null) {
                destroyProcessAndChildren(child);
            }
        }
        processes.remove(pcb);
    }

    private void changeProcessState(String newState) {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a process!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pid = (int) tableModel.getValueAt(selectedRow, 0);
        ProcessControlBlock pcb = findProcessByPid(pid);

        String oldState = pcb.getState();
        pcb.setState(newState);

        // Update I/O state if blocked
        if (newState.equals("BLOCKED")) {
            pcb.setIoStateInfo("WAITING");
        } else if (newState.equals("RUNNING")) {
            pcb.setIoStateInfo("ACTIVE");
        } else {
            pcb.setIoStateInfo("IDLE");
        }

        refreshTable();

        JOptionPane.showMessageDialog(this,
                String.format("Process %d state changed:\n%s → %s", pid, oldState, newState),
                "State Changed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void changeProcessPriority() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a process!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pid = (int) tableModel.getValueAt(selectedRow, 0);
        ProcessControlBlock pcb = findProcessByPid(pid);

        String input = JOptionPane.showInputDialog(this,
                "Current Priority: " + pcb.getPriority() + "\nEnter new priority (0-10):",
                pcb.getPriority());

        if (input != null) {
            try {
                int newPriority = Integer.parseInt(input);
                if (newPriority < 0 || newPriority > 10) {
                    JOptionPane.showMessageDialog(this, "Priority must be between 0-10!",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int oldPriority = pcb.getPriority();
                pcb.setPriority(newPriority);
                refreshTable();

                JOptionPane.showMessageDialog(this,
                        String.format("Process %d priority changed:\n%d → %d", pid, oldPriority, newPriority),
                        "Priority Changed", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void processCommunication() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a sender process!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (processes.size() < 2) {
            JOptionPane.showMessageDialog(this, "Need at least 2 processes for communication!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int senderPid = (int) tableModel.getValueAt(selectedRow, 0);
        ProcessControlBlock sender = findProcessByPid(senderPid);

        // Create list of receiver processes
        List<ProcessControlBlock> receivers = new ArrayList<>();
        for (ProcessControlBlock p : processes) {
            if (p.getProcessId() != senderPid) {
                receivers.add(p);
            }
        }

        String[] options = receivers.stream()
                .map(p -> "PID " + p.getProcessId() + " - " + p.getOwner())
                .toArray(String[]::new);

        String selected = (String) JOptionPane.showInputDialog(this,
                "Select receiver process:",
                "Process Communication",
                JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        if (selected != null) {
            String message = JOptionPane.showInputDialog(this, "Enter message to send:");
            if (message != null && !message.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        String.format("Message Sent!\n\nFrom: PID %d (%s)\nTo: %s\nMessage: %s\n\nMechanism: Inter-Process Communication (IPC)",
                                senderPid, sender.getOwner(), selected, message),
                        "Communication Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void viewPCBDetails() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a process!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int pid = (int) tableModel.getValueAt(selectedRow, 0);
        ProcessControlBlock pcb = findProcessByPid(pid);

        JTextArea textArea = new JTextArea(pcb.getDetailedInfo());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(500, 400));

        JOptionPane.showMessageDialog(this, scrollPane,
                "Process Control Block - PID " + pid,
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== HELPER METHODS ==========

    private ProcessControlBlock findProcessByPid(int pid) {
        for (ProcessControlBlock pcb : processes) {
            if (pcb.getProcessId() == pid) {
                return pcb;
            }
        }
        return null;
    }

    private void addProcessToTable(ProcessControlBlock pcb) {
        Object[] row = {
                pcb.getProcessId(),
                pcb.getOwner(),
                pcb.getState(),
                pcb.getPriority(),
                pcb.getMemoryRequirement(),
                pcb.getParentPid() == null ? "-" : pcb.getParentPid(),
                pcb.getChildPids().isEmpty() ? "-" : pcb.getChildPids().toString(),
                pcb.getProcessorAssigned(),
                pcb.getIoStateInfo()
        };
        tableModel.addRow(row);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (ProcessControlBlock pcb : processes) {
            addProcessToTable(pcb);
        }
    }
}