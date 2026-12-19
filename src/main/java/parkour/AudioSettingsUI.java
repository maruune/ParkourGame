package parkour;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

final class AudioSettingsUI {
    private static final Rectangle SETTINGS_BUTTON = new Rectangle(675, 50, 115, 34);
    private static final Rectangle PANEL = new Rectangle(170, 120, 460, 360);
    private static final Rectangle CLOSE_BUTTON = new Rectangle(510, 420, 90, 38);
    private static final Rectangle[] SLIDERS = {
        new Rectangle(340, 221, 220, 22),
        new Rectangle(340, 291, 220, 22),
        new Rectangle(340, 361, 220, 22)
    };
    private static final String[] LABELS = {
        "Overall volume", "Music volume", "Sound effects"
    };
    private int draggingSlider = -1;

    boolean isSettingsButtonClicked(Point point) {
        return SETTINGS_BUTTON.contains(point);
    }

    boolean isCloseButtonClicked(Point point) {
        return CLOSE_BUTTON.contains(point);
    }

    boolean beginSliderDrag(Point point, GameAudio audio) throws java.io.IOException {
        for (int i = 0; i < SLIDERS.length; i++) {
            Rectangle hitArea = new Rectangle(SLIDERS[i].x, SLIDERS[i].y - 10,
                    SLIDERS[i].width, SLIDERS[i].height + 20);
            if (hitArea.contains(point)) {
                draggingSlider = i;
                updateSlider(point, audio);
                return true;
            }
        }
        return false;
    }

    void dragSlider(Point point, GameAudio audio) throws java.io.IOException {
        if (draggingSlider >= 0) updateSlider(point, audio);
    }

    void endSliderDrag() {
        draggingSlider = -1;
    }

    void drawSettingsButton(Graphics2D graphics) {
        graphics.setColor(new Color(45, 60, 70));
        graphics.fill(SETTINGS_BUTTON);
        graphics.setColor(Color.WHITE);
        graphics.setStroke(new BasicStroke(2));
        graphics.draw(SETTINGS_BUTTON);
        graphics.setFont(new Font("Arial", Font.BOLD, 14));
        drawCentered(graphics, "SETTINGS", SETTINGS_BUTTON, 22);
    }

    void drawPanel(Graphics2D graphics, GameAudio audio) {
        graphics.setColor(new Color(0, 0, 0, 165));
        graphics.fillRect(0, 0, 800, 600);
        graphics.setColor(new Color(26, 32, 40));
        graphics.fillRoundRect(PANEL.x, PANEL.y, PANEL.width, PANEL.height, 18, 18);
        graphics.setColor(new Color(105, 190, 220));
        graphics.setStroke(new BasicStroke(2));
        graphics.drawRoundRect(PANEL.x, PANEL.y, PANEL.width, PANEL.height, 18, 18);

        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 30));
        drawCentered(graphics, "AUDIO SETTINGS", PANEL, 55);

        int[] values = {
            audio.getOverallVolume(), audio.getMusicVolume(), audio.getSoundEffectVolume()
        };
        for (int i = 0; i < SLIDERS.length; i++) {
            Rectangle slider = SLIDERS[i];
            graphics.setFont(new Font("Arial", Font.PLAIN, 16));
            graphics.setColor(Color.WHITE);
            graphics.drawString(LABELS[i], 205, slider.y + 17);
            graphics.setColor(new Color(70, 78, 88));
            graphics.fillRoundRect(slider.x, slider.y + 6, slider.width, 10, 10, 10);
            int fillWidth = slider.width * values[i] / 100;
            graphics.setColor(new Color(70, 185, 220));
            graphics.fillRoundRect(slider.x, slider.y + 6, fillWidth, 10, 10, 10);
            int knobX = slider.x + fillWidth;
            graphics.setColor(Color.WHITE);
            graphics.fillOval(knobX - 8, slider.y + 2, 18, 18);
            graphics.setFont(new Font("Arial", Font.BOLD, 15));
            graphics.drawString(values[i] + "%", 575, slider.y + 17);
        }

        graphics.setColor(new Color(45, 60, 70));
        graphics.fill(CLOSE_BUTTON);
        graphics.setColor(Color.WHITE);
        graphics.draw(CLOSE_BUTTON);
        graphics.setFont(new Font("Arial", Font.BOLD, 16));
        drawCentered(graphics, "DONE", CLOSE_BUTTON, 25);
    }

    private void updateSlider(Point point, GameAudio audio) throws java.io.IOException {
        Rectangle slider = SLIDERS[draggingSlider];
        int value = Math.max(0, Math.min(100,
                (int) Math.round((point.x - slider.x) * 100.0 / slider.width)));
        if (draggingSlider == 0) audio.setOverallVolume(value);
        else if (draggingSlider == 1) audio.setMusicVolume(value);
        else audio.setSoundEffectVolume(value);
    }

    private void drawCentered(Graphics2D graphics, String text, Rectangle bounds, int baselineOffset) {
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, bounds.x + (bounds.width - metrics.stringWidth(text)) / 2,
                bounds.y + baselineOffset);
    }
}
