package larp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class LarpClient implements ClientModInitializer {
  private boolean flew, bright;

  @Override
  public void onInitializeClient() {
    KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
        "key.larpclient.menu", InputConstants.Type.KEYSYM,
        InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));

    HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("larpclient", "hud"), (g, delta) -> {
      var font = Minecraft.getInstance().font;
      g.drawString(font, "Larp Client", 4, 4, 0xFF55FFAA);
      int y = 16;
      for (Module m : Module.values()) {
        if (m.on) { g.drawString(font, m.label, 4, y, 0xFFFFFFFF); y += 10; }
      }
    });

    Spotify.start();
    HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("larpclient", "spotify"), (g, delta) -> {
      String song = Spotify.title;
      // Paused or idle, the window is just called "Spotify ..."
      if (!Module.SPOTIFY.on || song.isEmpty() || song.startsWith("Spotify")) return;
      var font = Minecraft.getInstance().font;
      String[] parts = song.split(" - ", 2);
      String track = parts.length == 2 ? parts[1] : song;
      String artist = parts.length == 2 ? parts[0] : "";
      int w = Math.max(font.width(track), font.width(artist)) + 12;
      int x = g.guiWidth() - w - 4;
      g.fill(x, 4, x + w, 30, 0xB0101010);
      g.fill(x, 4, x + 2, 30, 0xFF1DB954);
      g.drawString(font, track, x + 7, 8, 0xFFFFFFFF);
      g.drawString(font, artist, x + 7, 19, 0xFFAAAAAA);
    });

    ClientTickEvents.END_CLIENT_TICK.register(mc -> {
      while (menu.consumeClick()) mc.setScreen(new ClickGui());
      if (mc.player != null && mc.level != null) tick(mc, mc.player);
    });
  }

  private void tick(Minecraft mc, LocalPlayer p) {
    if (Module.SPRINT.on && p.zza > 0) p.setSprinting(true);

    if (Module.FLY.on) {
      p.getAbilities().mayfly = true;
      flew = true;
    } else if (flew) {
      p.getAbilities().mayfly = p.isCreative() || p.isSpectator();
      if (!p.getAbilities().mayfly) p.getAbilities().flying = false;
      flew = false;
    }

    if (Module.SPEED.on && p.onGround() && p.zza > 0) {
      Vec3 look = Vec3.directionFromRotation(0, p.getYRot()).scale(0.4);
      p.setDeltaMovement(look.x, p.getDeltaMovement().y, look.z);
    }

    if (Module.FULLBRIGHT.on) {
      p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
      bright = true;
    } else if (bright) {
      p.removeEffect(MobEffects.NIGHT_VISION);
      bright = false;
    }

    if (Module.KILLAURA.on && p.getAttackStrengthScale(0) >= 1) {
      for (Entity e : mc.level.entitiesForRendering()) {
        if (e != p && e instanceof LivingEntity t && t.isAlive() && p.distanceTo(t) <= 3) {
          mc.gameMode.attack(p, t);
          p.swing(InteractionHand.MAIN_HAND);
          break;
        }
      }
    }
  }
}
