
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WorldbuildingFrame aplikasi = new WorldbuildingFrame();
            aplikasi.setVisible(true);
        });
    }
}
