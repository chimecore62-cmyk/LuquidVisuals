package com.liquidvisuals;

import com.liquidvisuals.gui.LiquidClickGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = LiquidVisualsMod.MODID, name = LiquidVisualsMod.NAME, version = LiquidVisualsMod.VERSION)
public class LiquidVisualsMod {
    public static final String MODID = "liquidvisuals";
    public static final String NAME = "LiquidVisuals";
    public static final String VERSION = "1.0";

    public static KeyBinding openGuiKey;
    public static boolean hudEnabled = true;
    public static boolean glassBlurEnabled = true;
    public static boolean showFps = true;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        openGuiKey = new KeyBinding("Liquid Glass GUI", Keyboard.KEY_RSHIFT, NAME);
        ClientRegistry.registerKeyBinding(openGuiKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openGuiKey.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new LiquidClickGui());
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT || !hudEnabled) return;
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);

        int x = 8;
        int y = 8;
        int w = 138;
        int h = 24;

        drawGlassPanel(x, y, w, h, 0x88162238, 0x55FFFFFF);
        mc.fontRendererObj.drawStringWithShadow("LiquidVisuals", x + 8, y + 4, 0xFFFFFFFF);
        if (showFps) {
            String fpsText = "FPS: " + Minecraft.getDebugFPS();
            mc.fontRendererObj.drawStringWithShadow(fpsText, x + 8, y + 14, 0xFFB8E2FF);
        }
    }

    public static void drawGlassPanel(int left, int top, int rightOffset, int height, int fillColor, int borderColor) {
        int right = left + rightOffset;
        int bottom = top + height;

        drawRect(left, top, right, bottom, fillColor);
        drawRect(left + 1, top, right - 1, top + 1, borderColor);
        drawRect(left, top, left + 1, bottom, 0x33FFFFFF);
        drawRect(right - 1, top, right, bottom, 0x33FFFFFF);
        drawRect(left, bottom - 1, right, bottom, 0x33FFFFFF);
    }

    public static void drawRect(int left, int top, int right, int bottom, int color) {
        if (left < right) { int i = left; left = right; right = i; }
        if (top < bottom) { int j = top; top = bottom; bottom = j; }

        float f3 = (float) (color >> 24 & 255) / 255.0F;
        float f = (float) (color >> 16 & 255) / 255.0F;
        float f1 = (float) (color >> 8 & 255) / 255.0F;
        float f2 = (float) (color & 255) / 255.0F;

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(f, f1, f2, f3);
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);
        worldrenderer.pos((double) left, (double) bottom, 0.0D).endVertex();
        worldrenderer.pos((double) right, (double) bottom, 0.0D).endVertex();
        worldrenderer.pos((double) right, (double) top, 0.0D).endVertex();
        worldrenderer.pos((double) left, (double) top, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }
}
