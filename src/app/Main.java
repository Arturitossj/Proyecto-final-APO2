package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame aplicacion = new MainFrame();
            aplicacion.mostrar();
        });
    }
}