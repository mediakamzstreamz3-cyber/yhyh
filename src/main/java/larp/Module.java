package larp;

public enum Module {
  KILLAURA("Combat", "KillAura"),
  FLY("Movement", "Fly"),
  SPEED("Movement", "Speed"),
  SPRINT("Movement", "AutoSprint"),
  ESP("Visuals", "ESP"),
  FULLBRIGHT("Visuals", "Fullbright"),
  SPOTIFY("Visuals", "Spotify HUD");

  public final String tab, label;
  public boolean on;
  Module(String tab, String label) { this.tab = tab; this.label = label; }
}
