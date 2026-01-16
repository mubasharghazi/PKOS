import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.LinkedList;


public class MemoryManagementGUI extends JFrame {
    private JTextField processNameField, memorySizeField;
    private JTextArea outputArea;
    private int pageSize = 4; // default
    private final int frameLimit = 4;
    private LinkedHashMap<String, List<Integer>> pageTable = new LinkedHashMap<>();
    private Queue<String> lruQueue = new LinkedList<>();

    public MemoryManagementGUI() {
        setTitle("Memory Management - Paging with LRU");
        setSize(600, 400);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Load page size from config
        loadPageSize();

        // Top input
        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Process Name:"));
        processNameField = new JTextField();
        inputPanel.add(processNameField);

        inputPanel.add(new JLabel("Memory Size (KB):"));
        memorySizeField = new JTextField();
        inputPanel.add(memorySizeField);

        JButton allocateButton = new JButton("Allocate Memory");
        inputPanel.add(allocateButton);

        JButton clearButton = new JButton("Clear");
        inputPanel.add(clearButton);

        add(inputPanel, BorderLayout.NORTH);

        // Output
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Events
        allocateButton.addActionListener(e -> allocateMemory());
        clearButton.addActionListener(e -> {
            pageTable.clear();
            lruQueue.clear();
            outputArea.setText("Cleared all memory and pages.\n");
        });
    }

    private void loadPageSize() {
        try (BufferedReader reader = new BufferedReader(new FileReader("src/config.txt"))) {
            String line = reader.readLine();
            if (line != null && line.startsWith("PageSize=")) {
                pageSize = Integer.parseInt(line.split("=")[1].trim());
            }
        } catch (IOException e) {
            outputArea.append("Failed to read config.txt. Using default page size = 4.\n");
        }
    }

    private void allocateMemory() {
        String name = processNameField.getText();
        int memorySize;
        try {
            memorySize = Integer.parseInt(memorySizeField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enter valid memory size.");
            return;
        }

        int numPages = (int) Math.ceil((double) memorySize / pageSize);
        List<Integer> pages = new ArrayList<>();

        for (int i = 0; i < numPages; i++) {
            String pageID = name + "_P" + i;

            // LRU Check
            if (lruQueue.size() >= frameLimit) {
                String removed = lruQueue.poll();
                pageTable.remove(removed);
                outputArea.append("Page replaced (LRU): " + removed + "\n");
            }

            lruQueue.offer(pageID);
            pages.add(i);
            pageTable.put(pageID, Collections.singletonList(i));
        }

        outputArea.append("Allocated " + numPages + " pages to " + name + "\n");
        showPageTable();
    }

    private void showPageTable() {
        outputArea.append("Current Page Table:\n");
        for (Map.Entry<String, List<Integer>> entry : pageTable.entrySet()) {
            outputArea.append(entry.getKey() + " => Frame " + entry.getValue().get(0) + "\n");
        }
        outputArea.append("------------------------------------------------\n");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemoryManagementGUI().setVisible(true));
    }
}
