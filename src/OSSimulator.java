import javax.swing.*;
import java.awt.*;

public class OSSimulator {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainControlPanel();
        });
    }
}



//we can set every new process goes to ready state rather then new state...  Mubashar Ghazi and Awaiz Ali