package parkour;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

final class LevelSelectionUI {
    private static final String[] LEVEL_LABELS = {
        "1. Warm Up", "2. Islands", "3. Lava", "4. Hard I", "5. Tunnel", "6. Marathon",
        "7. Precision", "8. The Wall", "9. Kaizo", "10. Gauntlet", "11. Cup Rain"
    };
    private final Rectangle[] levelButtons = new Rectangle[LEVEL_LABELS.length];
    private int selectedLevel = -1;

    LevelSelectionUI() {
        int x = 50;
        int y = 150;
        for (int i = 0; i < levelButtons.length; i++) {
            levelButtons[i] = new Rectangle(x, y, 150, 80);
            x += 180;
            if (x > 700) {
                x = 50;
                y += 100;
            }
        }
    }

    int getLevelAt(Point point) {
        for (int i = 0; i < levelButtons.length; i++) {
            if (levelButtons[i].contains(point)) return i + 1;
        }
        return -1;
    }

    int selectLevel(Point point) {
        selectedLevel = getLevelAt(point);
        return selectedLevel;
    }

    void draw(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics titleMetrics = graphics.getFontMetrics();
        graphics.drawString("SELECT A LEVEL", (800 - titleMetrics.stringWidth("SELECT A LEVEL")) / 2, 80);

        for (int i = 0; i < levelButtons.length; i++) {
            Rectangle button = levelButtons[i];
            boolean rainLevel = i == levelButtons.length - 1;
            boolean selected = i + 1 == selectedLevel;
            graphics.setColor(rainLevel ? new Color(0, 0, 50) : new Color(40, 40, 40));
            graphics.fill(button);
            graphics.setColor(selected ? Color.GREEN : rainLevel ? Color.CYAN : Color.WHITE);
            graphics.setStroke(new BasicStroke(selected ? 4 : 2));
            graphics.draw(button);
            graphics.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics labelMetrics = graphics.getFontMetrics();
            graphics.drawString(LEVEL_LABELS[i],
                    button.x + (button.width - labelMetrics.stringWidth(LEVEL_LABELS[i])) / 2, button.y + 45);
        }
    }
}