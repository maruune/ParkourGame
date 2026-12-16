# ParkourGame

A Java Swing parkour game with four playable characters and eleven procedurally generated levels.

## Requirements

- JDK 8 or newer
- Apache Maven 3.6.3 or newer (for Maven commands)
- Windows for the included `run.bat` launcher

## Run

Build an executable jar from the project root:

```powershell
mvn clean package
java -jar target/parkour-game.jar
```

To run from Maven without packaging:

```powershell
mvn compile exec:java
```

The original Windows launcher is also available:

```bat
run.bat
```

To open one level directly with the default Mario character, set `exec.mainClass` to that level class:

```powershell
mvn compile exec:java "-Dexec.mainClass=parkour.levels.level01.Level01"
```

Replace `level01.Level01` with the matching package and class for levels 2 through 11.

## Run a screen or level directly

In VS Code, use **Run Java** on the class you want to open:

- `parkour.Main` opens the start menu, followed by character selection and level selection.
- `parkour.CharacterSelection` opens only the character selection screen.
- `parkour.LevelSelection` opens only the level selection screen.
- `parkour.levels.level01.Level01` starts level 1 directly with Mario. The same applies to `Level02` through `Level11` in their matching `levelXX` packages.

## Controls

- Move: `A` / `D` or arrow keys
- Jump: `W`, `Up`, or `Space`
- Character ability: `Shift` (Jett's dash cooldown is 15 seconds)
- Select characters and levels and use the on-screen buttons with the mouse

## Project layout

```text
images/
  MarioStand.png
  MarioJump.png
  JettStand.png
  JettJump.png
src/main/
  java/parkour/
    Main.java
    ParkourGame.java
    characters/
      Character.java
      CharacterFactory.java
      SpriteLoader.java
      mario/Mario.java
      jett/Jett.java
      flash/Flash.java
      gojo/Gojo.java
    levels/
      Level.java
      LevelFactory.java
      level01/Level01.java
      ...
      level11/Level11.java
```

Each character and level has its own class and folder. Shared character attributes and level setup live in their respective base classes. Maven packages the image files from `images/` as `/images/` resources in the game jar.
