import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PCBManagerGUI extends JFrame {

    private final DefaultListModel<String> pcbListModel = new DefaultListModel<>();
    private final List<ProcessControlBlock> pcbList = new ArrayList<>();

    public PCBManagerGUI() {
        setTitle("📋 Process Control Block Manager");
        setSize(800, 500);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        // Title
        JLabel title = new JLabel("Created PCBs", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        // List View
        JList<String> pcbListView = new JList<>(pcbListModel);
        JScrollPane scrollPane = new JScrollPane(pcbListView);
        add(scrollPane, BorderLayout.CENTER);

        // Control Panel
        JPanel controlPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField ownerField = new JTextField();
        JTextField priorityField = new JTextField();
        JTextField memoryField = new JTextField();
        JTextField parentField = new JTextField();

        JButton addBtn = new JButton("Create PCB");

        controlPanel.add(new JLabel("Owner:"));
        controlPanel.add(ownerField);
        controlPanel.add(new JLabel("Priority (int):"));
        controlPanel.add(priorityField);
        controlPanel.add(new JLabel("Memory Required (MB):"));
        controlPanel.add(memoryField);
        controlPanel.add(new JLabel("Parent PID (optional):"));
        controlPanel.add(parentField);
        controlPanel.add(new JLabel());
        controlPanel.add(addBtn);

        add(controlPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> {
            try {
                String owner = ownerField.getText();
                int priority = Integer.parseInt(priorityField.getText());
                int memory = Integer.parseInt(memoryField.getText());
                Integer parentPid = parentField.getText().isEmpty() ? null : Integer.parseInt(parentField.getText());

                ProcessControlBlock pcb = new ProcessControlBlock(owner, priority, memory, parentPid);

                // Assign child PID to parent if applicable
                if (parentPid != null) {
                    for (ProcessControlBlock parent : pcbList) {
                        if (parent.pid == parentPid) {
                            parent.childPids.add(pcb.pid);
                        }
                    }
                }

                pcbList.add(pcb);
                pcbListModel.addElement(pcb.toString());

                ownerField.setText("");
                priorityField.setText("");
                memoryField.setText("");
                parentField.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid numbers for priority, memory, and parent PID.");
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PCBManagerGUI::new);
    }
}
