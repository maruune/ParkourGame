package parkour;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class CharacterSelection extends JPanel {
    private final CharacterSelectionUI selectionUI = new CharacterSelectionUI();
    private int selectedCharacter = -1;

    public CharacterSelection() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                selectedCharacter = selectionUI.selectCharacter(event.getPoint());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                selectionUI.updateHoveredCharacter(new Point(-1, -1));
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                if (selectionUI.updateHoveredCharacter(event.getPoint())) repaint();
            }
        });
        new Timer(16, event -> {
            selectionUI.updateAnimation(true);
            repaint();
        }).start();
    }

    public int getSelectedCharacter() {
        return selectedCharacter;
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
                SelectionWindow.show("Character Selection", new CharacterSelection());
            }
        });
    }
}