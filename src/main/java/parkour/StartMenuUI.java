package parkour;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

final class StartMenuUI {
    private static final Rectangle START_BUTTON = new Rectangle(300, 360, 200, 60);

    boolean isStartClicked(Point point) {
        return START_BUTTON.contains(point);
    }

    void draw(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 48));
        drawCenteredText(graphics, "PARKOUR LEGEND", 220);

        graphics.setColor(new Color(175, 185, 195));
        graphics.setFont(new Font("Arial", Font.PLAIN, 18));
        drawCenteredText(graphics, "Choose your hero. Find your path.", 265);

        graphics.setColor(new Color(45, 170, 95));
        graphics.fill(START_BUTTON);
        graphics.setColor(Color.WHITE);
        graphics.setStroke(new BasicStroke(2));
        graphics.draw(START_BUTTON);
        graphics.setFont(new Font("Arial", Font.BOLD, 24));
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString("START", START_BUTTON.x + (START_BUTTON.width - metrics.stringWidth("START")) / 2,
                START_BUTTON.y + 39);
    }

    private void drawCenteredText(Graphics2D graphics, String text, int y) {
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, (800 - metrics.stringWidth(text)) / 2, y);
    }
}