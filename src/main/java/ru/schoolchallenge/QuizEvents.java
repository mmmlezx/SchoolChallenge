package ru.schoolchallenge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class QuizEvents {
    private static final int QUESTION_INTERVAL = 20 * 120;
    private static final int ANSWER_TIME = 20 * 40;
    private static int worldTicks = 0;
    private static int nextQuestionId = 1;

    private static final Map<UUID, ActiveQuestion> ACTIVE = new HashMap<>();
    private static final Map<UUID, PlayerStats> SESSION_STATS = new LinkedHashMap<>();
    private static boolean dragonStatsReported = false;

    private QuizEvents() {}

    public static void register() {
        MinecraftForge.EVENT_BUS.register(QuizEvents.class);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        worldTicks++;

        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            ActiveQuestion active = ACTIVE.get(uuid);

            if (active != null) {
                active.ticksLeft--;
                if (active.ticksLeft <= 0) {
                    ACTIVE.remove(uuid);
                    punish(player);
                    recordWrong(player);
                    ModNetwork.showFeedback(player, false,
                        "Время вышло! Наказание применено.");
                }
            }
        }

        if (worldTicks >= QUESTION_INTERVAL) {
            worldTicks = 0;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!ACTIVE.containsKey(player.getUUID())) {
                    Question q = QuestionBank.next();
                    int id = nextQuestionId++;
                    ACTIVE.put(player.getUUID(), new ActiveQuestion(id, q, ANSWER_TIME));
                    ModNetwork.openFor(player, id, q);
                }
            }
        }
    }

    public static void submit(ServerPlayer player, int id, int answer) {
        UUID uuid = player.getUUID();
        ActiveQuestion active = ACTIVE.get(uuid);
        if (active == null || active.id != id || answer < 0 || answer > 3) return;

        ACTIVE.remove(uuid);
        if (answer == active.question.correctIndex()) {
            recordCorrect(player);
            String rewardDescription = reward(player, active.question.difficulty());
            ModNetwork.showFeedback(player, true, "Правильно! Получено: " + rewardDescription);
        } else {
            recordWrong(player);
            punish(player);
            ModNetwork.showFeedback(player, false,
                "Неправильно! Тебя подбросило вверх. Попробуй ещё раз!");
        }
    }

private static String reward(ServerPlayer player, int difficulty) {
    ThreadLocalRandom random = ThreadLocalRandom.current();
    ItemStack prize;
    String label = "";

    if (difficulty == 1) {
        prize = switch (random.nextInt(5)) {
            case 0 -> new ItemStack(Items.IRON_HELMET);
            case 1 -> new ItemStack(Items.IRON_CHESTPLATE);
            case 2 -> new ItemStack(Items.IRON_LEGGINGS);
            case 3 -> new ItemStack(Items.IRON_BOOTS);
            default -> new ItemStack(Items.IRON_PICKAXE);
        };
        player.giveExperiencePoints(8);
    } else if (difficulty == 2) {
        prize = switch (random.nextInt(6)) {
            case 0 -> new ItemStack(Items.DIAMOND_HELMET);
            case 1 -> new ItemStack(Items.DIAMOND_CHESTPLATE);
            case 2 -> new ItemStack(Items.DIAMOND_LEGGINGS);
            case 3 -> new ItemStack(Items.DIAMOND_BOOTS);
            case 4 -> new ItemStack(Items.DIAMOND_PICKAXE);
            default -> new ItemStack(Items.DIAMOND_SWORD);
        };
        prize.enchant(Enchantments.UNBREAKING, 1);
        player.giveExperiencePoints(18);
    } else if (random.nextInt(5) == 0) {
        // Редкий бонус за сложный вопрос: шанс 20%.
        prize = switch (random.nextInt(6)) {
            case 0 -> new ItemStack(Items.NETHERITE_HELMET);
            case 1 -> new ItemStack(Items.NETHERITE_CHESTPLATE);
            case 2 -> new ItemStack(Items.NETHERITE_LEGGINGS);
            case 3 -> new ItemStack(Items.NETHERITE_BOOTS);
            case 4 -> new ItemStack(Items.NETHERITE_PICKAXE);
            default -> new ItemStack(Items.NETHERITE_SWORD);
        };

        if (prize.is(Items.NETHERITE_HELMET) || prize.is(Items.NETHERITE_CHESTPLATE)
            || prize.is(Items.NETHERITE_LEGGINGS) || prize.is(Items.NETHERITE_BOOTS)) {
            prize.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
            prize.enchant(Enchantments.UNBREAKING, 3);
        } else if (prize.is(Items.NETHERITE_PICKAXE)) {
            prize.enchant(Enchantments.BLOCK_EFFICIENCY, 4);
            prize.enchant(Enchantments.UNBREAKING, 3);
            prize.enchant(Enchantments.BLOCK_FORTUNE, 2);
        } else {
            prize.enchant(Enchantments.SHARPNESS, 4);
            prize.enchant(Enchantments.UNBREAKING, 3);
            prize.enchant(Enchantments.FIRE_ASPECT, 2);
        }
        player.giveExperiencePoints(60);
        label = "ЛЕГЕНДАРНАЯ НАГРАДА! ";
    } else {
        prize = switch (random.nextInt(7)) {
            case 0 -> new ItemStack(Items.DIAMOND_CHESTPLATE);
            case 1 -> new ItemStack(Items.DIAMOND_LEGGINGS);
            case 2 -> new ItemStack(Items.DIAMOND_BOOTS);
            case 3 -> new ItemStack(Items.DIAMOND_HELMET);
            case 4 -> new ItemStack(Items.DIAMOND_PICKAXE);
            case 5 -> new ItemStack(Items.DIAMOND_SWORD);
            default -> new ItemStack(Items.DIAMOND_AXE);
        };

        if (prize.is(Items.DIAMOND_HELMET) || prize.is(Items.DIAMOND_CHESTPLATE)
            || prize.is(Items.DIAMOND_LEGGINGS) || prize.is(Items.DIAMOND_BOOTS)) {
            prize.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 2);
        } else if (prize.is(Items.DIAMOND_PICKAXE)) {
            prize.enchant(Enchantments.BLOCK_EFFICIENCY, 2);
            prize.enchant(Enchantments.UNBREAKING, 2);
        } else {
            prize.enchant(Enchantments.SHARPNESS, 2);
            prize.enchant(Enchantments.UNBREAKING, 2);
        }
        player.giveExperiencePoints(30);
    }

    player.getInventory().add(prize);
    return label + prize.getHoverName().getString() + " и бонусный опыт";
}

    private static PlayerStats statsFor(ServerPlayer player) {
        return SESSION_STATS.computeIfAbsent(player.getUUID(),
            id -> new PlayerStats(player.getGameProfile().getName()));
    }

    private static void recordCorrect(ServerPlayer player) {
        statsFor(player).correct++;
    }

    private static void recordWrong(ServerPlayer player) {
        statsFor(player).wrong++;
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        ACTIVE.clear();
        SESSION_STATS.clear();
        worldTicks = 0;
        nextQuestionId = 1;
        dragonStatsReported = false;
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EnderDragon) || dragonStatsReported) return;

        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;

        dragonStatsReported = true;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            statsFor(player);
        }
        server.getPlayerList().broadcastSystemMessage(
            Component.literal("§6§lSchool Challenge — итоги после победы над Эндер-драконом!"),
            false
        );

        if (SESSION_STATS.isEmpty()) {
            server.getPlayerList().broadcastSystemMessage(
                Component.literal("§7За эту сессию никто не ответил на вопросы."),
                false
            );
            return;
        }

        for (PlayerStats stats : SESSION_STATS.values()) {
            server.getPlayerList().broadcastSystemMessage(
                Component.literal("§e" + stats.playerName + " §aПравильно: " + stats.correct
                    + " §cНеправильно: " + stats.wrong),
                false
            );
        }
    }

    private static final class PlayerStats {
        final String playerName;
        int correct;
        int wrong;

        PlayerStats(String playerName) {
            this.playerName = playerName;
        }
    }

    private static void punish(ServerPlayer player) {
        player.push(0.0, 1.25, 0.0);
        player.hurtMarked = true;
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20 * 5, 0));
    }

    private static class ActiveQuestion {
        final int id;
        final Question question;
        int ticksLeft;

        ActiveQuestion(int id, Question question, int ticks) {
            this.id = id;
            this.question = question;
            this.ticksLeft = ticks;
        }
    }
}
