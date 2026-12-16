package parkour.characters.flash;

import java.awt.Color;
import java.awt.image.BufferedImage;
import parkour.characters.Character;
import parkour.characters.SpriteLoader;

public final class Flash extends Character {
    private static final BufferedImage STAND_SPRITE = SpriteLoader.load("FlashStand.png");
    private static final BufferedImage JUMP_SPRITE = SpriteLoader.load("FlashJump.png");

    public Flash() {
        super(3, "FLASH", "Move at top speed to cross tricky sections.",
            Color.YELLOW, 10, false, false, false);
    }

    @Override
    public boolean hasSpeedTrail() {
        return true;
    }

    @Override
    public BufferedImage getSprite(boolean jumping) {
        return jumping && JUMP_SPRITE != null ? JUMP_SPRITE : STAND_SPRITE;
    }
}
