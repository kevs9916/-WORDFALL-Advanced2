package com.kevs.worldfall;

import com.mojang.brigadier.Command;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(WorldfallMod.MOD_ID)
public final class WorldfallMod {
    public static final String MOD_ID = "worldfall";
    private static int stage = 0;
    private static int stageTicks = 0;
    private static boolean devastationConfirmed = false;

    public WorldfallMod() {}

    @net.neoforged.fml.common.EventBusSubscriber(modid = MOD_ID)
    public static final class Events {
        @SubscribeEvent
        public static void registerCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("worldfall")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("start").executes(ctx -> setStage(ctx.getSource().getLevel().getServer(), 1, "CONTACTO: una segunda Tierra ha sido detectada.")))
                .then(Commands.literal("approach").executes(ctx -> setStage(ctx.getSource().getLevel().getServer(), 2, "APROXIMACIÓN: el planeta enemigo se acerca.")))
                .then(Commands.literal("crimson").executes(ctx -> setStage(ctx.getSource().getLevel().getServer(), 3, "ALERTA: atmósfera roja. Colisión inminente.")))
                .then(Commands.literal("impact").executes(ctx -> setStage(ctx.getSource().getLevel().getServer(), 4, "IMPACTO: comienza la secuencia de colisión. La devastación del terreno aún requiere confirmación.")))
                .then(Commands.literal("confirm").executes(ctx -> {
                    devastationConfirmed = true;
                    ctx.getSource().sendSuccess(() -> Component.literal("WORDFALL: confirmación recibida. Se activa el protocolo de devastación visual; esta compilación no borra bloques del mundo." ).withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
                    return Command.SINGLE_SUCCESS;
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    stage = 0; stageTicks = 0; devastationConfirmed = false;
                    for (ServerLevel level : ctx.getSource().getServer().getAllLevels()) {
                        level.setWeatherParameters(6000, 0, false, false);
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("WORDFALL reiniciado."), true);
                    return Command.SINGLE_SUCCESS;
                }))
            );
        }

        private static int setStage(net.minecraft.server.MinecraftServer server, int newStage, String message) {
            stage = newStage;
            stageTicks = 0;
            if (newStage >= 3) {
                for (ServerLevel level : server.getAllLevels()) {
                    level.setWeatherParameters(12000, 12000, true, true);
                    level.setDayTime(18000);
                }
            }
            server.getPlayerList().broadcastSystemMessage(Component.literal("[WORDFALL] " + message).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), false);
            return Command.SINGLE_SUCCESS;
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            if (stage == 0) return;
            stageTicks++;
            var server = event.getServer();
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerLevel level = player.serverLevel();
                if (stage >= 1) renderPlanetHint(level, player, stage);
                if (stage >= 3 && stageTicks % 12 == 0) {
                    level.sendParticles(ParticleTypes.ASH, player.getX(), player.getY() + 12, player.getZ(), 28, 18, 8, 18, 0.02);
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 2, player.getZ(), 8, 5, 1, 5, 0.01);
                }
                if (stage == 4) {
                    if (stageTicks % 8 == 0) {
                        level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 35, player.getZ(), 12, 20, 16, 20, 0.1);
                        level.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 35, player.getZ(), 1, 0, 0, 0, 0);
                    }
                    if (stageTicks == 100) {
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 160, 1, false, false, true));
                        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS, 100, 4, false, false, true));
                        player.sendSystemMessage(Component.literal("...silencio...").withStyle(ChatFormatting.WHITE, ChatFormatting.BOLD));
                    }
                }
            }
        }

        private static void renderPlanetHint(ServerLevel level, ServerPlayer player, int currentStage) {
            // Procedural particle globe above and in front of each player. This is a placeholder
            // until the custom client-side textured planet renderer is implemented.
            double forwardX = -Math.sin(Math.toRadians(player.getYRot()));
            double forwardZ = Math.cos(Math.toRadians(player.getYRot()));
            double cx = player.getX() + forwardX * 62;
            double cy = player.getY() + 44;
            double cz = player.getZ() + forwardZ * 62;
            double radius = switch (currentStage) {
                case 1 -> 7.0;
                case 2 -> 12.0;
                case 3 -> 19.0;
                default -> Math.min(28.0, 19.0 + stageTicks * 0.08);
            };
            if (stageTicks % 3 != 0) return;
            int points = currentStage >= 3 ? 42 : 28;
            for (int i = 0; i < points; i++) {
                double y = 1.0 - (2.0 * (i + 0.5) / points);
                double ring = Math.sqrt(1.0 - y * y);
                double theta = Math.PI * (1.0 + Math.sqrt(5.0)) * i;
                double x = Math.cos(theta) * ring;
                double z = Math.sin(theta) * ring;
                var particle = currentStage >= 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD;
                level.sendParticles(particle, cx + x * radius, cy + y * radius, cz + z * radius, 1, 0, 0, 0, 0);
            }
        }
    }
}
