import javax.swing.*;
import java.awt.*;

public class ConfigurationGUI extends JFrame {

    public ConfigurationGUI() {
        setTitle("Kernel Configuration");
        setSize(300, 250);
        setLayout(new GridLayout(3, 2, 5, 5));

        JLabel lbl1 = new JLabel("Page Size:");
        JTextField txtPageSize = new JTextField();

        JLabel lbl2 = new JLabel("Scheduling Algorithm:");
        String[] options = {"FCFS", "SJF", "Round Robin"};
        JComboBox<String> schedulingBox = new JComboBox<>(options);

        JButton saveBtn = new JButton("Save");

        saveBtn.addActionListener(e -> {
            String pageSize = txtPageSize.getText();
            String algo = (String) schedulingBox.getSelectedItem();
            JOptionPane.showMessageDialog(this, "Saved:\nPage Size: " + pageSize + "\nAlgorithm: " + algo);
        });

        add(lbl1); add(txtPageSize);
        add(lbl2); add(schedulingBox);
        add(new JLabel()); add(saveBtn);

        setVisible(true);
    }
}
