package ru.schoolchallenge;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuestionScreen extends Screen {
    private final int questionId;
    private final String question;
    private final String[] options;
    private final int totalSeconds;
    private int ticksRemaining;
    private boolean answered = false;

    public QuestionScreen(int id, String question, String[] options, int seconds) {
        super(Component.literal("School Challenge"));
        this.questionId = id;
        this.question = question;
        this.options = options.clone();
        this.totalSeconds = Math.max(1, seconds);
        this.ticksRemaining = this.totalSeconds * 20;
    }

    @Override
    protected void init() {
        int left = (this.width - 220) / 2;
        int top = this.height / 2 + 2;
        for (int i = 0; i < 4; i++) {
            final int answer = i;
            int x = left + (i % 2) * 112;
            int y = top + (i / 2) * 27;
            this.addRenderableWidget(Button.builder(Component.literal(options[i]), b -> {
                if (!answered) {
                    answered = true;
                    ModNetwork.CHANNEL.sendToServer(new ModNetwork.AnswerPacket(questionId, answer));
                    this.onClose();
                }
            }).bounds(x, y, 108, 20).build());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!answered && ticksRemaining > 0) ticksRemaining--;
        if (ticksRemaining <= 0) {
            answered = true;
            this.onClose();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int w = 270, h = 132;
        int x = (this.width - w) / 2, y = this.height / 2 - 78;

        graphics.fill(x, y, x + w, y + h, 0xE8201238);
        graphics.fill(x, y, x + w, y + 4, 0xFFB66CFF);
        graphics.drawCenteredString(this.font, "ШКОЛЬНЫЙ ВЫЗОВ",
            this.width / 2, y + 12, 0xFFE7C8FF);
        graphics.drawCenteredString(this.font, question,
            this.width / 2, y + 34, 0xFFFFFFFF);

        int seconds = (ticksRemaining + 19) / 20;
        int barX = x + 25, barY = y + 55, barW = w - 50;
        graphics.fill(barX, barY, barX + barW, barY + 8, 0xFF49345F);
        int filled = (int)(barW * Math.max(0, ticksRemaining) / (float)(totalSeconds * 20));
        int barColor = seconds <= 10 ? 0xFFFF5555 : 0xFFB66CFF;
        graphics.fill(barX, barY, barX + filled, barY + 8, barColor);
        graphics.drawCenteredString(this.font, "Осталось: " + seconds + " сек.",
            this.width / 2, y + 69, seconds <= 10 ? 0xFFFF7777 : 0xFFFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
