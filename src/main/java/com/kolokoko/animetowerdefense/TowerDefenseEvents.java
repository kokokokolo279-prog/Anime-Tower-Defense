package com.kolokoko.animetowerdefense;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = AnimeTowerDefense.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TowerDefenseEvents {
    private TowerDefenseEvents() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Set<UUID> processed = new HashSet<>();

        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            ServerLevel level = player.serverLevel();
            for (ArmorStand tower : level.getEntitiesOfClass(ArmorStand.class,
                    player.getBoundingBox().inflate(48.0D),
                    stand -> stand.getPersistentData().getBoolean("atd_tower"))) {
                if (!processed.add(tower.getUUID())) continue;
                attackNearbyMonster(level, tower);
            }
        }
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
        target.hurt(level.damageSources().magic(), damage);
        level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.6D,
                target.getZ(), 7, 0.25D, 0.25D, 0.25D, 0.03D);
    }
}