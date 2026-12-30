package dev.dexter.client;

import java.lang.reflect.Field;
import java.util.Properties;

public final class DexterSettings {
    public boolean hudEnabled = true, watermark = true, coordinates = true, fps = true;
    public boolean armorStatus = true, arrayList = true, potionEffects = true, keystrokes = false;
    public boolean crosshair = false, notifications = true, ping = true, speed = false;
    public boolean biome = false, direction = false, clock = false, durability = true;

    public boolean fullBright = false, gamma = false, entityEsp = false, itemEsp = false;
    public boolean blockEsp = false, tracers = false, nametags = false, entityOutline = false;
    public boolean damageTint = true, hitParticles = true, worldParticles = false, weatherVisual = true;
    public boolean customSky = false, timeChanger = false, fog = true, chunkBorders = false;
    public boolean blockHighlights = true, selectionBox = true, handAnimations = true, viewModel = false;
    public boolean motionBlur = false, cameraShake = false, zoom = false, thirdPerson = false;
    public boolean inventoryBlur = true, menuBlur = true, glow = true, particles = false;
    public boolean smoothAnimations = true, compactMode = false, shadows = true, roundedPanels = true;

    // Per-module values exposed in each module's settings panel.
    public int gammaLevel = 85, zoomLevel = 35, espRange = 64, tracerWidth = 2;
    public int particleAmount = 50, animationSpeed = 60, glowStrength = 65;
    public int viewModelX = 50, viewModelY = 50, viewModelZ = 50;
    public int accent = 0xFF9B72FF;

    public void load(Properties p) {
        for (Field f : getClass().getFields()) {
            try {
                String v=p.getProperty(f.getName());
                if(v==null) continue;
                if(f.getType()==boolean.class) f.setBoolean(this,Boolean.parseBoolean(v));
                else if(f.getType()==int.class) f.setInt(this,Integer.parseInt(v));
            } catch (ReflectiveOperationException | NumberFormatException ignored) {}
        }
    }
    public void store(Properties p) {
        for (Field f : getClass().getFields()) {
            try { if(f.getType()==boolean.class || f.getType()==int.class) p.setProperty(f.getName(),String.valueOf(f.get(this))); }
            catch (ReflectiveOperationException ignored) {}
        }
    }
}
