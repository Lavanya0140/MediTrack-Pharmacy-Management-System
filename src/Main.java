
import javax.swing.SwingUtilities;
import gui.Dashboard;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Dashboard();
        });

    }
}
