package parkour.levels.level11;

import parkour.Main;
import parkour.levels.Level;
import java.awt.Rectangle;

public final class Level11 extends Level {
    public static void main(String[] args) {
        Main.launchLevel(11);
    }

    public Level11() {
        super(11, "CUP RAIN (NORMAL)", true);
        generateLevel(50);
    }

    @Override
    protected void generateSegment() {
        int type = mapRandom.nextInt(6);
        switch (type) {
            case 0:
                genX += 50 + mapRandom.nextInt(50);
                genY -= 20 - mapRandom.nextInt(30);
                platforms.add(new Rectangle(genX, genY, 120, 20));
                if (mapRandom.nextInt(10) > 8) enemies.add(new Rectangle(genX + 40, genY - 20, 20, 20));
                genX += 120;
                break;
            case 1:
                genX += Math.min(135, 160);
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
            case 4:
                for (int island = 0; island < 4; island++) {
                    genX += 100;
                    genY += mapRandom.nextInt(40) - 20;
                    platforms.add(new Rectangle(genX, genY, 70, 20));
                }
                genX += 70;
                break;
            case 5:
                genX += 50;
                platforms.add(new Rectangle(genX + 10, genY - 50, 30, 10));
                platforms.add(new Rectangle(genX + 10, genY - 100, 30, 10));
                enemies.add(new Rectangle(genX + 50, genY - 200, 20, 200));
                platforms.add(new Rectangle(genX, genY, 50, 20));
                platforms.add(new Rectangle(genX + 160, genY, 50, 20));
                genX += 200;
                break;
            default:
                throw new IllegalStateException("Unexpected segment type: " + type);
        }
    }
}
