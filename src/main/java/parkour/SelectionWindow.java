package parkour;

import javax.swing.JFrame;
import javax.swing.JPanel;

final class SelectionWindow {
    private SelectionWindow() { }

    static void show(String title, JPanel content) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}