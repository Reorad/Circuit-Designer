import logic.PerfBoard;
import ui.MainWindow;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        PerfBoard board = new PerfBoard(25, 25);
        SwingUtilities.invokeLater(() -> {
            MainWindow.useSystemLook();
            new MainWindow(board).setVisible(true);
        });
    }
}
