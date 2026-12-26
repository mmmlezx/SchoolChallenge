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
