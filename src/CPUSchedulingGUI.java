import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;

public class CPUSchedulingGUI extends JFrame {
    private JTextArea resultArea;
    private JComboBox<String> algorithmSelector;
    private JComboBox<String> sjfModeSelector;
    private JTextField processNameField, burstTimeField, arrivalTimeField;
    private java.util.List<Process> processList = new ArrayList<>();
    private java.util.List<Process> simulationQueue = new ArrayList<>();
    private java.util.List<GanttBlock> ganttChart = new ArrayList<>();
    private GanttChartPanel ganttPanel;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private int currentTime = 0;
    private boolean isSimulating = false;

    public CPUSchedulingGUI() {
        setTitle("CPU Scheduling Simulator");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(5, 2));
        processNameField = new JTextField();
        burstTimeField = new JTextField();
        arrivalTimeField = new JTextField();
        sjfModeSelector = new JComboBox<>(new String[]{"Non-Preemptive", "Preemptive"});

        inputPanel.add(new JLabel("Process Name:"));
        inputPanel.add(processNameField);
        inputPanel.add(new JLabel("Burst Time:"));
        inputPanel.add(burstTimeField);
        inputPanel.add(new JLabel("Arrival Time:"));
        inputPanel.add(arrivalTimeField);
        inputPanel.add(new JLabel("Algorithm:"));
        algorithmSelector = new JComboBox<>(new String[]{"FCFS", "SJF"});
        inputPanel.add(algorithmSelector);
        inputPanel.add(new JLabel("SJF Mode:"));
        inputPanel.add(sjfModeSelector);

        tableModel = new DefaultTableModel(new String[]{"Process", "Arrival", "Burst", "Waiting", "Turnaround"}, 0);
        resultTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setPreferredSize(new Dimension(880, 100));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(tableScroll, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        ganttPanel = new GanttChartPanel(ganttChart);
        JScrollPane ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setPreferredSize(new Dimension(880, 100));
        add(ganttScroll, BorderLayout.SOUTH);

        JPanel controlPanel = new JPanel();
        JButton addButton = new JButton("Add Process");
        JButton simulateButton = new JButton("Start Simulation");
        JButton nextQuantumButton = new JButton("Next Quantum");
        controlPanel.add(addButton);
        controlPanel.add(simulateButton);
        controlPanel.add(nextQuantumButton);
        add(controlPanel, BorderLayout.EAST);

        addButton.addActionListener(e -> {
            try {
                String name = processNameField.getText().trim();
                int burst = Integer.parseInt(burstTimeField.getText().trim());
                int arrival = Integer.parseInt(arrivalTimeField.getText().trim());
                processList.add(new Process(name, burst, arrival));
                resultArea.append("Added: " + name + "\n");
                processNameField.setText("");
                burstTimeField.setText("");
                arrivalTimeField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid input.");
            }
        });

        simulateButton.addActionListener(e -> {
            simulationQueue.clear();
            ganttChart.clear();
            tableModel.setRowCount(0);
            for (Process p : processList)
                simulationQueue.add(new Process(p.name, p.burstTime, p.arrivalTime));
            currentTime = 0;
            isSimulating = true;
            resultArea.setText("Simulation Started (Quantum = 1)\n");
            showStates();
        });

        nextQuantumButton.addActionListener(e -> {
            if (!isSimulating) {
                JOptionPane.showMessageDialog(this, "Start the simulation first.");
                return;
            }
            if (simulationQueue.stream().allMatch(p -> p.state.equals("Completed"))) {
                resultArea.append("\nAll processes completed.\n");
                isSimulating = false;
                ganttPanel.repaint();
                updateResultTable();
                return;
            }

            Process current = null;
            java.util.List<Process> available = new ArrayList<>();
            for (Process p : simulationQueue) {
                if (!p.state.equals("Completed") && p.arrivalTime <= currentTime)
                    available.add(p);
            }

            if (!available.isEmpty()) {
                String algo = (String) algorithmSelector.getSelectedItem();
                String mode = (String) sjfModeSelector.getSelectedItem();

                if (algo.equals("FCFS")) {
                    available.sort(Comparator.comparingInt(p -> p.arrivalTime));
                } else if (algo.equals("SJF")) {
                    if ("Preemptive".equals(mode)) {
                        available.sort(Comparator.comparingInt(p -> p.remainingTime));
                    } else {
                        available.sort(Comparator.comparingInt(p -> p.burstTime));
                    }
                }

                current = available.get(0);
                current.state = "Running";
                current.remainingTime--;
                ganttChart.add(new GanttBlock(current.name, currentTime, currentTime + 1));

                if (current.remainingTime == 0) {
                    current.state = "Completed";
                    current.completionTime = currentTime + 1;
                    current.turnaroundTime = current.completionTime - current.arrivalTime;
                    current.waitingTime = current.turnaroundTime - current.burstTime;
                }
            }

            for (Process p : simulationQueue) {
                if (p != current && !p.state.equals("Completed") && p.arrivalTime <= currentTime)
                    p.state = "Waiting";
            }

            resultArea.append("Time " + currentTime + ": ");
            resultArea.append(current != null ? current.name + " is Running\n" : "CPU is Idle\n");

            currentTime++;
            showStates();
        });
    }

    private void showStates() {
        resultArea.append("Process States at time " + currentTime + ":\n");
        for (Process p : simulationQueue) {
            resultArea.append(p.name + " - " + p.state + " | Remaining Time: " + p.remainingTime + "\n");
        }
        resultArea.append("--------------------------------------------------\n");
    }

    private void updateResultTable() {
        for (Process p : simulationQueue) {
            tableModel.addRow(new Object[]{
                    p.name, p.arrivalTime, p.burstTime, p.waitingTime, p.turnaroundTime
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CPUSchedulingGUI().setVisible(true));
    }
}

class Process {
    String name;
    int burstTime;
    int arrivalTime;
    int remainingTime;
    int completionTime = -1;
    int waitingTime = 0;
    int turnaroundTime = 0;
    String state = "Waiting";

    public Process(String name, int burstTime, int arrivalTime) {
        this.name = name;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.arrivalTime = arrivalTime;
    }
}

class GanttBlock {
    String name;
    int start, end;

    GanttBlock(String name, int start, int end) {
        this.name = name;
        this.start = start;
        this.end = end;
    }
}

class GanttChartPanel extends JPanel {
    private final java.util.List<GanttBlock> blocks;

    public GanttChartPanel(java.util.List<GanttBlock> blocks) {
        this.blocks = blocks;
        setPreferredSize(new Dimension(700, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = 10;
        for (GanttBlock block : blocks) {
            int width = 30;
            g.setColor(Color.CYAN);
            g.fillRect(x, 30, width, 40);
            g.setColor(Color.BLACK);
            g.drawRect(x, 30, width, 40);
            g.drawString(block.name, x + 5, 55);
            g.drawString("" + block.start, x, 80);
            x += width;
        }
        if (!blocks.isEmpty()) {
            g.drawString("" + blocks.get(blocks.size() - 1).end, x, 80);
        }
    }
}
