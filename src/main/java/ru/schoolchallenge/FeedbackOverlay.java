package ru.schoolchallenge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SchoolChallenge.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FeedbackOverlay {
    private static String message = "";
    private static boolean correct = false;
    private static int ticksLeft = 0;

    private FeedbackOverlay() {}

    public static void show(boolean isCorrect, String text) {
        correct = isCorrect;
        message = text;
        ticksLeft = 20 * 4;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ticksLeft > 0) {
            ticksLeft--;
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (ticksLeft <= 0 || message.isEmpty()) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.font == null) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int boxWidth = Math.min(screenWidth - 20, 360);
        int boxHeight = 42;
        int left = (screenWidth - boxWidth) / 2;
        int top = 18;

        int background = correct ? 0xE0205030 : 0xE05A2020;
        int accent = correct ? 0xFF55DD88 : 0xFFFF6666;

        graphics.fill(left, top, left + boxWidth, top + boxHeight, background);
        graphics.fill(left, top, left + 4, top + boxHeight, accent);

        String title = correct ? "ПРАВИЛЬНО!" : "ОЙ! НЕПРАВИЛЬНО";
        graphics.drawCenteredString(minecraft.font, title,
            screenWidth / 2, top + 6, 0xFFFFFFFF);

        graphics.drawCenteredString(minecraft.font, message,
            screenWidth / 2, top + 23, 0xFFFFFFFF);
    }
}
