import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class SynchronizationIPC_GUI extends JFrame {
    private JTextArea logArea;
    private JButton startButton, stopButton;
    private BlockingQueue<Integer> buffer = new ArrayBlockingQueue<>(5);
    private Thread producerThread, consumerThread;
    private volatile boolean running = false;

    public SynchronizationIPC_GUI() {
        setTitle("Phase 4: Synchronization & IPC - Producer/Consumer");
        setSize(600, 400);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        logArea = new JTextArea();
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        startButton = new JButton("Start Simulation");
        stopButton = new JButton("Stop");
        stopButton.setEnabled(false);
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());
    }

    private void startSimulation() {
        running = true;
        logArea.append("Simulation Started...\n");
        startButton.setEnabled(false);
        stopButton.setEnabled(true);

        producerThread = new Thread(() -> {
            int value = 0;
            try {
                while (running) {
                    buffer.put(value);
                    appendLog("Producer produced: " + value);
                    value++;
                    Thread.sleep(500);
                }
            } catch (InterruptedException ignored) {}
        });

        consumerThread = new Thread(() -> {
            try {
                while (running) {
                    int item = buffer.take();
                    appendLog("Consumer consumed: " + item);
                    Thread.sleep(800);
                }
            } catch (InterruptedException ignored) {}
        });

        producerThread.start();
        consumerThread.start();
    }

    private void stopSimulation() {
        running = false;
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        appendLog("Simulation Stopped.\n");
    }

    private void appendLog(String msg) {
        SwingUtilities.invokeLater(() -> logArea.append(msg + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SynchronizationIPC_GUI().setVisible(true));
    }
}
