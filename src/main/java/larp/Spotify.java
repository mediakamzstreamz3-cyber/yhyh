package larp;

import java.nio.charset.StandardCharsets;

/** Reads the Spotify desktop window title (Windows only). */
public final class Spotify {
  public static volatile String title = "";

  public static void start() {
    if (!System.getProperty("os.name").startsWith("Windows")) return;
    Thread t = new Thread(() -> {
      while (true) {
        try {
          if (Module.SPOTIFY.on) title = read();
          Thread.sleep(3000);
        } catch (InterruptedException e) {
          return;
        } catch (Exception e) {
          title = "";
        }
      }
    }, "larp-spotify");
    t.setDaemon(true);
    t.start();
  }

  private static String read() throws Exception {
    Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command",
        "[Console]::OutputEncoding=[Text.Encoding]::UTF8; "
        + "Get-Process Spotify -ErrorAction SilentlyContinue | "
        + "Where-Object MainWindowTitle | ForEach-Object MainWindowTitle").start();
    String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
    p.waitFor();
    return out;
  }
}
