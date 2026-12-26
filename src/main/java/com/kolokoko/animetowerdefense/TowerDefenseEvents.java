package com.kolokoko.animetowerdefense;

import com.kolokoko.animetowerdefense.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = AnimeTowerDefense.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TowerDefenseEvents {
    private TowerDefenseEvents() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("atd")
                .then(Commands.literal("stats")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            int coins = player.getPersistentData().getInt("atd_coins");
                            int wave = player.getPersistentData().getInt("atd_wave");
                            player.sendSystemMessage(Component.literal("=== ANIME TOWER DEFENSE ===")
                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
                            player.sendSystemMessage(Component.literal("Монеты: " + coins)
                                    .withStyle(ChatFormatting.YELLOW));
                            player.sendSystemMessage(Component.literal("Текущая волна: " + wave)
                                    .withStyle(ChatFormatting.RED));
                            return 1;
                        }))
                .then(Commands.literal("shop")
                        .then(Commands.literal("ticket")
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    int coins = player.getPersistentData().getInt("atd_coins");
                                    int price = 100;
                                    if (coins < price) {
                                        player.sendSystemMessage(Component.literal("Нужно 100 монет. Сейчас у тебя: " + coins)
                                                .withStyle(ChatFormatting.RED));
                                        return 0;
                                    }
                                    player.getPersistentData().putInt("atd_coins", coins - price);
                                    ItemStack ticket = new ItemStack(ModItems.SUMMON_TICKET.get());
                                    if (!player.getInventory().add(ticket)) {
                                        player.drop(ticket, false);
                                    }
                                    player.sendSystemMessage(Component.literal("Куплен билет призыва за 100 монет!")
                                            .withStyle(ChatFormatting.GREEN));
                                    return 1;
                                }))));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Set<UUID> processed = new HashSet<>();

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            ServerLevel level = player.serverLevel();
            for (ArmorStand tower : level.getEntitiesOfClass(ArmorStand.class,
                    player.getBoundingBox().inflate(48.0D),
                    stand -> stand.getPersistentData().getBoolean("atd_tower"))) {
                if (processed.add(tower.getUUID())) {
                    attackNearbyMonster(level, tower);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMonsterKilled(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Monster)) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        int coins = player.getPersistentData().getInt("atd_coins") + 10;
        player.getPersistentData().putInt("atd_coins", coins);
        player.displayClientMessage(
                Component.literal("+10 монет | Баланс: " + coins).withStyle(ChatFormatting.GOLD), true);
    }

    private static void attackNearbyMonster(ServerLevel level, ArmorStand tower) {
        var data = tower.getPersistentData();
        long now = level.getGameTime();
        if (now < data.getLong("atd_next_attack")) return;

        double range = Math.max(2.0D, data.getDouble("atd_range"));
        AABB area = tower.getBoundingBox().inflate(range, Math.max(3.0D, range / 2.0D), range);
        Monster target = level.getEntitiesOfClass(Monster.class, area, Mob::isAlive).stream()
                .min((a, b) -> Double.compare(a.distanceToSqr(tower), b.distanceToSqr(tower)))
                .orElse(null);
        if (target == null) return;

        float damage = Math.max(1.0F, data.getFloat("atd_damage"));
        int cooldown = Math.max(5, data.getInt("atd_cooldown"));
        data.putLong("atd_next_attack", now + cooldown);

        ServerPlayer owner = null;
        String ownerId = data.getString("atd_owner");
        if (!ownerId.isBlank()) {
            try {
                owner = level.getServer().getPlayerList().getPlayer(UUID.fromString(ownerId));
            } catch (IllegalArgumentException ignored) {
                owner = null;
            }
        }

        if (owner != null) {
            target.hurt(level.damageSources().playerAttack(owner), damage);
        } else {
            target.hurt(level.damageSources().magic(), damage);
        }

        level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.6D,
                target.getZ(), 7, 0.25D, 0.25D, 0.25D, 0.03D);
    }
}
