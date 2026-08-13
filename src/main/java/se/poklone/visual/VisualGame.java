package se.poklone.visual;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;

public final class VisualGame {

    private VisualGame() {
    }

    public static void launch() {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException(
                    "The visual game needs a desktop environment. Use --console or --demo instead."
            );
        }

        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Poklone - Singularity encounter");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new GamePanel());
            window.pack();
            window.setLocationRelativeTo(null);
            window.setResizable(false);
            window.setVisible(true);
        });
    }
}

