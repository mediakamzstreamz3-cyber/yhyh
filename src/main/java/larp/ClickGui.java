package larp;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGui extends Screen {
  public ClickGui() { super(Component.literal("Larp Client")); }

  @Override
  protected void init() {
    Map<String, Integer> rows = new HashMap<>();
    for (Module m : Module.values()) {
      int col = m.tab.equals("Combat") ? 0 : m.tab.equals("Movement") ? 1 : 2;
      int row = rows.merge(m.tab, 1, Integer::sum);
      addRenderableWidget(Button.builder(label(m), b -> {
        m.on = !m.on;
        b.setMessage(label(m));
      }).bounds(width / 2 - 155 + col * 105, 40 + row * 24, 100, 20).build());
    }
  }

  private static Component label(Module m) {
    return Component.literal((m.on ? "§a" : "§7") + m.label);
  }

  @Override
  public boolean isPauseScreen() { return false; }
}
