package parkour;

import parkour.characters.Character;
import parkour.characters.CharacterFactory;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

final class CharacterSelectionUI {
    private static final int CHARACTER_COUNT = 4;
    private static final Rectangle SKIP_BUTTON = new Rectangle(325, 520, 150, 48);
    private final Rectangle[] characterButtons = new Rectangle[CHARACTER_COUNT];
    private final double[] cardScales = new double[CHARACTER_COUNT];
    private int hoveredCharacter = -1;
    private int selectedCharacter = -1;

    CharacterSelectionUI() {
        for (int i = 0; i < CHARACTER_COUNT; i++) {
            characterButtons[i] = new Rectangle(50 + i * 180, 150, 150, 320);
            cardScales[i] = 1.0;
        }
    }

    int getCharacterAt(Point point) {
        for (int i = 0; i < characterButtons.length; i++) {
            if (characterButtons[i].contains(point)) return i + 1;
        }
        return -1;
    }

    int selectCharacter(Point point) {
        selectedCharacter = getCharacterAt(point);
        return selectedCharacter;
    }

    boolean isSkipClicked(Point point) {
        return SKIP_BUTTON.contains(point);
    }

    boolean updateHoveredCharacter(Point point) {
        int nextHoveredCharacter = -1;
        for (int i = 0; i < characterButtons.length; i++) {
            if (characterButtons[i].contains(point)) {
                nextHoveredCharacter = i;
                break;
            }
        }
        if (hoveredCharacter == nextHoveredCharacter) return false;
        hoveredCharacter = nextHoveredCharacter;
        return true;
    }

    int getHoveredCharacterId() {
        return hoveredCharacter + 1;
    }

    void updateAnimation(boolean active) {
        for (int i = 0; i < cardScales.length; i++) {
            double target = active && i == hoveredCharacter ? 1.08 : 1.0;
            cardScales[i] += (target - cardScales[i]) * 0.18;
            if (Math.abs(target - cardScales[i]) < 0.001) cardScales[i] = target;
        }
    }

    void draw(Graphics2D graphics) {
        graphics.setColor(Color.WHITE);
        graphics.setFont(new Font("Arial", Font.BOLD, 40));
        drawCenteredText(graphics, "CHOOSE YOUR HERO", 100);

        for (int i = 0; i < CHARACTER_COUNT; i++) {
            Rectangle bounds = characterButtons[i];
            int cardWidth = (int) Math.round(bounds.width * cardScales[i]);
            int cardHeight = (int) Math.round(bounds.height * cardScales[i]);
            Rectangle card = new Rectangle(bounds.x - (cardWidth - bounds.width) / 2,
                    bounds.y - (cardHeight - bounds.height) / 2, cardWidth, cardHeight);
            Character character = CharacterFactory.create(i + 1);
            boolean hovered = i == hoveredCharacter;
            boolean selected = i + 1 == selectedCharacter;

            graphics.setColor(hovered || selected ? new Color(42, 48, 58) : new Color(30, 30, 30));
            graphics.fill(card);
            graphics.setColor(selected ? Color.GREEN : hovered ? Color.CYAN : Color.WHITE);
            graphics.setStroke(new BasicStroke(hovered || selected ? 3 : 2));
            graphics.draw(card);

            BufferedImage sprite = character.getSprite(false);
            if (sprite != null) {
                drawSprite(graphics, sprite, card.x + 16, card.y + 16, card.width - 32, 196);
            } else {
                graphics.setColor(character.getColor());
                graphics.fillRect(card.x + (card.width - 38) / 2, card.y + 68, 38, 64);
            }

            graphics.setColor(Color.WHITE);
            graphics.setFont(new Font("Arial", Font.BOLD, 18));
            FontMetrics nameMetrics = graphics.getFontMetrics();
            graphics.drawString(character.getName(),
                    card.x + (card.width - nameMetrics.stringWidth(character.getName())) / 2, card.y + 250);

            if (hovered || selected) {
                graphics.setColor(new Color(205, 215, 225));
                graphics.setFont(new Font("Arial", Font.PLAIN, 12));
                drawWrappedDescription(graphics, character.getDescription(), card, card.y + 273, 3);
            }
        }

        graphics.setColor(new Color(45, 60, 70));
        graphics.fill(SKIP_BUTTON);
        graphics.setColor(Color.WHITE);
        graphics.setStroke(new BasicStroke(2));
        graphics.draw(SKIP_BUTTON);
        graphics.setFont(new Font("Arial", Font.BOLD, 18));
        FontMetrics skipMetrics = graphics.getFontMetrics();
        graphics.drawString("SKIP", SKIP_BUTTON.x + (SKIP_BUTTON.width - skipMetrics.stringWidth("SKIP")) / 2,
                SKIP_BUTTON.y + 31);
    }

    private void drawWrappedDescription(Graphics2D graphics, String text, Rectangle bounds, int baseline, int maxLines) {
        FontMetrics metrics = graphics.getFontMetrics();
        int maxWidth = bounds.width - 20;
        StringBuilder line = new StringBuilder();
        int lineNumber = 0;
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (metrics.stringWidth(candidate) > maxWidth && line.length() > 0) {
                drawCenteredLine(graphics, metrics, line.toString(), bounds, baseline + lineNumber * 15);
                lineNumber++;
                line.setLength(0);
                if (lineNumber >= maxLines) return;
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0 && lineNumber < maxLines) {
            drawCenteredLine(graphics, metrics, line.toString(), bounds, baseline + lineNumber * 15);
        }
    }

    private void drawCenteredLine(Graphics2D graphics, FontMetrics metrics, String text,
            Rectangle bounds, int baseline) {
        graphics.drawString(text, bounds.x + (bounds.width - metrics.stringWidth(text)) / 2, baseline);
    }

    private void drawCenteredText(Graphics2D graphics, String text, int y) {
        FontMetrics metrics = graphics.getFontMetrics();
        graphics.drawString(text, (800 - metrics.stringWidth(text)) / 2, y);
    }

    private void drawSprite(Graphics2D graphics, BufferedImage sprite, int x, int y, int width, int height) {
        Graphics2D spriteGraphics = (Graphics2D) graphics.create();
        spriteGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double scale = Math.min(width / (double) sprite.getWidth(), height / (double) sprite.getHeight());
        int drawWidth = (int) Math.round(sprite.getWidth() * scale);
        int drawHeight = (int) Math.round(sprite.getHeight() * scale);
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + (height - drawHeight) / 2;
        spriteGraphics.drawImage(sprite, drawX, drawY, drawWidth, drawHeight, null);
        spriteGraphics.dispose();
    }
}