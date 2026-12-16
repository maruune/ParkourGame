package parkour.levels;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public abstract class Level {
    private final int id;
    private final String name;
    private final boolean rainHazard;
    protected final List<Rectangle> platforms = new ArrayList<Rectangle>();
    protected final List<Rectangle> enemies = new ArrayList<Rectangle>();
    protected final Random mapRandom;
    protected int genX;
    protected int genY;
    private Rectangle goal;

    protected Level(int id, String name, boolean rainHazard) {
        this.id = id;
        this.name = name;
        this.rainHazard = rainHazard;
        this.mapRandom = new Random(id * 1000L);
    }

    protected final void generateLevel(int length) {
        platforms.add(new Rectangle(0, 500, 200, 50));
        genX = 200;
        genY = 450;
        for (int segment = 0; segment < length; segment++) {
            generateSegment();
        }
        goal = new Rectangle(genX + 100, genY - 50, 40, 50);
        platforms.add(new Rectangle(genX, genY, 200, 50));
    }

    protected abstract void generateSegment();

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean hasRainHazard() { return rainHazard; }
    public List<Rectangle> getPlatforms() { return platforms; }
    public List<Rectangle> getEnemies() { return enemies; }
    public Rectangle getGoal() { return goal; }
}
