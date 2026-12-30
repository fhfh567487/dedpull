package dev.dexter.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class DexterClient implements ClientModInitializer {
    public static final String MOD_ID = "dexter";
    public static final DexterSettings SETTINGS = new DexterSettings();
    private static final Map<String, KeyBinding> MODULE_BINDS = new LinkedHashMap<>();
    private static final Map<String, String> MODULE_LABELS = new LinkedHashMap<>();
    private static final Map<String, Integer> BIND_CODES = new LinkedHashMap<>();
    private static final Path CONFIG = Path.of("config", "dexter-client.properties");
    private static KeyBinding openGuiKey;
    private static Double originalGamma;
    private static Integer originalFov;
    private static Perspective originalPerspective;
    private static boolean perspectiveApplied;

    static {
        String[] keys = {"fullBright","gamma","entityEsp","itemEsp","blockEsp","tracers","nametags","entityOutline",
            "damageTint","hitParticles","worldParticles","weatherVisual","customSky","timeChanger","fog","chunkBorders",
            "blockHighlights","selectionBox","handAnimations","viewModel","motionBlur","cameraShake","zoom","thirdPerson",
            "hudEnabled","watermark","coordinates","fps","armorStatus","arrayList","potionEffects","keystrokes",
            "crosshair","notifications","ping","speed","biome","direction","clock","durability",
            "inventoryBlur","menuBlur","glow","particles","smoothAnimations","compactMode","shadows","roundedPanels"};
        for(String key:keys) MODULE_LABELS.put(key,key);
    }

    @Override public void onInitializeClient() {
        loadConfig();
        var category=KeyBinding.Category.create(Identifier.of(MOD_ID,"main"));
        openGuiKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.dexter.open_gui",
                InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_RIGHT_SHIFT,category));
        for(String key:MODULE_LABELS.keySet()) {
            int code=readBind(key);
            BIND_CODES.put(key,code);
            KeyBinding binding=KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.dexter.module."+key,InputUtil.Type.KEYSYM,code,category));
            MODULE_BINDS.put(key,binding);
        }
        HudRenderer.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while(openGuiKey.wasPressed()) {
                if(client.currentScreen==null) client.setScreen(new DexterClickGuiScreen());
                else if(client.currentScreen instanceof DexterClickGuiScreen) client.setScreen(null);
            }
            for(var entry:MODULE_BINDS.entrySet()) {
                while(entry.getValue().wasPressed()) {
                    toggleSetting(entry.getKey());
                    saveConfig();
                }
            }
            if(client.player!=null) {
                boolean bright=SETTINGS.fullBright||SETTINGS.gamma;
                if(bright){
                    if(originalGamma==null) originalGamma=client.options.getGamma().getValue();
                    client.options.getGamma().setValue(SETTINGS.fullBright?1.0:Math.max(0.0,Math.min(1.0,SETTINGS.gammaLevel/100.0)));
                }else if(originalGamma!=null){
                    client.options.getGamma().setValue(originalGamma);
                    originalGamma=null;
                }
                if(SETTINGS.zoom){
                    if(originalFov==null) originalFov=client.options.getFov().getValue();
                    client.options.getFov().setValue(Math.max(10,Math.min(110,SETTINGS.zoomLevel)));
                }else if(originalFov!=null){
                    client.options.getFov().setValue(originalFov);
                    originalFov=null;
                }
                if(SETTINGS.thirdPerson&&!perspectiveApplied){
                    originalPerspective=client.options.getPerspective();
                    client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
                    perspectiveApplied=true;
                }else if(!SETTINGS.thirdPerson&&perspectiveApplied){
                    if(originalPerspective!=null)client.options.setPerspective(originalPerspective);
                    originalPerspective=null;
                    perspectiveApplied=false;
                }
            }
        });
    }

    public static Map<String,KeyBinding> moduleBindings(){ return MODULE_BINDS; }
    public static int bindingCode(String key){ return BIND_CODES.getOrDefault(key,GLFW.GLFW_KEY_UNKNOWN); }
    public static void setBinding(String key,int keyCode,int scanCode){
        KeyBinding b=MODULE_BINDS.get(key);
        if(b==null)return;
        b.setBoundKey(InputUtil.fromKeyCode(new net.minecraft.client.input.KeyInput(keyCode,scanCode,0)));
        BIND_CODES.put(key,keyCode);
        KeyBinding.updateKeysByCode();
        saveConfig();
    }
    public static String keyName(String key){
        KeyBinding b=MODULE_BINDS.get(key);
        return b==null?"NONE":b.getBoundKeyLocalizedText().getString();
    }
    public static void toggleSetting(String key){
        try {
            var f=SETTINGS.getClass().getField(key);
            if(f.getType()==boolean.class) f.setBoolean(SETTINGS,!f.getBoolean(SETTINGS));
        } catch(ReflectiveOperationException ignored){}
    }
    public static void saveConfig(){
        try{
            Files.createDirectories(CONFIG.getParent());
            Properties p=new Properties();
            SETTINGS.store(p);
            for(var e:MODULE_BINDS.entrySet()) p.setProperty("bind."+e.getKey(),Integer.toString(BIND_CODES.getOrDefault(e.getKey(),GLFW.GLFW_KEY_UNKNOWN)));
            try(Writer w=Files.newBufferedWriter(CONFIG)){p.store(w,"Professional Dexter Client settings");}
        }catch(IOException ignored){}
    }
    private static void loadConfig(){
        if(!Files.exists(CONFIG))return;
        Properties p=new Properties();
        try(Reader r=Files.newBufferedReader(CONFIG)){p.load(r);SETTINGS.load(p);}catch(IOException ignored){}
    }
    private static int readBind(String key){
        if(!Files.exists(CONFIG))return GLFW.GLFW_KEY_UNKNOWN;
        Properties p=new Properties();
        try(Reader r=Files.newBufferedReader(CONFIG)){p.load(r);return Integer.parseInt(p.getProperty("bind."+key,Integer.toString(GLFW.GLFW_KEY_UNKNOWN)));}
        catch(Exception ignored){return GLFW.GLFW_KEY_UNKNOWN;}
    }
    public static Identifier id(String path){return Identifier.of(MOD_ID,path);}
}
