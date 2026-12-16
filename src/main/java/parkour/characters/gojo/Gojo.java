package parkour.characters.gojo;

import java.awt.Color;
import java.awt.image.BufferedImage;
import parkour.characters.Character;
import parkour.characters.SpriteLoader;

public final class Gojo extends Character {
    private static final BufferedImage STAND_SPRITE = SpriteLoader.load("GojoStand.png");
    private static final BufferedImage JUMP_SPRITE = SpriteLoader.load("GojoJump.png");

    public Gojo() {
        super(4, "Gojo", "Become untouchable for a moment with Shift.",
                new Color(128, 0, 128), 6, false, false, true);
    }

    @Override
    public BufferedImage getSprite(boolean jumping) {
        return jumping && JUMP_SPRITE != null ? JUMP_SPRITE : STAND_SPRITE;
    }
}