package parkour.levels.level02;

import parkour.Main;
import parkour.levels.Level;
import java.awt.Rectangle;

public final class Level02 extends Level {
    public static void main(String[] args) {
        Main.launchLevel(2);
    }

    public Level02() {
        super(2, "Level 2", false);
        generateLevel(20);
    }

    @Override
    protected void generateSegment() {
        int type = mapRandom.nextInt(6);
        if (type > 3) type = 0;
        switch (type) {
            case 0:
                genX += 50 + mapRandom.nextInt(50);
                genY -= 20 - mapRandom.nextInt(30);
                platforms.add(new Rectangle(genX, genY, 120, 20));
                genX += 120;
                break;
            case 1:
                genX += Math.min(90, 160);
                platforms.add(new Rectangle(genX, genY, 100, 20));
                genX += 100;
                break;
            case 2:
                for (int step = 0; step < 3; step++) {
                    genX += 60;
                    genY -= 50;
                    platforms.add(new Rectangle(genX, genY, 80, 20));
                }
                break;
            case 3:
                genX += 50;
                platforms.add(new Rectangle(genX, genY, 400, 20));
                if (mapRandom.nextInt(10) > 8) enemies.add(new Rectangle(genX + 200, genY - 20, 20, 20));
                genX += 400;
                break;
            default:
                throw new IllegalStateException("Unexpected segment type: " + type);
        }
    }
}
