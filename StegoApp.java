import javax.swing.*;
public class StegoApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StegoController controller = new StegoController();
            new StegoGUI(controller);
        });
    }
}
