import javax.swing.*;
import java.awt.*;
public class ControlPanelGUI extends JFrame {

    public ControlPanelGUI() {
        setTitle("⚙️ OS Kernel Simulation - Control Panel");
        setSize(400, 550);  // Increased height for extra button
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(106, 160, 139));
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        add(mainPanel);

        JLabel title = new JLabel("🖥 F&F OS", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new GridLayout(6, 1, 15, 15));  // Changed 5 to 6 rows
        btnPanel.setBackground(new Color(230, 230, 230));
        mainPanel.add(btnPanel, BorderLayout.CENTER);

        String[] labels = {
                "Process Management",
                "🧠 PCB Management",
                "Memory Management",
                "🔌 I/O Management",
                "🛠 Other Operations",
                "⚙️ Configuration",
                "📊 CPU Scheduling",
                " Synchronization & IPC"// New button label
        };

        for (String label : labels) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            btn.setFocusPainted(false);
            btn.setBackground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            btnPanel.add(btn);

            //  Hook up actions here
            btn.addActionListener(e -> {
                String text = btn.getText().trim();

                if (text.contains("Process Management")) {
                    new ProcessControlGUI().setVisible(true);
                } else if (text.contains("PCB Management")) {
                    new PCBManagerGUI().setVisible(true);
                } else if (text.contains("Memory Management")) {
                    new MemoryManagementGUI().setVisible(true);
                } else if (text.contains("CPU Scheduling")) {
                    new CPUSchedulingGUI().setVisible(true);
                } else if (text.contains("Synchronization")) {
                    new SynchronizationIPC_GUI().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, text + " UI coming soon.");
                }
            });

        }

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ControlPanelGUI::new);
    }
}
