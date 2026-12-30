package dev.dexter.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;

public final class DexterClickGuiScreen extends Screen {
    private static final int BG = 0xF20A0B11, CARD = 0xE51A1D29;
    private static final int MUTED = 0xFF85899B, WHITE = 0xFFF2F1F7;
    private static final String[] TABS = {"Modules", "HUD", "Effects", "Theme", "Module settings"};
    private static final String[] MODULES = {
        "Fullbright","Gamma control","Entity ESP","Item ESP","Block ESP","Tracers","Nametags",
        "Entity outline","Damage tint","Hit particles","World particles","Weather visuals",
        "Custom sky","Time changer","Fog control","Chunk borders","Block highlights","Selection box",
        "Hand animations","View model","Motion blur","Camera shake","Zoom","Third person"
    };
    private static final String[] MODULE_KEYS = {
        "fullBright","gamma","entityEsp","itemEsp","blockEsp","tracers","nametags",
        "entityOutline","damageTint","hitParticles","worldParticles","weatherVisual",
        "customSky","timeChanger","fog","chunkBorders","blockHighlights","selectionBox",
        "handAnimations","viewModel","motionBlur","cameraShake","zoom","thirdPerson"
    };
    private static final String[] MODULE_DESC = {
        "Increase world brightness","Adjust brightness level","Highlight living entities","Highlight dropped items",
        "Highlight selected blocks","Draw lines to targets","Show styled entity names","Outline entity silhouettes",
        "Tint screen on damage","Particles on hit events","Ambient world particles","Visual weather adjustments",
        "Replace the sky appearance","Change client-side time of day","Adjust distance fog","Show chunk boundaries",
        "Highlight selected block types","Style the targeted block box","Smooth first-person hand motion",
        "Adjust held-item position","Camera motion trail effect","Subtle camera movement effects","Toggle a zoom lens","Change camera perspective"
    };
    private int tab, x, y, w, h, scroll;
    private long openedAt;
    private boolean draggingGlow, draggingSpeed, draggingGamma, draggingZoom;
    private String selectedModule = "fullBright";
    private boolean waitingForBind;

    public DexterClickGuiScreen() { super(Text.literal("Professional Dexter Client")); }

    @Override protected void init() {
        w = Math.max(360, Math.min(760, width - 24));
        h = Math.max(280, Math.min(500, height - 24));
        x = (width - w) / 2; y = (height - h) / 2;
        openedAt = System.currentTimeMillis();
        clampScroll();
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0,0,width,height,0xA9000000,0xD9000000);
        long elapsed = System.currentTimeMillis()-openedAt;
        float raw = Math.min(1f, elapsed / (float)Math.max(80,500-DexterClient.SETTINGS.animationSpeed*4));
        float a = DexterClient.SETTINGS.smoothAnimations ? raw*raw*(3-2*raw) : 1f;
        int py = y+(int)((1-a)*8);
        if (DexterClient.SETTINGS.glow) {
            int alpha=Math.max(8,DexterClient.SETTINGS.glowStrength*2);
            int color=(alpha<<24)|(DexterClient.SETTINGS.accent&0xFFFFFF);
            for(int i=7;i>=1;i--) rounded(c,x-i*2,py-i,w+i*4,h+i*2,18+i,color);
        }
        if(DexterClient.SETTINGS.particles) {
            long t=System.currentTimeMillis()/35L;
            for(int i=0;i<18;i++){
                int px=x+12+Math.floorMod((int)(i*97+t*(i%3+1)),Math.max(1,w-24));
                int yy=py+8+Math.floorMod((int)(i*53+t*(i%4+1)),Math.max(1,h-16));
                c.fill(px,yy,px+2,yy+2,0x558F82B8);
            }
        }
        shadow(c,x,py,w,h); rounded(c,x,py,w,h,12,BG);
        rounded(c,x+1,py+1,w-2,h-2,11,0xFF10131C);
        rounded(c,x+1,py+1,4,h-2,2,DexterClient.SETTINGS.accent);
        c.drawTextWithShadow(textRenderer,"D",x+22,py+17,DexterClient.SETTINGS.accent);
        c.drawTextWithShadow(textRenderer,"DEXTER",x+39,py+15,WHITE);
        c.drawText(textRenderer,"CLIENT  /  VISUAL EDITION",x+39,py+29,MUTED,false);
        c.fill(x+18,py+48,x+w-18,py+49,0x263D4050);

        int nx=x+16, ny=py+66;
        c.drawText(textRenderer,"WORKSPACE",nx+8,ny-13,0xFF666B7C,false);
        for(int i=0;i<TABS.length;i++){
            int by=ny+i*36; boolean selected=tab==i;
            if(selected){rounded(c,nx,by,128,29,6,0xFF29243A);rounded(c,nx,by+5,3,19,1,DexterClient.SETTINGS.accent);}
            else if(inside(mx,my,nx,by,128,29)) rounded(c,nx,by,128,29,6,0xFF20232E);
            c.drawTextWithShadow(textRenderer,tabGlyph(i),nx+10,by+10,selected?DexterClient.SETTINGS.accent:MUTED);
            c.drawText(textRenderer,TABS[i],nx+29,by+10,selected?WHITE:0xFFB6B8C4,false);
        }
        int fy=py+h-58;
        rounded(c,nx,fy,128,42,7,0xFF171A24); rounded(c,nx+8,fy+8,25,25,7,0xFF302744);
        c.drawTextWithShadow(textRenderer,"D",nx+17,fy+16,DexterClient.SETTINGS.accent);
        c.drawText(textRenderer,"LOCAL PROFILE",nx+40,fy+10,WHITE,false);
        c.drawText(textRenderer,"Fabric 1.21.11",nx+40,fy+23,MUTED,false);

        int cx=x+164, cw=w-184;
        c.drawTextWithShadow(textRenderer,pageTitle(),cx,py+68,WHITE);
        c.drawText(textRenderer,pageSubtitle(),cx,py+83,MUTED,false);
        c.drawText(textRenderer,"RIGHT SHIFT",x+w-100,py+17,0xFF777B8B,false);
        rounded(c,x+w-29,py+13,14,14,4,0xFF252936);
        c.drawText(textRenderer,"×",x+w-25,py+16,WHITE,false);
        int top=py+108, bottom=py+h-39;
        switch(tab){
            case 0 -> renderModuleList(c,cx,top,cw,bottom,mx,my);
            case 1 -> renderHud(c,cx,top,cw,mx,my);
            case 2 -> renderEffects(c,cx,top,cw,mx,my);
            case 3 -> renderTheme(c,cx,top,cw);
            case 4 -> renderModuleSettings(c,cx,top,cw);
        }
        c.fill(cx,py+h-31,x+w-18,py+h-30,0x263D4050);
        c.drawText(textRenderer,"PROFESSIONAL DEXTER CLIENT",cx,py+h-20,0xFF686D7D,false);
        c.drawText(textRenderer,"VISUAL BUILD  •  0.3",x+w-111,py+h-20,0xFF686D7D,false);
        super.render(c,mx,my,delta);
    }

    private void renderModuleList(DrawContext c,int cx,int top,int cw,int bottom,int mx,int my){
        c.drawText(textRenderer,"VISUAL MODULES  ·  "+MODULES.length+" ITEMS",cx,top-12,MUTED,false);
        int rowH=43, visible=Math.max(1,(bottom-top)/rowH);
        int max=Math.max(0,MODULES.length-visible);
        scroll=Math.max(0,Math.min(scroll,max));
        for(int n=scroll;n<Math.min(MODULES.length,scroll+visible+1);n++){
            int yy=top+(n-scroll)*rowH;
            if(yy+39>bottom) break;
            boolean on=get(MODULE_KEYS[n]), hover=inside(mx,my,cx,yy,cw,38);
            rounded(c,cx,yy,cw,38,7,hover?0xFF252A38:CARD);
            c.fill(cx+1,yy+1,cx+3,yy+37,on?DexterClient.SETTINGS.accent:0xFF353947);
            c.drawTextWithShadow(textRenderer,MODULES[n],cx+12,yy+6,WHITE);
            c.drawText(textRenderer,MODULE_DESC[n],cx+12,yy+21,MUTED,false);
            toggle(c,cx+cw-47,yy+9,on);
            bindButton(c,cx+cw-112,yy+8,MODULE_KEYS[n],mx,my);
            settingsButton(c,cx+cw-143,yy+8,mx,my);
        }
        if(max>0){
            int trackX=cx+cw-3, trackH=bottom-top;
            rounded(c,trackX,top,3,trackH,2,0xFF292D39);
            int thumbH=Math.max(24,trackH*visible/MODULES.length);
            int thumbY=top+(trackH-thumbH)*scroll/max;
            rounded(c,trackX,thumbY,3,thumbH,2,DexterClient.SETTINGS.accent);
        }
    }

    private void renderHud(DrawContext c,int cx,int top,int cw,int mx,int my){
        String[] names={"HUD Overlay","Watermark","Coordinates","FPS Counter","Armor Status","Array List","Potion Effects","Keystrokes","Custom Crosshair","Notifications","Ping","Speed","Biome","Direction","Clock","Durability"};
        String[] keys={"hudEnabled","watermark","coordinates","fps","armorStatus","arrayList","potionEffects","keystrokes","crosshair","notifications","ping","speed","biome","direction","clock","durability"};
        String[] desc={"Master switch for HUD","Client branding","Player XYZ position","Live frame rate","Armor value","Enabled visual modules","Active potion effects","Keyboard and mouse display","Styled crosshair","On-screen notifications","Network latency","Movement speed","Current biome","Facing direction","Local game time","Held item durability"};
        renderSimpleList(c,cx,top,cw,mx,my,names,keys,desc);
    }
    private void renderEffects(DrawContext c,int cx,int top,int cw,int mx,int my){
        String[] names={"Inventory blur","Menu blur","Glow effects","Ambient particles","Smooth animations","Compact layout","Panel shadows","Rounded panels","Glow intensity","Animation speed"};
        String[] keys={"inventoryBlur","menuBlur","glow","particles","smoothAnimations","compactMode","shadows","roundedPanels"};
        String[] desc={"Blur behind inventory screens","Blur behind menus","Accent lighting around panels","Floating background particles","Ease transitions and hover states","Reduce interface spacing","Soft panel depth","Rounded card corners"};
        int bottom=y+h-39,rowH=43,visible=Math.max(1,(bottom-top)/rowH),max=Math.max(0,names.length-visible);
        scroll=Math.max(0,Math.min(scroll,max));
        for(int n=scroll;n<Math.min(names.length,scroll+visible+1);n++){
            int yy=top+(n-scroll)*rowH;if(yy+38>bottom)break;
            if(n<8){
                rounded(c,cx,yy,cw,38,7,inside(mx,my,cx,yy,cw,38)?0xFF252A38:CARD);
                c.drawTextWithShadow(textRenderer,names[n],cx+12,yy+6,WHITE);
                c.drawText(textRenderer,desc[n],cx+12,yy+21,MUTED,false);
                toggle(c,cx+cw-47,yy+9,get(keys[n]));
                bindButton(c,cx+cw-112,yy+8,keys[n],mx,my);
                settingsButton(c,cx+cw-143,yy+8,mx,my);
            }else if(n==8) slider(c,cx,yy,cw,names[n],DexterClient.SETTINGS.glowStrength);
            else slider(c,cx,yy,cw,names[n],DexterClient.SETTINGS.animationSpeed);
        }
    }
    private void renderSimpleList(DrawContext c,int cx,int top,int cw,int mx,int my,String[] names,String[] keys,String[] desc){
        int bottom=y+h-39, rowH=43, visible=Math.max(1,(bottom-top)/rowH);
        int max=Math.max(0,names.length-visible); scroll=Math.max(0,Math.min(scroll,max));
        for(int n=scroll;n<Math.min(names.length,scroll+visible+1);n++){
            int yy=top+(n-scroll)*rowH; if(yy+38>bottom)break;
            boolean on=get(keys[n]);
            rounded(c,cx,yy,cw,38,7,inside(mx,my,cx,yy,cw,38)?0xFF252A38:CARD);
            c.drawTextWithShadow(textRenderer,names[n],cx+12,yy+6,WHITE);
            c.drawText(textRenderer,desc[n],cx+12,yy+21,MUTED,false);
            toggle(c,cx+cw-47,yy+9,on);
            bindButton(c,cx+cw-112,yy+8,keys[n],mx,my);
            settingsButton(c,cx+cw-143,yy+8,mx,my);
        }
    }
    private void renderTheme(DrawContext c,int cx,int cy,int cw){
        c.drawText(textRenderer,"ACCENT COLOR",cx,cy,MUTED,false);
        int[] colors={0xFF9B72FF,0xFF65A9FF,0xFF55D6B0,0xFFFFB45E,0xFFFF6F91,0xFFE7E9F2};
        String[] names={"Violet","Blue","Mint","Amber","Rose","Ice"};
        int cell=Math.max(48,cw/6);
        for(int i=0;i<colors.length;i++){
            int bx=cx+i*cell; boolean selected=DexterClient.SETTINGS.accent==colors[i];
            rounded(c,bx,cy+24,42,42,9,0xFF242735);rounded(c,bx+5,cy+29,32,32,7,colors[i]);
            if(selected){c.fill(bx+15,cy+39,bx+27,cy+41,0xFFFFFFFF);c.fill(bx+20,cy+35,bx+22,cy+45,0xFFFFFFFF);}
            c.drawText(textRenderer,names[i],bx-1,cy+74,selected?WHITE:MUTED,false);
        }
        rounded(c,cx,cy+112,cw,106,9,CARD);
        c.drawTextWithShadow(textRenderer,"LIVE PREVIEW",cx+14,cy+126,WHITE);
        c.drawText(textRenderer,"Selected accent is used across the client UI.",cx+14,cy+143,MUTED,false);
        rounded(c,cx+14,cy+165,cw-28,35,7,0xFF252936);
        rounded(c,cx+23,cy+174,18,18,5,DexterClient.SETTINGS.accent);
        c.drawText(textRenderer,"Dexter visual system",cx+51,cy+180,WHITE,false);
    }

    private boolean get(String k){var s=DexterClient.SETTINGS;return switch(k){
        case "fullBright"->s.fullBright;case "gamma"->s.gamma;case "entityEsp"->s.entityEsp;case "itemEsp"->s.itemEsp;
        case "blockEsp"->s.blockEsp;case "tracers"->s.tracers;case "nametags"->s.nametags;case "entityOutline"->s.entityOutline;
        case "damageTint"->s.damageTint;case "hitParticles"->s.hitParticles;case "worldParticles"->s.worldParticles;case "weatherVisual"->s.weatherVisual;
        case "customSky"->s.customSky;case "timeChanger"->s.timeChanger;case "fog"->s.fog;case "chunkBorders"->s.chunkBorders;
        case "blockHighlights"->s.blockHighlights;case "selectionBox"->s.selectionBox;case "handAnimations"->s.handAnimations;case "viewModel"->s.viewModel;
        case "motionBlur"->s.motionBlur;case "cameraShake"->s.cameraShake;case "zoom"->s.zoom;case "thirdPerson"->s.thirdPerson;
        case "hudEnabled"->s.hudEnabled;case "watermark"->s.watermark;case "coordinates"->s.coordinates;case "fps"->s.fps;
        case "armorStatus"->s.armorStatus;case "arrayList"->s.arrayList;case "potionEffects"->s.potionEffects;case "keystrokes"->s.keystrokes;
        case "crosshair"->s.crosshair;case "notifications"->s.notifications;case "ping"->s.ping;case "speed"->s.speed;
        case "biome"->s.biome;case "direction"->s.direction;case "clock"->s.clock;case "durability"->s.durability;
        case "inventoryBlur"->s.inventoryBlur;case "menuBlur"->s.menuBlur;case "glow"->s.glow;case "particles"->s.particles;
        case "smoothAnimations"->s.smoothAnimations;case "compactMode"->s.compactMode;case "shadows"->s.shadows;case "roundedPanels"->s.roundedPanels;
        default->false;};}
    private void toggleKey(String k){var s=DexterClient.SETTINGS;switch(k){
        case "fullBright"->s.fullBright=!s.fullBright;case "gamma"->s.gamma=!s.gamma;case "entityEsp"->s.entityEsp=!s.entityEsp;case "itemEsp"->s.itemEsp=!s.itemEsp;
        case "blockEsp"->s.blockEsp=!s.blockEsp;case "tracers"->s.tracers=!s.tracers;case "nametags"->s.nametags=!s.nametags;case "entityOutline"->s.entityOutline=!s.entityOutline;
        case "damageTint"->s.damageTint=!s.damageTint;case "hitParticles"->s.hitParticles=!s.hitParticles;case "worldParticles"->s.worldParticles=!s.worldParticles;case "weatherVisual"->s.weatherVisual=!s.weatherVisual;
        case "customSky"->s.customSky=!s.customSky;case "timeChanger"->s.timeChanger=!s.timeChanger;case "fog"->s.fog=!s.fog;case "chunkBorders"->s.chunkBorders=!s.chunkBorders;
        case "blockHighlights"->s.blockHighlights=!s.blockHighlights;case "selectionBox"->s.selectionBox=!s.selectionBox;case "handAnimations"->s.handAnimations=!s.handAnimations;case "viewModel"->s.viewModel=!s.viewModel;
        case "motionBlur"->s.motionBlur=!s.motionBlur;case "cameraShake"->s.cameraShake=!s.cameraShake;case "zoom"->s.zoom=!s.zoom;case "thirdPerson"->s.thirdPerson=!s.thirdPerson;
        case "hudEnabled"->s.hudEnabled=!s.hudEnabled;case "watermark"->s.watermark=!s.watermark;case "coordinates"->s.coordinates=!s.coordinates;case "fps"->s.fps=!s.fps;
        case "armorStatus"->s.armorStatus=!s.armorStatus;case "arrayList"->s.arrayList=!s.arrayList;case "potionEffects"->s.potionEffects=!s.potionEffects;case "keystrokes"->s.keystrokes=!s.keystrokes;
        case "crosshair"->s.crosshair=!s.crosshair;case "notifications"->s.notifications=!s.notifications;case "ping"->s.ping=!s.ping;case "speed"->s.speed=!s.speed;
        case "biome"->s.biome=!s.biome;case "direction"->s.direction=!s.direction;case "clock"->s.clock=!s.clock;case "durability"->s.durability=!s.durability;
        case "inventoryBlur"->s.inventoryBlur=!s.inventoryBlur;case "menuBlur"->s.menuBlur=!s.menuBlur;case "glow"->s.glow=!s.glow;case "particles"->s.particles=!s.particles;
        case "smoothAnimations"->s.smoothAnimations=!s.smoothAnimations;case "compactMode"->s.compactMode=!s.compactMode;case "shadows"->s.shadows=!s.shadows;case "roundedPanels"->s.roundedPanels=!s.roundedPanels;
    }}
    private void slider(DrawContext c,int xx,int yy,int ww,String label,int value){
        rounded(c,xx,yy,ww,38,7,CARD);c.drawText(textRenderer,label,xx+12,yy+6,WHITE,false);
        c.drawText(textRenderer,value+"%",xx+ww-42,yy+6,DexterClient.SETTINGS.accent,false);
        int sx=xx+12,sw=ww-24;rounded(c,sx,yy+25,sw,4,2,0xFF343846);
        rounded(c,sx,yy+25,Math.max(4,sw*value/100),4,2,DexterClient.SETTINGS.accent);
    }
    private void toggle(DrawContext c,int xx,int yy,boolean on){rounded(c,xx,yy,36,20,10,on?DexterClient.SETTINGS.accent:0xFF3A3E4C);rounded(c,on?xx+19:xx+3,yy+3,14,14,7,0xFFF7F5FC);}
    private void shadow(DrawContext c,int xx,int yy,int ww,int hh){for(int i=8;i>=1;i--)rounded(c,xx-i,yy-i/2,ww+i*2,hh+i,14+i,Math.max(3,17-i)<<24);}
    private void rounded(DrawContext c,int xx,int yy,int ww,int hh,int r,int color){
        int rr=Math.max(0,Math.min(r,Math.min(ww,hh)/2));if(rr==0){c.fill(xx,yy,xx+ww,yy+hh,color);return;}
        for(int row=0;row<hh;row++){int inset=0;if(row<rr){double d=rr-row-.5;inset=rr-(int)Math.sqrt(Math.max(0,rr*rr-d*d));}
        else if(row>=hh-rr){double d=row-(hh-rr)+.5;inset=rr-(int)Math.sqrt(Math.max(0,rr*rr-d*d));}
        c.fill(xx+inset,yy+row,xx+ww-inset,yy+row+1,color);}
    }
    private boolean inside(double mx,double my,int xx,int yy,int ww,int hh){return mx>=xx&&mx<=xx+ww&&my>=yy&&my<=yy+hh;}
    private String tabGlyph(int i){return switch(i){case 0->"✦";case 1->"▦";case 2->"◈";default->"◉";};}
    private String pageTitle(){return switch(tab){case 0->"Visual modules";case 1->"HUD elements";case 2->"Interface effects";default->"Appearance";};}
    private String pageSubtitle(){return switch(tab){case 0->"Visual features, listed from top to bottom.";case 1->"Choose what information appears on screen.";case 2->"Tune motion, lighting and interface density.";default->"Make the Dexter visual identity yours.";};}
    private void clampScroll(){scroll=Math.max(0,Math.min(scroll,tab==0?MODULES.length:16));}
    @Override public boolean mouseClicked(Click click,boolean doubled){
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        double mx=click.x(),my=click.y();
        if(inside(mx,my,x+w-34,y+8,25,25)){close();return true;}
        if(waitingForBind) return true;
        int nx=x+16,ny=y+66;for(int i=0;i<TABS.length;i++)if(inside(mx,my,nx,ny+i*36,128,29)){tab=i;scroll=0;return true;}
        if(tab==4){handleModuleSettingsClick(mx,my);return true;}
        int cx=x+164,cw=w-184,top=y+108,bottom=y+h-39;
        if(tab==0||tab==1||tab==2){
            String[] keys=tab==0?MODULE_KEYS:tab==1?new String[]{"hudEnabled","watermark","coordinates","fps","armorStatus","arrayList","potionEffects","keystrokes","crosshair","notifications","ping","speed","biome","direction","clock","durability"}:
                new String[]{"inventoryBlur","menuBlur","glow","particles","smoothAnimations","compactMode","shadows","roundedPanels"};
            int rowH=43,visible=Math.max(1,(bottom-top)/rowH),max=Math.max(0,keys.length-visible);
            if(inside(mx,my,cx,top,cw,bottom-top)){
                int idx=scroll+(int)((my-top)/rowH);
                if(idx>=0&&idx<keys.length){
                    int rowY=top+(idx-scroll)*rowH;
                    if(tab!=2 || idx<8){
                        if(inside(mx,my,cx+cw-112,rowY+8,60,22)){selectedModule=keys[idx];waitingForBind=true;return true;}
                        if(inside(mx,my,cx+cw-143,rowY+8,25,22)){selectedModule=keys[idx];tab=4;scroll=0;return true;}
                    }
                    if(mx<cx+cw-150 || inside(mx,my,cx+cw-47,rowY+9,36,20)){toggleKey(keys[idx]);DexterClient.saveConfig();return true;}
                }
            }
            if(tab==2){
                int idx=scroll+(int)((my-top)/43);
                if(idx==8&&inside(mx,my,cx,top+(idx-scroll)*43,cw,38)){DexterClient.SETTINGS.glowStrength=value(mx,cx,cw);DexterClient.saveConfig();return true;}
                if(idx==9&&inside(mx,my,cx,top+(idx-scroll)*43,cw,38)){DexterClient.SETTINGS.animationSpeed=value(mx,cx,cw);DexterClient.saveConfig();return true;}
            }
        }
        if(tab==3){int[] colors={0xFF9B72FF,0xFF65A9FF,0xFF55D6B0,0xFFFFB45E,0xFFFF6F91,0xFFE7E9F2};int cell=Math.max(48,cw/6);
            for(int i=0;i<colors.length;i++)if(inside(mx,my,cx+i*cell,top+24,42,42)){DexterClient.SETTINGS.accent=colors[i];DexterClient.saveConfig();return true;}}
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
        if(waitingForBind){
            if(input.key()==256){waitingForBind=false;return true;}
            DexterClient.setBinding(selectedModule,input.key(),input.scancode());
            waitingForBind=false;
            return true;
        }
        return super.keyPressed(input);
    }
    private void bindButton(DrawContext c,int bx,int by,String key,int mx,int my){
        rounded(c,bx,by,60,22,5,inside(mx,my,bx,by,60,22)?0xFF393349:0xFF252936);
        String label=waitingForBind&&selectedModule.equals(key)?"PRESS":DexterClient.keyName(key);
        int tw=textRenderer.getWidth(label);
        c.drawText(textRenderer,label,bx+(60-tw)/2,by+7,0xFFE2DDF2,false);
    }
    private void settingsButton(DrawContext c,int bx,int by,int mx,int my){
        rounded(c,bx,by,25,22,5,inside(mx,my,bx,by,25,22)?0xFF393349:0xFF252936);
        c.drawText(textRenderer,"⚙",bx+7,by+6,DexterClient.SETTINGS.accent,false);
    }
    private String[] moduleSettingFields(){
        return switch(selectedModule){
            case "fullBright","gamma" -> new String[]{"gammaLevel"};
            case "zoom" -> new String[]{"zoomLevel"};
            case "entityEsp","itemEsp","blockEsp","tracers","nametags","entityOutline" -> new String[]{"espRange","tracerWidth"};
            case "hitParticles","worldParticles" -> new String[]{"particleAmount"};
            case "handAnimations","viewModel" -> new String[]{"viewModelX","viewModelY","viewModelZ"};
            case "glow" -> new String[]{"glowStrength"};
            case "smoothAnimations" -> new String[]{"animationSpeed"};
            default -> new String[0];
        };
    }
    private String settingLabel(String field){
        return switch(field){
            case "gammaLevel" -> "Brightness";
            case "zoomLevel" -> "Zoom FOV";
            case "espRange" -> "Render distance";
            case "tracerWidth" -> "Tracer width";
            case "particleAmount" -> "Particle amount";
            case "viewModelX" -> "Item X position";
            case "viewModelY" -> "Item Y position";
            case "viewModelZ" -> "Item Z position";
            case "glowStrength" -> "Glow intensity";
            case "animationSpeed" -> "Animation speed";
            default -> field;
        };
    }
    private void renderModuleSettings(DrawContext c,int cx,int top,int cw){
        String label=selectedModule.replaceAll("([A-Z])"," $1");
        c.drawTextWithShadow(textRenderer,label,cx,top,WHITE);
        c.drawText(textRenderer,"MODULE OPTIONS  /  KEY: "+DexterClient.keyName(selectedModule),cx,top+17,MUTED,false);
        String[] fields=moduleSettingFields();
        if(fields.length==0){
            c.drawText(textRenderer,"No additional options for this module.",cx,top+54,MUTED,false);
            c.drawText(textRenderer,"Use the switch or assigned key to toggle it.",cx,top+70,MUTED,false);
            return;
        }
        int yy=top+43;
        for(int i=0;i<fields.length;i++) slider(c,cx,yy+i*48,cw,settingLabel(fields[i]),getInt(fields[i]));
        c.drawText(textRenderer,"Changes are saved automatically.",cx,yy+fields.length*48+8,MUTED,false);
    }
    private int getInt(String field){
        try{return DexterClient.SETTINGS.getClass().getField(field).getInt(DexterClient.SETTINGS);}catch(Exception e){return 0;}
    }
    private void setInt(String field,int value){
        try{DexterClient.SETTINGS.getClass().getField(field).setInt(DexterClient.SETTINGS,value);DexterClient.saveConfig();}catch(Exception ignored){}
    }
    private void handleModuleSettingsClick(double mx,double my){
        int cx=x+164,cw=w-184,top=y+108,yy=top+43;
        String[] fields=moduleSettingFields();
        if(!inside(mx,my,cx,top+43,cw,Math.max(1,fields.length)*48))return;
        int idx=(int)((my-yy)/48);
        if(idx>=0&&idx<fields.length)setInt(fields[idx],value(mx,cx,cw));
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        if(inside(mx,my,x+150,y+100,w-165,h-135)){scroll=Math.max(0,scroll-(int)Math.signum(vertical)*3);return true;}
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }
    private int value(double mx,int xx,int ww){return Math.max(0,Math.min(100,(int)((mx-xx-12)/(ww-24)*100)));}
    @Override public boolean shouldPause(){return false;}
}
