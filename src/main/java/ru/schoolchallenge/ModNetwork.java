package ru.schoolchallenge;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(SchoolChallenge.MOD_ID, "main"),
        () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals
    );

    private static int id = 0;
    private ModNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(id++, OpenQuestionPacket.class,
            OpenQuestionPacket::encode, OpenQuestionPacket::decode, OpenQuestionPacket::handle);
        CHANNEL.registerMessage(id++, AnswerPacket.class,
            AnswerPacket::encode, AnswerPacket::decode, AnswerPacket::handle);
        CHANNEL.registerMessage(id++, FeedbackPacket.class,
            FeedbackPacket::encode, FeedbackPacket::decode, FeedbackPacket::handle);
    }

    public static void openFor(net.minecraft.server.level.ServerPlayer player, int questionId, Question q) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
            new OpenQuestionPacket(questionId, q.text(), q.options(), 40));
    }

    public static void showFeedback(net.minecraft.server.level.ServerPlayer player,
                                    boolean correct, String message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
            new FeedbackPacket(correct, message));
    }

    public static class OpenQuestionPacket {
        final int questionId;
        final String question;
        final String[] options;
        final int seconds;

        OpenQuestionPacket(int id, String q, String[] opts, int seconds) {
            questionId = id;
            question = q;
            options = opts.clone();
            this.seconds = seconds;
        }

        static void encode(OpenQuestionPacket p, FriendlyByteBuf b) {
            b.writeVarInt(p.questionId);
            b.writeUtf(p.question);
            for (String option : p.options) b.writeUtf(option);
            b.writeVarInt(p.seconds);
        }

        static OpenQuestionPacket decode(FriendlyByteBuf b) {
            int id = b.readVarInt();
            String q = b.readUtf();
            String[] opts = new String[4];
            for (int i = 0; i < 4; i++) opts[i] = b.readUtf();
            return new OpenQuestionPacket(id, q, opts, b.readVarInt());
        }

        static void handle(OpenQuestionPacket p, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> net.minecraft.client.Minecraft.getInstance()
                .setScreen(new QuestionScreen(p.questionId, p.question, p.options, p.seconds)));
            ctx.setPacketHandled(true);
        }
    }

    public static class AnswerPacket {
        final int questionId;
        final int answer;

        AnswerPacket(int id, int answer) {
            questionId = id;
            this.answer = answer;
        }

        static void encode(AnswerPacket p, FriendlyByteBuf b) {
            b.writeVarInt(p.questionId);
            b.writeVarInt(p.answer);
        }

        static AnswerPacket decode(FriendlyByteBuf b) {
            return new AnswerPacket(b.readVarInt(), b.readVarInt());
        }

        static void handle(AnswerPacket p, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> {
                if (ctx.getSender() != null) {
                    QuizEvents.submit(ctx.getSender(), p.questionId, p.answer);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static class FeedbackPacket {
        final boolean correct;
        final String message;

        FeedbackPacket(boolean correct, String message) {
            this.correct = correct;
            this.message = message;
        }

        static void encode(FeedbackPacket p, FriendlyByteBuf b) {
            b.writeBoolean(p.correct);
            b.writeUtf(p.message);
        }

        static FeedbackPacket decode(FriendlyByteBuf b) {
            return new FeedbackPacket(b.readBoolean(), b.readUtf());
        }

        static void handle(FeedbackPacket p, Supplier<NetworkEvent.Context> s) {
            NetworkEvent.Context ctx = s.get();
            ctx.enqueueWork(() -> FeedbackOverlay.show(p.correct, p.message));
            ctx.setPacketHandled(true);
        }
    }
}
