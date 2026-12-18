package parkour.characters.jett;

import java.awt.Color;
import java.awt.image.BufferedImage;
import parkour.characters.Character;
import parkour.characters.SpriteLoader;

public final class Jett extends Character {
    private static final BufferedImage STAND_SPRITE = SpriteLoader.load("JettStand.png");
    private static final BufferedImage JUMP_SPRITE = SpriteLoader.load("JettJump.png");
    private static final BufferedImage DASH_SPRITE = SpriteLoader.load("JettDash.png");
    private static final BufferedImage[] WALK_SPRITES = {
        SpriteLoader.load("jett walk1.png"),
        SpriteLoader.load("jett walk2.png"),
        SpriteLoader.load("jett walk3.png"),
        SpriteLoader.load("jett walk4.png"),
        SpriteLoader.load("jett walk5.png"),
        SpriteLoader.load("jett walk6.png")
    };
    private static final BufferedImage FALLING_SPRITE = SpriteLoader.load("jett fall.png");
    private static final BufferedImage LANDING_SPRITE = SpriteLoader.load("jett land.png");

    public Jett() {
        super(2, "Jett", "Dash quickly across wide gaps with Shift.",
                Color.DARK_GRAY, 6, false, true, false);
    }

    @Override
    public BufferedImage getSprite(boolean jumping) {
        return jumping && JUMP_SPRITE != null ? JUMP_SPRITE : STAND_SPRITE;
    }

    @Override
    public BufferedImage getRollingSprite(int frame) {
        BufferedImage sprite = WALK_SPRITES[Math.floorMod(frame, WALK_SPRITES.length)];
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

    @Override
    public BufferedImage getDashSprite() {
        return DASH_SPRITE;
    }
}