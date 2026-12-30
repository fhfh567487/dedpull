package dev.dexter.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class HudRenderer {
    private HudRenderer() {}
    public static void register(){HudElementRegistry.addLast(DexterClient.id("main_hud"),HudRenderer::render);}

    private static void render(DrawContext c,net.minecraft.client.render.RenderTickCounter tickCounter){
        DexterSettings s=DexterClient.SETTINGS;
        if(!s.hudEnabled)return;
        MinecraftClient client=MinecraftClient.getInstance();
        PlayerEntity p=client.player;
        if(p==null||client.options.hudHidden)return;
        int x=10,y=10,right=client.getWindow().getScaledWidth()-10;
        if(s.watermark){panel(c,x,y,154,23);c.fill(x,y,x+3,y+23,s.accent);c.drawTextWithShadow(client.textRenderer,"DEXTER",x+11,y+7,0xFFFFFFFF);c.drawTextWithShadow(client.textRenderer,"CLIENT",x+65,y+7,s.accent);y+=29;}
        if(s.coordinates){BlockPos pos=p.getBlockPos();String v="XYZ  "+pos.getX()+"  "+pos.getY()+"  "+pos.getZ();panel(c,x,y,client.textRenderer.getWidth(v)+18,21);c.drawTextWithShadow(client.textRenderer,v,x+9,y+6,0xFFE9E7F2);y+=26;}
        if(s.fps){String v=client.getCurrentFps()+" FPS";drawRight(c,client,v,right,10);}
        if(s.armorStatus){String v="ARMOR  "+p.getArmor();drawRight(c,client,v,right,36);}
        if(s.ping&&client.getNetworkHandler()!=null){
            var entry=client.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if(entry!=null)drawRight(c,client,"PING  "+entry.getLatency()+" ms",right,62);
        }
        int line=10;
        if(s.speed){String v=String.format(java.util.Locale.ROOT,"SPEED  %.1f m/s",p.getVelocity().horizontalLength()*20.0);drawRight(c,client,v,right,88);}
        if(s.direction){String v="FACING  "+p.getHorizontalFacing().toString().toUpperCase(java.util.Locale.ROOT);drawRight(c,client,v,right,114);}
        if(s.clock){String v="TIME  "+LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));drawRight(c,client,v,right,140);}
        if(s.durability){
            var stack=p.getMainHandStack();
            if(stack.isDamageable()){int left=stack.getMaxDamage()-stack.getDamage();drawRight(c,client,"DURABILITY  "+left+"/"+stack.getMaxDamage(),right,166);}
        }
        if(s.keystrokes){
            int bx=10,by=client.getWindow().getScaledHeight()-82;
            key(c,client,"W",bx+25,by,p.isSprinting()||client.options.forwardKey.isPressed());
            key(c,client,"A",bx,by+24,client.options.leftKey.isPressed());
            key(c,client,"S",bx+25,by+24,client.options.backKey.isPressed());
            key(c,client,"D",bx+50,by+24,client.options.rightKey.isPressed());
            key(c,client,"JUMP",bx,by+48,client.options.jumpKey.isPressed());
        }
        if(s.crosshair){
            int cx=client.getWindow().getScaledWidth()/2,cy=client.getWindow().getScaledHeight()/2;
            c.fill(cx-7,cy,cx-3,cy+1,s.accent);c.fill(cx+4,cy,cx+8,cy+1,s.accent);
            c.fill(cx,cy-7,cx+1,cy-3,s.accent);c.fill(cx,cy+4,cx+1,cy+8,s.accent);
        }
        if(s.arrayList){
            String[] keys={"fullBright","gamma","entityEsp","itemEsp","blockEsp","tracers","nametags","entityOutline","damageTint","hitParticles","worldParticles","weatherVisual","customSky","timeChanger","fog","chunkBorders","blockHighlights","selectionBox","handAnimations","viewModel","motionBlur","cameraShake","zoom","thirdPerson"};
            int ay=10;
            for(String key:keys){
                try{if(DexterClient.SETTINGS.getClass().getField(key).getBoolean(s)){
                    String name=key.replaceAll("([A-Z])"," $1").toUpperCase(java.util.Locale.ROOT);
                    int width=client.textRenderer.getWidth(name)+14;
                    panel(c,right-width,ay,width,17);c.drawTextWithShadow(client.textRenderer,name,right-width+7,ay+5,s.accent);ay+=19;
                }}catch(ReflectiveOperationException ignored){}
            }
        }
    }
    private static void drawRight(DrawContext c,MinecraftClient client,String text,int right,int y){
        int w=client.textRenderer.getWidth(text)+18;panel(c,right-w,y,w,22);c.drawTextWithShadow(client.textRenderer,text,right-w+9,y+7,0xFFE9E7F2);
    }
    private static void key(DrawContext c,MinecraftClient client,String label,int x,int y,boolean down){
        c.fill(x,y,x+22,y+20,down?DexterClient.SETTINGS.accent:0xB90B0D16);
        int w=client.textRenderer.getWidth(label);c.drawText(client.textRenderer,label,x+(22-w)/2,y+6,0xFFFFFFFF,false);
    }
    private static void panel(DrawContext c,int x,int y,int w,int h){
        c.fill(x,y,x+w,y+h,0xB90B0D16);c.fill(x,y+h-1,x+w,y+h,0xFF383044);
    }
}
