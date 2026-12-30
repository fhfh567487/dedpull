package dev.dexter.client;

public final class DexterSettings {
    // HUD
    public boolean hudEnabled = true, watermark = true, coordinates = true, fps = true;
    public boolean armorStatus = true, arrayList = true, potionEffects = true, keystrokes = false;
    public boolean crosshair = false, notifications = true, ping = true, speed = false;
    public boolean biome = false, direction = false, clock = false, durability = true;

    // Visual modules, ordered as they appear in the menu
    public boolean fullBright = false, gamma = false, entityEsp = false, itemEsp = false;
    public boolean blockEsp = false, tracers = false, nametags = false, entityOutline = false;
    public boolean damageTint = true, hitParticles = true, worldParticles = false, weatherVisual = true;
    public boolean customSky = false, timeChanger = false, fog = true, chunkBorders = false;
    public boolean blockHighlights = true, selectionBox = true, handAnimations = true, viewModel = false;
    public boolean motionBlur = false, cameraShake = false, zoom = false, thirdPerson = false;
    public boolean inventoryBlur = true, menuBlur = true, glow = true, particles = false;
    public boolean smoothAnimations = true, compactMode = false, shadows = true, roundedPanels = true;

    public int accent = 0xFF9B72FF;
    public int glowStrength = 65, animationSpeed = 60, gammaLevel = 75, zoomLevel = 50;
}
