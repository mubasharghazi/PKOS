import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;

public class ConfigurationPanel extends JDialog {

    private static final String CONFIG_FILE = "kernel_config.properties";

    private JTextField schedulingQuantumField;
    private JTextField maxProcessesField;
    private JTextField memoryPageSizeField;
    private JComboBox<String> schedulingAlgoBox;

    private Properties config;

    public ConfigurationPanel(JFrame parent) {
        super(parent, "Kernel Configuration", true);
        config = new Properties();
        loadConfiguration();
        initializeDialog();
        createComponents();
        setVisible(true);
    }

    private void initializeDialog() {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setResizable(false);
    }

    private void createComponents() {
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel title = new JLabel("Kernel Configuration Parameters", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(title, BorderLayout.NORTH);

        // Configuration panel
        JPanel configPanel = new JPanel(new GridBagLayout());
        configPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Scheduling Algorithm
        gbc.gridx = 0; gbc.gridy = 0;
        configPanel.add(new JLabel("Scheduling Algorithm:"), gbc);
        gbc.gridx = 1;
        String[] algorithms = {"FCFS", "SJF", "Round Robin", "Priority"};
        schedulingAlgoBox = new JComboBox<>(algorithms);
        schedulingAlgoBox.setSelectedItem(config.getProperty("scheduling_algorithm", "FCFS"));
        configPanel.add(schedulingAlgoBox, gbc);

        // Time Quantum
        gbc.gridx = 0; gbc.gridy = 1;
        configPanel.add(new JLabel("Time Quantum (ms):"), gbc);
        gbc.gridx = 1;
        schedulingQuantumField = new JTextField(config.getProperty("time_quantum", "100"));
        configPanel.add(schedulingQuantumField, gbc);

        // Max Processes
        gbc.gridx = 0; gbc.gridy = 2;
        configPanel.add(new JLabel("Max Processes:"), gbc);
        gbc.gridx = 1;
        maxProcessesField = new JTextField(config.getProperty("max_processes", "100"));
        configPanel.add(maxProcessesField, gbc);

        // Memory Page Size
        gbc.gridx = 0; gbc.gridy = 3;
        configPanel.add(new JLabel("Memory Page Size (KB):"), gbc);
        gbc.gridx = 1;
        memoryPageSizeField = new JTextField(config.getProperty("page_size", "4"));
        configPanel.add(memoryPageSizeField, gbc);

        add(configPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton saveBtn = new JButton("Save Configuration");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> saveConfiguration());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadConfiguration() {
        try {
            File configFile = new File(CONFIG_FILE);
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    config.load(fis);
                }
            } else {
                // Set default values
                config.setProperty("scheduling_algorithm", "FCFS");
                config.setProperty("time_quantum", "100");
                config.setProperty("max_processes", "100");
                config.setProperty("page_size", "4");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading configuration: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveConfiguration() {
        try {
            config.setProperty("scheduling_algorithm", (String) schedulingAlgoBox.getSelectedItem());
            config.setProperty("time_quantum", schedulingQuantumField.getText().trim());
            config.setProperty("max_processes", maxProcessesField.getText().trim());
            config.setProperty("page_size", memoryPageSizeField.getText().trim());

            try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
                config.store(fos, "Kernel Configuration - Generated on " + new java.util.Date());
            }

            JOptionPane.showMessageDialog(this,
                    "Configuration saved successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "Error saving configuration: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}