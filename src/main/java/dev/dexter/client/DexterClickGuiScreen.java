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
    private static final String[][] VISUAL_GROUPS={{"RENDER","VISUALS","WORLD"},{"AMBIENCE","POST EFFECTS"},{"HANDS","CAMERA"}};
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
    private static final String[][] HUD_GROUPS={{"HUD","INFO"},{"PLAYER INFO"},{"OVERLAYS"}};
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
    private static final String[][] FX_GROUPS={{"POST EFFECTS","BLUR"},{"INTERFACE","ANIMATION"},{"WORLD EFFECTS"}};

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
        String[][] groups=tab==0?VISUAL_GROUPS:tab==1?HUD_GROUPS:FX_GROUPS;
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
        int cardH=34+rows*29+10;
        rounded(c,cx,top,cw,cardH,14,0xB91A1D28);
        rounded(c,cx,top,cw,31,13,0xFF202431);
        rounded(c,cx+1,top+24,cw-2,8,3,0xFF202431);
        c.drawText(textRenderer,group,cx+12,top+12,0xFFB7AFCB,false);
        c.drawText(textRenderer,String.format("%02d",rows),cx+cw-29,top+12,0xFF777B8B,false);
        for(int i=0;i<rows;i++){
            int ry=top+35+i*29;
            boolean on=get(keys[i]),hover=inside(mx,my,cx+5,ry-2,cw-10,27);
            if(hover)rounded(c,cx+5,ry-2,cw-10,27,7,CARD_HOVER);
            c.drawText(textRenderer,names[i],cx+12,ry+7,on?WHITE:0xFFB1B4C0,false);
            int toggleX=cx+cw-36;
            rounded(c,cx+cw-106,ry+3,48,20,7,0xFF292D39);
            String bind=DexterClient.keyName(keys[i]);
            if(bind.length()>7)bind=bind.substring(0,7);
            int bw=textRenderer.getWidth(bind);
            c.drawText(textRenderer,bind,cx+cw-82-bw/2,ry+9,0xFF9FA3B2,false);
            rounded(c,cx+cw-53,ry+3,18,20,6,hover?0xFF373346:0xFF292D39);
            c.drawText(textRenderer,"...",cx+cw-51,ry+9,0xFFB9B2CC,false);
            rounded(c,toggleX,ry+5,30,16,8,on?DexterClient.SETTINGS.accent:0xFF3B3F4B);
            rounded(c,on?toggleX+16:toggleX+2,ry+7,12,12,6,0xFFF4F2F8);
            if(on)c.fill(cx+5,ry+5,cx+7,ry+19,DexterClient.SETTINGS.accent);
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
        String[][] groups=tab==0?VISUAL_GROUPS:tab==1?HUD_GROUPS:FX_GROUPS;
        for(int col=0;col<3;col++){
            int cx=contentX+col*(colW+gap),top=contentY;
            int cardH=34+keys[col].length*29+10;
            if(!inside(mx,my,cx,top,cwSafe(colW),cardH))continue;
            int idx=(int)((my-(top+35))/29);
            if(idx<0||idx>=keys[col].length)continue;
            int ry=top+35+idx*29;
            String key=keys[col][idx];
            if(inside(mx,my,cx+colW-106,ry+3,48,20)){selectedModule=key;waitingForBind=true;return true;}
            if(inside(mx,my,cx+colW-53,ry+3,18,20)){selectedModule=key;tab=3;return true;}
            if(inside(mx,my,cx+colW-39,ry+2,36,23)||inside(mx,my,cx+5,ry-2,colW-45,27)){toggle(key);return true;}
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
            case "fullBright","gamma"->new String[]{"gammaLevel"};
            case "zoom"->new String[]{"zoomLevel"};
            case "entityEsp","itemEsp","blockEsp","tracers","nametags","entityOutline"->new String[]{"espRange","tracerWidth"};
            case "hitParticles","worldParticles"->new String[]{"particleAmount"};
            case "handAnimations","viewModel"->new String[]{"viewModelX","viewModelY","viewModelZ"};
            case "glow"->new String[]{"glowStrength"};
            case "smoothAnimations"->new String[]{"animationSpeed"};
            default->new String[0];
        };
    }
    private String fieldLabel(String field){
        return switch(field){
            case "gammaLevel"->"Brightness";case "zoomLevel"->"Zoom FOV";case "espRange"->"Render distance";
            case "tracerWidth"->"Line width";case "particleAmount"->"Particle amount";case "viewModelX"->"X position";
            case "viewModelY"->"Y position";case "viewModelZ"->"Z position";case "glowStrength"->"Glow intensity";
            case "animationSpeed"->"Animation speed";default->field;
        };
    }
    private void renderSettings(DrawContext c,int mx,int my){
        int sx=x+20,sy=y+112,sw=w-40;
        rounded(c,sx,sy,sw,h-160,16,0xE51A1D28);
        c.drawTextWithShadow(textRenderer,selectedModule.replaceAll("([A-Z])"," $1"),sx+18,sy+17,WHITE);
        c.drawText(textRenderer,"MODULE SETTINGS  /  "+DexterClient.keyName(selectedModule),sx+18,sy+34,MUTED,false);
        String[] fields=settingFields();
        for(int i=0;i<fields.length;i++){
            int yy=sy+66+i*58;
            rounded(c,sx+16,yy,sw-32,48,10,0xFF252A38);
            c.drawText(textRenderer,fieldLabel(fields[i]),sx+29,yy+9,WHITE,false);
            int value=getInt(fields[i]);c.drawText(textRenderer,value+"%",sx+sw-60,yy+9,DexterClient.SETTINGS.accent,false);
            rounded(c,sx+29,yy+31,sw-58,5,3,0xFF3B3F4B);
            rounded(c,sx+29,yy+31,Math.max(4,(sw-58)*value/100),5,3,DexterClient.SETTINGS.accent);
        }
        if(fields.length==0)c.drawText(textRenderer,"No extra options for this module yet.",sx+18,sy+75,MUTED,false);
        c.drawText(textRenderer,"Click a slider to change its value  •  changes are saved",sx+18,sy+h-177,MUTED,false);
        rounded(c,sx+sw-95,sy+13,76,23,8,0xFF2A2638);
        c.drawText(textRenderer,"BACK",sx+sw-75,sy+21,DexterClient.SETTINGS.accent,false);
    }
    private int getInt(String field){try{return DexterClient.SETTINGS.getClass().getField(field).getInt(DexterClient.SETTINGS);}catch(Exception e){return 0;}}
    private void setInt(String field,int value){try{DexterClient.SETTINGS.getClass().getField(field).setInt(DexterClient.SETTINGS,value);DexterClient.saveConfig();}catch(Exception ignored){}}
    private void handleSettingClick(double mx,double my){
        int sx=x+20,sy=y+112,sw=w-40;
        if(inside(mx,my,sx+sw-95,sy+13,76,23)){tab=0;return;}
        String[] fields=settingFields();
        for(int i=0;i<fields.length;i++){
            int yy=sy+66+i*58;
            if(inside(mx,my,sx+16,yy,sw-32,48)){
                int v=Math.max(0,Math.min(100,(int)((mx-(sx+29))/(double)(sw-58)*100)));
                setInt(fields[i],v);return;
            }
        }
    }
    @Override public boolean shouldPause(){return false;}
}
