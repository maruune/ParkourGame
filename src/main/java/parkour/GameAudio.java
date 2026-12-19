package parkour;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Files;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

final class GameAudio {
    private static final String POWERSHELL_SCRIPT =
            "$ErrorActionPreference = 'Stop'; "
            + "Add-Type -AssemblyName PresentationCore; Add-Type -AssemblyName WindowsBase; "
            + "Add-Type -TypeDefinition 'using System; using System.Collections.Concurrent; "
            + "using System.Threading; public static class ParkourInputQueue { "
            + "public static readonly BlockingCollection<string> Lines = new BlockingCollection<string>(); "
            + "public static void Start() { Thread input = new Thread(delegate() { string line; "
            + "while ((line = Console.ReadLine()) != null) Lines.Add(line); "
            + "Lines.CompleteAdding(); }); input.IsBackground = true; input.Start(); } }'; "
            + "$player = New-Object System.Windows.Media.MediaPlayer; "
            + "$baseVolume = 1.0; $fadeFactor = 1.0; $fading = $false; $fadeId = 0; $musicPath = $null; "
            + "$player.Volume = $baseVolume; "
            + "$player.add_MediaFailed({ [Console]::Error.WriteLine("
            + "'Faker music playback failed: ' + $_.ErrorException.Message) }); "
            + "[ParkourInputQueue]::Start(); "
            + "[Console]::Out.WriteLine('READY'); [Console]::Out.Flush(); $playing = $false; "
            + "while ($true) { "
            + "$line = $null; "
            + "if ([ParkourInputQueue]::Lines.TryTake([ref]$line, 100)) { "
            + "if ($line.StartsWith('PLAY|')) { "
            + "$musicPath = $line.Substring(5); $fadeFactor = 1.0; $fading = $false; "
            + "$player.Volume = $baseVolume; $player.Open([Uri]::new($musicPath)); "
            + "$player.Play(); $playing = $true "
            + "} elseif ($line.StartsWith('VOL|')) { "
            + "$baseVolume = [int]$line.Substring(4) / 100.0; "
            + "$player.Volume = $baseVolume * $fadeFactor "
            + "} elseif ($line.StartsWith('FADE_OUT|')) { "
            + "$fadeId = [long]$line.Substring(9); $fading = $true "
            + "} elseif ($line -eq 'RESUME') { "
            + "$fading = $false; $fadeFactor = 1.0; "
            + "if (!$playing) { $player.Open([Uri]::new($musicPath)) }; "
            + "$player.Volume = $baseVolume; $player.Play(); $playing = $true "
            + "} elseif ($line -eq 'STOP') { "
            + "$player.Stop(); $playing = $false; $fading = $false "
            + "} elseif ($line -eq 'QUIT') { break }; "
            + "} elseif ([ParkourInputQueue]::Lines.IsCompleted) { break }; "
            + "if ($fading) { "
            + "$fadeFactor = [Math]::Max(0.0, $fadeFactor - 0.05); "
            + "$player.Volume = $baseVolume * $fadeFactor; "
            + "if ($fadeFactor -le 0) { "
            + "$player.Stop(); $playing = $false; $fading = $false; "
            + "[Console]::Out.WriteLine('FADE_COMPLETE|' + $fadeId); [Console]::Out.Flush() "
            + "} "
            + "}; "
            + "if ($playing -and $player.NaturalDuration.HasTimeSpan "
            + "-and $player.Position -ge $player.NaturalDuration.TimeSpan) { "
            + "$player.Position = [TimeSpan]::Zero; $player.Play() "
            + "} "
            + "}; $player.Stop()";

    private int overallVolume = 100;
    private int musicVolume = 100;
    private int soundEffectVolume = 100;
    private Process playerProcess;
    private BufferedWriter playerInput;
    private File musicFile;
    private boolean fakerPreviewPlaying;
    private boolean previewFading;
    private long fadeGeneration;

    GameAudio() {
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                close();
            }
        }, "parkour-audio-shutdown"));
    }

    int getOverallVolume() {
        return overallVolume;
    }

    int getMusicVolume() {
        return musicVolume;
    }

    int getSoundEffectVolume() {
        return soundEffectVolume;
    }

    void setOverallVolume(int volume) throws IOException {
        overallVolume = clamp(volume);
        updateMusicVolume();
    }

    void setMusicVolume(int volume) throws IOException {
        musicVolume = clamp(volume);
        updateMusicVolume();
    }

    void setSoundEffectVolume(int volume) {
        soundEffectVolume = clamp(volume);
    }

    synchronized void playFakerPreview() throws IOException {
        ensurePlayer();
        if (fakerPreviewPlaying) {
            if (previewFading) {
                sendCommand("RESUME");
                fadeGeneration++;
                previewFading = false;
            }
            return;
        }
        sendVolume();
        sendCommand("PLAY|" + musicFile.getAbsolutePath());
        fakerPreviewPlaying = true;
    }

    synchronized void fadeOutFakerPreview() throws IOException {
        if (!fakerPreviewPlaying || previewFading) return;
        if (playerProcess == null || !playerProcess.isAlive()) {
            fakerPreviewPlaying = false;
            previewFading = false;
            return;
        }
        sendCommand("FADE_OUT|" + ++fadeGeneration);
        previewFading = true;
    }

    private void updateMusicVolume() throws IOException {
        if (playerProcess != null && playerProcess.isAlive()) sendVolume();
    }

    private void sendVolume() throws IOException {
        sendCommand("VOL|" + (overallVolume * musicVolume / 100));
    }

    private synchronized void ensurePlayer() throws IOException {
        if (playerProcess != null && playerProcess.isAlive()) return;
        if (!System.getProperty("os.name").toLowerCase().contains("windows")) {
            throw new IOException("Faker music preview requires Windows media playback support.");
        }

        if (musicFile == null) {
            musicFile = File.createTempFile("parkour-faker-", ".m4a");
            musicFile.deleteOnExit();
            try (InputStream music = GameAudio.class.getResourceAsStream("/music/faker_music.m4a")) {
                if (music == null) {
                    throw new IOException("Missing game resource: /music/faker_music.m4a");
                }
                Files.copy(music, musicFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }

        ProcessBuilder builder = new ProcessBuilder("powershell.exe", "-NoLogo", "-NoProfile",
                "-WindowStyle", "Hidden", "-STA", "-Command", POWERSHELL_SCRIPT);
        builder.redirectErrorStream(true);
        playerProcess = builder.start();
        final Process startedProcess = playerProcess;
        final LinkedBlockingQueue<String> startupOutput = new LinkedBlockingQueue<String>();
        Thread outputReader = new Thread(new Runnable() {
            @Override
            public void run() {
                try (BufferedReader output = new BufferedReader(
                        new InputStreamReader(startedProcess.getInputStream(), "UTF-8"))) {
                    String line;
                    boolean firstLine = true;
                    while ((line = output.readLine()) != null) {
                        if (firstLine) {
                            startupOutput.offer(line);
                            firstLine = false;
                        } else if (!handlePlayerOutput(line)) {
                            System.err.println("Faker music player: " + line);
                        }
                    }
                } catch (IOException exception) {
                    startupOutput.offer("ERROR: " + exception.getMessage());
                }
            }
        }, "parkour-audio-output");
        outputReader.setDaemon(true);
        outputReader.start();

        try {
            String ready = startupOutput.poll(5, TimeUnit.SECONDS);
            if (!"READY".equals(ready)) {
                stopPlayerProcess();
                throw new IOException("Could not initialize Windows media playback for Faker music preview."
                        + (ready == null ? "" : " " + ready));
            }
            playerInput = new BufferedWriter(new OutputStreamWriter(playerProcess.getOutputStream(), "UTF-8"));
            fakerPreviewPlaying = false;
            previewFading = false;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            stopPlayerProcess();
            throw new IOException("Interrupted while starting Faker music preview.", exception);
        }
    }

    private synchronized boolean handlePlayerOutput(String line) {
        String prefix = "FADE_COMPLETE|";
        if (!line.startsWith(prefix)) return false;
        if (previewFading && String.valueOf(fadeGeneration).equals(line.substring(prefix.length()))) {
            fakerPreviewPlaying = false;
            previewFading = false;
        }
        return true;
    }

    private synchronized void sendCommand(String command) throws IOException {
        if (playerProcess == null || !playerProcess.isAlive() || playerInput == null) {
            throw new IOException("Windows media playback is no longer available for Faker music preview.");
        }
        playerInput.write(command);
        playerInput.newLine();
        playerInput.flush();
    }

    private synchronized void close() {
        if (playerProcess == null) return;
        if (playerProcess.isAlive() && playerInput != null) {
            try {
                playerInput.write("QUIT");
                playerInput.newLine();
                playerInput.flush();
                playerProcess.waitFor(1, TimeUnit.SECONDS);
            } catch (IOException exception) {
                System.err.println("Could not stop the Faker music player: " + exception.getMessage());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        if (playerProcess.isAlive()) playerProcess.destroy();
    }

    private void stopPlayerProcess() {
        if (playerProcess != null) playerProcess.destroy();
        playerProcess = null;
        playerInput = null;
    }

    private int clamp(int volume) {
        return Math.max(0, Math.min(100, volume));
    }
}
