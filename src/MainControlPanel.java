import javax.swing.*;
import java.awt.*;

public class MainControlPanel extends JFrame {

    private static final String OS_NAME = "PKOS";

    public MainControlPanel() {
        initializeFrame();
        createComponents();
        setVisible(true);
    }

    private void initializeFrame() {
        setTitle(OS_NAME + " - Operating System Simulator");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void createComponents() {
        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        mainPanel.setBackground(new Color(45, 52, 54));

        // Header
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Menu buttons
        JPanel menuPanel = createMenuPanel();
        mainPanel.add(menuPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(45, 52, 54));

        JLabel title = new JLabel(OS_NAME);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(255, 211, 42));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Operating System Simulation");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(subtitle);

        return panel;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 15, 15));
        panel.setBackground(new Color(45, 52, 54));

        // Create menu buttons
        JButton processBtn = createMenuButton("📋 Process Management", new Color(52, 152, 219));
        JButton memoryBtn = createMenuButton("💾 Memory Management", new Color(155, 89, 182));
        JButton ioBtn = createMenuButton("🔌 I/O Management", new Color(46, 204, 113));
        JButton otherBtn = createMenuButton("🛠️ Other Operations", new Color(230, 126, 34));
        JButton configBtn = createMenuButton("⚙️ Configuration", new Color(149, 165, 166));

        // Add action listeners
        processBtn.addActionListener(e -> openProcessManagement());
        memoryBtn.addActionListener(e -> showComingSoon("Memory Management"));
        ioBtn.addActionListener(e -> showComingSoon("I/O Management"));
        otherBtn.addActionListener(e -> showComingSoon("Other Operations"));
        configBtn.addActionListener(e -> openConfiguration());

        panel.add(processBtn);
        panel.add(memoryBtn);
        panel.add(ioBtn);
        panel.add(otherBtn);
        panel.add(configBtn);

        return panel;
    }

    private JButton createMenuButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalColor = bgColor;

            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(originalColor);
            }
        });

        return button;
    }

    private void openProcessManagement() {
        new ProcessManagementPanel();
    }

    private void openConfiguration() {
        new ConfigurationPanel(this);
    }

    private void showComingSoon(String feature) {
        JOptionPane.showMessageDialog(
                this,
                feature + " will be implemented in future phases.",
                "Coming Soon",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}