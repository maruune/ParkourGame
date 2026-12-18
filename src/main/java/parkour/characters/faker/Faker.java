package parkour.characters.faker;

import java.awt.Color;
import java.awt.image.BufferedImage;
import parkour.characters.Character;
import parkour.characters.SpriteLoader;

public final class Faker extends Character {
    private static final BufferedImage STAND_SPRITE = SpriteLoader.load("faker1.png");
    private static final BufferedImage[] ROLL_SPRITES = {
        STAND_SPRITE,
        SpriteLoader.load("faker2.png"),
        SpriteLoader.load("faker3.png"),
        SpriteLoader.load("faker4.png"),
        SpriteLoader.load("faker5.png"),
        SpriteLoader.load("faker6.png")
    };
    private static final BufferedImage JUMP_SPRITE = SpriteLoader.load("faker jump.png");
    private static final BufferedImage FALLING_SPRITE = SpriteLoader.load("faker drop1.png");
    private static final BufferedImage LANDING_SPRITE = SpriteLoader.load("faker drop2.png");

    public Faker() {
        super(1, "Faker", "Double jump to reach higher platforms and clear gaps.",
                Color.BLUE, 6, true, false, false);
    }

    @Override
    public BufferedImage getSprite(boolean jumping) {
        return jumping && JUMP_SPRITE != null ? JUMP_SPRITE : STAND_SPRITE;
    }

    @Override
    public BufferedImage getRollingSprite(int frame) {
        BufferedImage sprite = ROLL_SPRITES[Math.floorMod(frame, ROLL_SPRITES.length)];
        return sprite != null ? sprite : STAND_SPRITE;
    }

    @Override
    public BufferedImage getFallingSprite() {
        return FALLING_SPRITE != null ? FALLING_SPRITE : STAND_SPRITE;
    }

    @Override
    public BufferedImage getLandingSprite() {
        return LANDING_SPRITE != null ? LANDING_SPRITE : STAND_SPRITE;
    }
}
