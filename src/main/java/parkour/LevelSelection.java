package parkour;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class LevelSelection extends JPanel {
    private final LevelSelectionUI selectionUI = new LevelSelectionUI();
    private int selectedLevel = -1;

    public LevelSelection() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                selectedLevel = selectionUI.selectLevel(event.getPoint());
                repaint();
            }
        });
    }

    public int getSelectedLevel() {
        return selectedLevel;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D) graphics.create();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        selectionUI.draw(graphics2D);
        graphics2D.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                SelectionWindow.show("Level Selection", new LevelSelection());
            }
        });
    }
}