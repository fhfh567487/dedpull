package dev.dexter.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;

public final class DexterClickGuiScreen extends Screen {
    private static final int PANEL=0xF20B0D14, CARD=0xE51A1D28, CARD_HOVER=0xFF252A38;
    private static final int WHITE=0xFFF2F1F7, MUTED=0xFF85899B, SOFT=0xFFB7BAC7;
    private static final String[] TABS={"Visuals","HUD","Interface"};
    private static final String[][] VISUAL_KEYS={
        {"fullBright","gamma","entityEsp","itemEsp","blockEsp","tracers","nametags","entityOutline","selectionBox","chunkBorders"},
        {"weatherVisual","customSky","timeChanger","fog","blockHighlights","worldParticles","hitParticles","damageTint"},
        {"handAnimations","viewModel","zoom","thirdPerson","cameraShake","motionBlur"}
    };
    private static final String[][] VISUAL_NAMES={
        {"FullBright","Gamma","EntityESP","ItemESP","BlockESP","Tracers","Nametags","EntityOutline","SelectionBox","ChunkBorders"},
        {"Ambience","Sky","TimeChanger","Fog","BlockHighlights","WorldParticles","HitParticles","DamageTint"},
        {"Hands","ViewModel","Zoom","ThirdPerson","CameraShake","MotionBlur"}
    };
    private static final String[] VISUAL_GROUPS={"RENDER","AMBIENCE","HANDS"};
    private static final String[][] HUD_KEYS={
        {"hudEnabled","watermark","arrayList","coordinates","fps","ping"},
        {"armorStatus","potionEffects","durability","speed","direction","biome","clock"},
        {"keystrokes","crosshair","notifications"}
    };
    private static final String[][] HUD_NAMES={
        {"HUD","Logo","ArrayList","Coordinates","FPS","Ping"},
        {"Armor","Effects","Durability","Speed","Direction","Biome","Clock"},
        {"Hotkeys","Crosshair","Notifications"}
    };
    private static final String[] HUD_GROUPS={"HUD / INFO","PLAYER INFO","OVERLAYS"};
    private static final String[][] FX_KEYS={
        {"glow","particles","inventoryBlur","menuBlur"},
        {"smoothAnimations","compactMode","shadows","roundedPanels"},
        {"damageTint","hitParticles","worldParticles","weatherVisual"}
    };
    private static final String[][] FX_NAMES={
        {"Glow","Particles","InventoryBlur","MenuBlur"},
        {"SmoothAnimations","CompactMode","Shadows","RoundedPanels"},
        {"DamageTint","HitParticles","WorldParticles","Ambience"}
    };
    private static final String[] FX_GROUPS={"POST EFFECTS / BLUR","INTERFACE","WORLD EFFECTS"};

    private int tab, x, y, w, h;
    private long openedAt;
    private String selectedModule="fullBright";
    private boolean waitingForBind;
    private int scroll;

    public DexterClickGuiScreen(){super(Text.literal("Professional Dexter Client"));}

    @Override protected void init(){
        w=Math.max(360,Math.min(900,width-28));
        h=Math.max(300,Math.min(560,height-28));
        x=(width-w)/2;y=(height-h)/2;
        openedAt=System.currentTimeMillis();
    }

    @Override public void render(DrawContext c,int mx,int my,float delta){
        c.fillGradient(0,0,width,height,0x99000000,0xD9000000);
        long now=System.currentTimeMillis();
        float t=Math.min(1f,(now-openedAt)/360f);
        float eased=DexterClient.SETTINGS.smoothAnimations?t*t*(3-2*t):1f;
        int py=y+(int)((1-eased)*9);
        if(DexterClient.SETTINGS.glow){
            int alpha=Math.max(8,Math.min(52,DexterClient.SETTINGS.glowStrength/2));
            int col=(alpha<<24)|(DexterClient.SETTINGS.accent&0xFFFFFF);
            for(int i=8;i>=1;i--)rounded(c,x-i*2,py-i,w+i*4,h+i*2,23+i,col);
        }
        if(DexterClient.SETTINGS.particles){
            for(int i=0;i<20;i++){
                int px=x+12+Math.floorMod(i*83+(int)(now/45*(i%3+1)),Math.max(1,w-24));
                int yy=py+12+Math.floorMod(i*47+(int)(now/55*(i%4+1)),Math.max(1,h-24));
                c.fill(px,yy,px+2,yy+2,0x558F82B8);
            }
        }
        if(DexterClient.SETTINGS.shadows)shadow(c,x,py,w,h);
        rounded(c,x,py,w,h,21,PANEL);
        rounded(c,x+1,py+1,w-2,h-2,20,0xFF10131B);
        rounded(c,x+1,py+1,5,h-2,3,DexterClient.SETTINGS.accent);

        // Header
        rounded(c,x+18,py+14,31,31,10,0xFF29243A);
        c.drawTextWithShadow(textRenderer,"D",x+29,py+25,DexterClient.SETTINGS.accent);
        c.drawTextWithShadow(textRenderer,"DEXTER",x+59,py+17,WHITE);
        c.drawText(textRenderer,"VISUAL CLIENT  /  1.21.11",x+59,py+31,MUTED,false);
        c.drawText(textRenderer,"RIGHT SHIFT",x+w-104,py+25,0xFF777B8B,false);
        rounded(c,x+w-35,py+17,20,20,7,0xFF282C38);
        c.drawText(textRenderer,"×",x+w-30,py+22,WHITE,false);
        c.fill(x+18,py+56,x+w-18,py+57,0x263D4050);

        int tabY=py+69,tabW=112;
        for(int i=0;i<TABS.length;i++){
            int tx=x+20+i*(tabW+7);boolean active=tab==i;
            if(active)rounded(c,tx,tabY,tabW,29,10,0xFF2C2740);
            else if(inside(mx,my,tx,tabY,tabW,29))rounded(c,tx,tabY,tabW,29,10,0xFF202530);
            c.drawTextWithShadow(textRenderer,TABS[i],tx+13,tabY+10,active?DexterClient.SETTINGS.accent:SOFT);
            if(active)rounded(c,tx+tabW-13,tabY+11,4,7,2,DexterClient.SETTINGS.accent);
        }
        c.drawText(textRenderer,tabSubtitle(),x+w-220,tabY+10,MUTED,false);

        if(tab==3){renderSettings(c,mx,my);super.render(c,mx,my,delta);return;}
        int contentX=x+20,contentY=py+110,contentW=w-40;
        int gap=11,colW=(contentW-gap*2)/3;
        String[][] keys=tab==0?VISUAL_KEYS:tab==1?HUD_KEYS:FX_KEYS;
        String[][] names=tab==0?VISUAL_NAMES:tab==1?HUD_NAMES:FX_NAMES;
        String[] groups=tab==0?VISUAL_GROUPS:tab==1?HUD_GROUPS:FX_GROUPS;
        for(int col=0;col<3;col++){
            int cx=contentX+col*(colW+gap);
            renderColumn(c,cx,contentY,colW,keys[col],names[col],groups[col],mx,my,now);
        }

        int fy=py+h-30;
        c.fill(x+20,fy-9,x+w-20,fy-8,0x263D4050);
        c.drawText(textRenderer,"PROFESSIONAL DEXTER CLIENT",x+22,fy,0xFF686D7D,false);
        c.drawText(textRenderer,"VISUAL BUILD  •  0.4",x+w-137,fy,0xFF686D7D,false);
        if(waitingForBind){
            rounded(c,x+w/2-116,py+h/2-33,232,66,16,0xF01B1D29);
            c.drawTextWithShadow(textRenderer,"PRESS A KEY",x+w/2-39,py+h/2-18,WHITE);
            c.drawText(textRenderer,"ESC  —  CANCEL",x+w/2-43,py+h/2+3,MUTED,false);
        }
        super.render(c,mx,my,delta);
    }

    private void renderColumn(DrawContext c,int cx,int top,int cw,String[] keys,String[] names,String group,int mx,int my,long now){
        int rows=keys.length;
        int rowH=Math.min(29,Math.max(19,(h-215)/Math.max(1,rows)));
        int cardH=34+rows*rowH+10;
        rounded(c,cx,top,cw,cardH,14,0xB91A1D28);
        rounded(c,cx,top,cw,31,13,0xFF202431);
        rounded(c,cx+1,top+24,cw-2,8,3,0xFF202431);
        c.drawText(textRenderer,group,cx+12,top+12,0xFFB7AFCB,false);
        c.drawText(textRenderer,String.format("%02d",rows),cx+cw-29,top+12,0xFF777B8B,false);
        for(int i=0;i<rows;i++){
            int ry=top+35+i*rowH;
            boolean on=get(keys[i]),hover=inside(mx,my,cx+5,ry-2,cw-10,27);
            if(hover)rounded(c,cx+5,ry-2,cw-10,27,7,CARD_HOVER);
            c.drawText(textRenderer,names[i],cx+12,ry+7,on?WHITE:0xFFB1B4C0,false);
            int toggleX=cx+cw-36;
            rounded(c,cx+cw-106,ry+(rowH-20)/2,48,20,7,0xFF292D39);
            String bind=DexterClient.keyName(keys[i]);
            if(bind.length()>7)bind=bind.substring(0,7);
            int bw=textRenderer.getWidth(bind);
            c.drawText(textRenderer,bind,cx+cw-82-bw/2,ry+(rowH-8)/2,0xFF9FA3B2,false);
            rounded(c,cx+cw-53,ry+(rowH-20)/2,18,20,6,hover?0xFF373346:0xFF292D39);
            c.drawText(textRenderer,"...",cx+cw-51,ry+(rowH-8)/2,0xFFB9B2CC,false);
            rounded(c,toggleX,ry+(rowH-16)/2,30,16,8,on?DexterClient.SETTINGS.accent:0xFF3B3F4B);
            rounded(c,on?toggleX+16:toggleX+2,ry+(rowH-12)/2,12,12,6,0xFFF4F2F8);
            if(on)c.fill(cx+5,ry+(rowH-14)/2,cx+7,ry+(rowH+14)/2,DexterClient.SETTINGS.accent);
        }
    }

    private String tabSubtitle(){return switch(tab){case 0->"RENDER  /  AMBIENCE  /  HANDS";case 1->"HUD ELEMENTS";default->"POST EFFECTS  /  INTERFACE";};}
    private boolean get(String key){
        try{return DexterClient.SETTINGS.getClass().getField(key).getBoolean(DexterClient.SETTINGS);}
        catch(Exception e){return false;}
    }
    private void toggle(String key){DexterClient.toggleSetting(key);DexterClient.saveConfig();}
    private boolean inside(double mx,double my,int xx,int yy,int ww,int hh){return mx>=xx&&mx<=xx+ww&&my>=yy&&my<=yy+hh;}

    private void rounded(DrawContext c,int xx,int yy,int ww,int hh,int radius,int color){
        if(ww<=0||hh<=0)return;
        int r=Math.max(0,Math.min(radius,Math.min(ww,hh)/2));
        if(r==0){c.fill(xx,yy,xx+ww,yy+hh,color);return;}
        for(int row=0;row<hh;row++){
            int inset=0;
            if(row<r){double d=r-row-.5;inset=r-(int)Math.sqrt(Math.max(0,r*r-d*d));}
            else if(row>=hh-r){double d=row-(hh-r)+.5;inset=r-(int)Math.sqrt(Math.max(0,r*r-d*d));}
            c.fill(xx+inset,yy+row,xx+ww-inset,yy+row+1,color);
        }
    }
    private void shadow(DrawContext c,int xx,int yy,int ww,int hh){
        for(int i=12;i>=1;i--)rounded(c,xx-i,yy-i/2,ww+i*2,hh+i,23+i,Math.max(2,13-i)<<24);
    }

    @Override public boolean mouseClicked(Click click,boolean doubled){
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        double mx=click.x(),my=click.y();
        if(waitingForBind)return true;
        if(inside(mx,my,x+w-39,y+12,27,28)){close();return true;}
        int tabY=y+69;
        for(int i=0;i<TABS.length;i++){
            int tx=x+20+i*119;
            if(inside(mx,my,tx,tabY,112,29)){tab=i;scroll=0;return true;}
        }
        if(tab==3){handleSettingClick(mx,my);return true;}
        int contentX=x+20,contentY=y+110,contentW=w-40,gap=11,colW=(contentW-gap*2)/3;
        String[][] keys=tab==0?VISUAL_KEYS:tab==1?HUD_KEYS:FX_KEYS;
        String[][] names=tab==0?VISUAL_NAMES:tab==1?HUD_NAMES:FX_NAMES;
        String[] groups=tab==0?VISUAL_GROUPS:tab==1?HUD_GROUPS:FX_GROUPS;
        for(int col=0;col<3;col++){
            int cx=contentX+col*(colW+gap),top=contentY;
            int rowH=Math.min(29,Math.max(19,(h-215)/Math.max(1,keys[col].length)));
            int cardH=34+keys[col].length*rowH+10;
            if(!inside(mx,my,cx,top,cwSafe(colW),cardH))continue;
            int idx=(int)((my-(top+35))/rowH);
            if(idx<0||idx>=keys[col].length)continue;
            int ry=top+35+idx*rowH;
            String key=keys[col][idx];
            if(inside(mx,my,cx+colW-106,ry+(rowH-20)/2,48,20)){selectedModule=key;waitingForBind=true;return true;}
            if(inside(mx,my,cx+colW-53,ry+(rowH-20)/2,18,20)){selectedModule=key;tab=3;return true;}
            if(inside(mx,my,cx+colW-39,ry,36,rowH)||inside(mx,my,cx+5,ry-2,colW-45,rowH+4)){toggle(key);return true;}
        }
        return super.mouseClicked(click,doubled);
    }
    private int cwSafe(int n){return Math.max(1,n);}
    @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input){
        if(waitingForBind){
            if(input.key()==256){waitingForBind=false;return true;}
            DexterClient.setBinding(selectedModule,input.key(),input.scancode());
            waitingForBind=false;return true;
        }
        if(input.key()==256){close();return true;}
        return super.keyPressed(input);
    }

    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        if(inside(mx,my,x+15,y+95,w-30,h-125)){scroll=Math.max(0,Math.min(100,scroll-(int)Math.signum(vertical)));return true;}
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }

    private String[] settingFields(){
        return switch(selectedModule){
            case "fullBright","gamma" -> new String[]{"gammaLevel"};
            case "zoom" -> new String[]{"zoomLevel"};
            case "entityEsp" -> new String[]{"espRange","espPlayers","espMobs","espItems"};
            case "itemEsp" -> new String[]{"espRange","itemEspName","itemEspCount","itemEspRarity"};
            case "blockEsp" -> new String[]{"espRange","blockDiamondOre","blockAncientDebris","blockOtherOres","blockChest","blockSpawner","blockShulker"};
            case "tracers" -> new String[]{"espRange","tracerWidth","tracerPlayers","tracerMobs","tracerItems"};
            case "nametags" -> new String[]{"nametagScale","nametagHealth","nametagDistance","nametagItems"};
            case "entityOutline" -> new String[]{"espRange","outlineWidth","outlinePlayers","outlineMobs","outlineItems"};
            case "blockHighlights" -> new String[]{"blockHighlightRange"};
            case "selectionBox" -> new String[]{"selectionBoxWidth"};
            case "chunkBorders" -> new String[]{"chunkBorderWidth"};
            case "weatherVisual" -> new String[]{"ambienceStrength","ambienceRain","ambienceSnow","ambienceParticles"};
            case "customSky" -> new String[]{"skyStars","skySun","skyMoon"};
            case "timeChanger" -> new String[]{"timeOfDay"};
            case "fog" -> new String[]{"fogDensity","fogEnabled","fogSky","fogTerrain"};
            case "worldParticles" -> new String[]{"particleAmount","worldParticlesAmbient","worldParticlesBlock"};
            case "hitParticles" -> new String[]{"particleAmount","hitParticlesCritical","hitParticlesDamage"};
            case "damageTint" -> new String[]{"damageTintLowHealth","damageTintArmor"};
            case "handAnimations" -> new String[]{"animationSpeed","handsSwing","handsEquip","handsEating"};
            case "viewModel" -> new String[]{"viewModelX","viewModelY","viewModelZ","handScale","viewModelLeftHand","viewModelMirror"};
            case "cameraShake" -> new String[]{"cameraShakeStrength","cameraShakeOnDamage","cameraShakeOnLanding"};
            case "motionBlur" -> new String[]{"motionBlurStrength","motionBlurInMotion","motionBlurInGui"};
            case "glow" -> new String[]{"glowStrength","glowPanels","glowModules","glowHud"};
            case "particles" -> new String[]{"particleAmount","particlesMenu","particlesWorld"};
            case "smoothAnimations" -> new String[]{"animationSpeed"};
            case "shadows" -> new String[]{"dropShadows"};
            case "roundedPanels" -> new String[]{"roundedCards"};
            case "menuBlur" -> new String[]{"menuBlurBackground"};
            case "inventoryBlur" -> new String[]{"inventoryBlurBackground"};
            case "watermark" -> new String[]{"hudLogoShadow"};
            case "arrayList" -> new String[]{"hudArrayBackground"};
            case "notifications" -> new String[]{"hudNotifications"};
            case "hudEnabled" -> new String[]{"watermark","arrayList","coordinates","fps","ping","armorStatus"};
            default -> new String[0];
        };
    }
    private boolean isBool(String field){try{return DexterClient.SETTINGS.getClass().getField(field).getType()==boolean.class;}catch(Exception e){return false;}}
    private boolean getBool(String field){try{return DexterClient.SETTINGS.getClass().getField(field).getBoolean(DexterClient.SETTINGS);}catch(Exception e){return false;}}
    private void setBool(String field,boolean value){try{DexterClient.SETTINGS.getClass().getField(field).setBoolean(DexterClient.SETTINGS,value);DexterClient.saveConfig();}catch(Exception ignored){}}
    private String fieldLabel(String field){
        return switch(field){
            case "gammaLevel"->"Brightness";case "zoomLevel"->"Zoom FOV";case "espRange"->"Render distance";
            case "tracerWidth"->"Line width";case "particleAmount"->"Particle amount";case "viewModelX"->"X position";
            case "viewModelY"->"Y position";case "viewModelZ"->"Z position";case "glowStrength"->"Glow intensity";
            case "animationSpeed"->"Animation speed";case "espPlayers"->"Players";case "espMobs"->"Mobs";
            case "espItems"->"Dropped items";case "blockDiamondOre"->"Diamond ore";case "blockAncientDebris"->"Ancient debris";
            case "blockOtherOres"->"Other ores";case "blockChest"->"Chests";case "blockSpawner"->"Spawners";
            case "blockShulker"->"Shulker boxes";case "tracerPlayers"->"Players";case "tracerMobs"->"Mobs";
            case "tracerItems"->"Items";case "nametagScale"->"Nametag size";case "nametagHealth"->"Show health";
            case "nametagDistance"->"Show distance";case "nametagItems"->"Show held item";case "outlineWidth"->"Outline width";
            case "outlinePlayers"->"Players";case "outlineMobs"->"Mobs";case "outlineItems"->"Items";
            case "blockHighlightRange"->"Highlight range";case "selectionBoxWidth"->"Line thickness";
            case "chunkBorderWidth"->"Border thickness";case "ambienceStrength"->"Effect strength";
            case "ambienceRain"->"Rain";case "ambienceSnow"->"Snow";case "ambienceParticles"->"Ambient particles";
            case "skyStars"->"Stars";case "skySun"->"Sun";case "skyMoon"->"Moon";case "timeOfDay"->"Time of day";
            case "fogDensity"->"Fog density";case "fogEnabled"->"Enable fog";case "fogSky"->"Affect sky";
            case "fogTerrain"->"Affect terrain";case "handsSwing"->"Swing animation";case "handsEquip"->"Equip animation";
            case "handsEating"->"Eating animation";case "handScale"->"Hand scale";case "viewModelLeftHand"->"Left hand";
            case "viewModelMirror"->"Mirror hands";case "cameraShakeStrength"->"Shake strength";
            case "cameraShakeOnDamage"->"On damage";case "cameraShakeOnLanding"->"On landing";
            case "motionBlurStrength"->"Blur strength";case "motionBlurInMotion"->"Only while moving";
            case "motionBlurInGui"->"In menus";case "hitParticlesCritical"->"Critical hits";
            case "hitParticlesDamage"->"Damage particles";case "worldParticlesAmbient"->"Ambient";
            case "worldParticlesBlock"->"Block particles";case "damageTintLowHealth"->"Low health tint";
            case "damageTintArmor"->"Armor tint";case "glowPanels"->"Panel glow";case "glowModules"->"Module glow";
            case "glowHud"->"HUD glow";case "particlesMenu"->"Menu particles";case "particlesWorld"->"World particles";
            case "dropShadows"->"Drop shadows";case "roundedCards"->"Rounded cards";
            case "menuBlurBackground"->"Blur background";case "inventoryBlurBackground"->"Blur background";
            case "hudLogoShadow"->"Logo shadow";case "hudArrayBackground"->"Array background";
            case "hudNotifications"->"Show notifications";default->field;
        };
    }
    private int getInt(String field){try{return DexterClient.SETTINGS.getClass().getField(field).getInt(DexterClient.SETTINGS);}catch(Exception e){return 0;}}
    private void setInt(String field,int value){try{DexterClient.SETTINGS.getClass().getField(field).setInt(DexterClient.SETTINGS,value);DexterClient.saveConfig();}catch(Exception ignored){}}
    private void renderSettings(DrawContext c,int mx,int my){
        int sx=x+20,sy=y+112,sw=w-40,sh=h-160;
        rounded(c,sx,sy,sw,sh,16,0xE51A1D28);
        c.drawTextWithShadow(textRenderer,selectedModule.replaceAll("([A-Z])"," $1"),sx+18,sy+17,WHITE);
        c.drawText(textRenderer,"MODULE SETTINGS  /  "+DexterClient.keyName(selectedModule),sx+18,sy+34,MUTED,false);
        rounded(c,sx+sw-95,sy+13,76,23,8,0xFF2A2638);
        c.drawText(textRenderer,"BACK",sx+sw-75,sy+21,DexterClient.SETTINGS.accent,false);
        String[] fields=settingFields();
        int listTop=sy+57, rowH=30, visible=Math.max(1,(sh-72)/rowH);
        int maxScroll=Math.max(0,fields.length-visible);
        scroll=Math.max(0,Math.min(scroll,maxScroll));
        for(int i=scroll;i<Math.min(fields.length,scroll+visible);i++){
            int yy=listTop+(i-scroll)*rowH;
            boolean bool=isBool(fields[i]);
            rounded(c,sx+14,yy,sw-28,rowH-3,8,0xFF252A38);
            c.drawText(textRenderer,fieldLabel(fields[i]),sx+26,yy+9,bool?SOFT:WHITE,false);
            if(bool){
                boolean on=getBool(fields[i]);int tx=sx+sw-57;
                rounded(c,tx,yy+6,30,15,8,on?DexterClient.SETTINGS.accent:0xFF3B3F4B);
                rounded(c,on?tx+16:tx+2,yy+8,11,11,6,0xFFF4F2F8);
            }else{
                int val=getInt(fields[i]);String suffix=fields[i].equals("timeOfDay")?":00":(fields[i].equals("espRange")||fields[i].equals("blockHighlightRange")?" blocks":"%");
                c.drawText(textRenderer,(fields[i].equals("timeOfDay")?String.format(java.util.Locale.ROOT,"%02d",val):Integer.toString(val))+suffix,sx+sw-92,yy+9,DexterClient.SETTINGS.accent,false);
                int barX=sx+26,barW=sw-125;
                rounded(c,barX,yy+23,barW,3,2,0xFF3B3F4B);
                rounded(c,barX,yy+23,Math.max(3,barW*Math.max(0,Math.min(100,val))/100),3,2,DexterClient.SETTINGS.accent);
            }
        }
        if(fields.length==0)c.drawText(textRenderer,"No settings available.",sx+18,sy+75,MUTED,false);
        if(fields.length>visible)c.drawText(textRenderer,"SCROLL  •  "+(scroll+1)+"-"+Math.min(fields.length,scroll+visible)+" / "+fields.length,sx+18,sy+sh-16,MUTED,false);
        else c.drawText(textRenderer,"Changes are saved automatically",sx+18,sy+sh-16,MUTED,false);
    }
    private void handleSettingClick(double mx,double my){
        int sx=x+20,sy=y+112,sw=w-40,sh=h-160;
        if(inside(mx,my,sx+sw-95,sy+13,76,23)){tab=0;scroll=0;return;}
        String[] fields=settingFields();int listTop=sy+57,rowH=30,visible=Math.max(1,(sh-72)/rowH);
        for(int i=scroll;i<Math.min(fields.length,scroll+visible);i++){
            int yy=listTop+(i-scroll)*rowH;
            if(!inside(mx,my,sx+14,yy,sw-28,rowH-3))continue;
            String field=fields[i];
            if(isBool(field)){setBool(field,!getBool(field));return;}
            int max=field.equals("timeOfDay")?23:(field.equals("zoomLevel")?110:(field.equals("espRange")?128:100));
            int barX=sx+26,barW=sw-125;
            int value=Math.max(0,Math.min(max,(int)((mx-barX)/(double)Math.max(1,barW)*max)));
            setInt(field,value);return;
        }
    }
    @Override public boolean shouldPause(){return false;}
}
