import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProcessControlGUI extends JFrame {

    private JTextField nameField, priorityField, memoryField, parentPidField;
    private DefaultTableModel tableModel;
    private final List<ProcessControlBlock> processList = new ArrayList<>();

    public ProcessControlGUI() {
        setTitle("⚙️ Unified Process Control Panel");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        nameField = new JTextField();
        priorityField = new JTextField("0");
        memoryField = new JTextField("0");
        parentPidField = new JTextField();

        inputPanel.add(new JLabel("Process Name"));
        inputPanel.add(new JLabel("Priority"));
        inputPanel.add(new JLabel("Memory (MB)"));
        inputPanel.add(new JLabel("Parent PID (optional)"));

        inputPanel.add(nameField);
        inputPanel.add(priorityField);
        inputPanel.add(memoryField);
        inputPanel.add(parentPidField);

        add(inputPanel, BorderLayout.NORTH);

        // Center Table Panel
        tableModel = new DefaultTableModel(new String[]{"PID", "Name", "State", "Priority", "Memory", "Parent PID", "CPU", "I/O"}, 0);
        JTable table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);
        add(tableScroll, BorderLayout.CENTER);

        // Bottom Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        JButton createBtn = new JButton("Create");
        JButton runBtn = new JButton("Run");
        JButton suspendBtn = new JButton("Suspend");
        JButton deleteBtn = new JButton("Delete");

        buttonPanel.add(createBtn);
        buttonPanel.add(runBtn);
        buttonPanel.add(suspendBtn);
        buttonPanel.add(deleteBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        createBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                int priority = Integer.parseInt(priorityField.getText().trim());
                int memory = Integer.parseInt(memoryField.getText().trim());
                Integer parentPid = parentPidField.getText().trim().isEmpty() ? null : Integer.parseInt(parentPidField.getText().trim());

                ProcessControlBlock pcb = new ProcessControlBlock(name, priority, memory, parentPid);
                processList.add(pcb);

                tableModel.addRow(new Object[]{
                        pcb.pid, pcb.owner, pcb.state, pcb.priority,
                        pcb.memory, pcb.parentPid, pcb.processor, pcb.ioState
                });

                nameField.setText("");
                priorityField.setText("0");
                memoryField.setText("0");
                parentPidField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for Priority, Memory, and Parent PID.");
            }
        });

        runBtn.addActionListener(e -> updateProcessState(table, "Running"));
        suspendBtn.addActionListener(e -> updateProcessState(table, "Suspended"));
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                processList.remove(row);
                tableModel.removeRow(row);
            } else {
                JOptionPane.showMessageDialog(this, "Select a process to delete.");
            }
        });

        setVisible(true);
    }

    private void updateProcessState(JTable table, String newState) {
        int row = table.getSelectedRow();
        if (row >= 0) {
            processList.get(row).state = newState;
            tableModel.setValueAt(newState, row, 2); // Update State column
        } else {
            JOptionPane.showMessageDialog(this, "Select a process to update.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProcessControlGUI::new);
    }
}
