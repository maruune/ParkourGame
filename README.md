# ParkourGame

A Java Swing parkour game with four playable characters and eleven procedurally generated levels.

## Requirements

- JDK 8 or newer
- Apache Maven 3.6.3 or newer (for Maven commands)
- Windows for the included `run.bat` launcher

## Run

On Windows, run the complete game from the project folder with:

```bat
run.bat
```

The launcher compiles the game, copies its image assets, and opens the full game. It requires JDK 8 or newer; set `JAVA_HOME` or add the JDK's `bin` folder to `PATH`.

Build an executable jar from the project root:

```powershell
mvn clean package
java -jar target/parkour-game.jar
```

To run from Maven without packaging:

```powershell
mvn compile exec:java
```

To open one level directly with the default Faker character, set `exec.mainClass` to that level class:

```powershell
mvn compile exec:java "-Dexec.mainClass=parkour.levels.level01.Level01"
```

Replace `level01.Level01` with the matching package and class for levels 2 through 11.

## Run a screen or level directly

In VS Code, use **Run Java** on the class you want to open:

- `parkour.Main` opens the start menu, followed by character selection and level selection.
- `parkour.CharacterSelection` opens only the character selection screen.
- `parkour.LevelSelection` opens only the level selection screen.
- `parkour.levels.level01.Level01` starts level 1 directly with Faker. The same applies to `Level02` through `Level11` in their matching `levelXX` packages.

## Controls

- Move: `A` / `D` or arrow keys
- Jump: `W`, `Up`, or `Space`
- Character ability: `Shift` (Jett's dash cooldown is 15 seconds)
- Select characters and levels and use the on-screen buttons with the mouse
- Open **Settings** in-game to adjust overall, music, and sound-effect volume from 0 to 100
- Hover over Faker in character selection to preview `faker_music.m4a`; leaving the card or choosing a character fades it out (Windows media playback required)

## Project layout

```text
images/
  faker1.png ... faker6.png
  faker jump.png
  faker drop1.png
  faker drop2.png
  JettStand.png
  JettJump.png
  JettDash.png
  jett walk1.png ... jett walk6.png
  jett fall.png
  jett land.png
src/main/
  java/parkour/
    Main.java
    ParkourGame.java
    characters/
      Character.java
      CharacterFactory.java
      SpriteLoader.java
      faker/Faker.java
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
