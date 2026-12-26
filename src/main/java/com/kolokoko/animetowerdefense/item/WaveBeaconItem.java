package com.kolokoko.animetowerdefense.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.ChatFormatting;

public class WaveBeaconItem extends Item {
    public WaveBeaconItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.fail(stack);
            }

            int wave = serverPlayer.getPersistentData().getInt("atd_wave") + 1;
            serverPlayer.getPersistentData().putInt("atd_wave", wave);

            if (wave % 5 == 0) {
                spawnBoss(level, serverPlayer, wave);
            } else {
                int count = Math.min(24, 4 + wave * 2);
                for (int i = 0; i < count; i++) {
                    spawnEnemy(level, serverPlayer, wave, i);
                }
            }

            serverPlayer.getCooldowns().addCooldown(this, 20 * 25);
            serverPlayer.sendSystemMessage(Component.literal("ВОЛНА " + wave + " НАЧАЛАСЬ!")
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void spawnEnemy(Level level, ServerPlayer player, int wave, int index) {
        EntityType<? extends Monster> type;
        int choice = level.getRandom().nextInt(Math.min(3, 1 + wave / 2));
        if (choice == 0) type = EntityType.ZOMBIE;
        else if (choice == 1) type = EntityType.SKELETON;
        else type = EntityType.SPIDER;

        Mob mob = type.create(level);
        if (mob == null) return;
        placeAroundPlayer(level, player, mob, index);
        mob.setCustomName(Component.literal("Враг волны " + wave).withStyle(ChatFormatting.RED));
        mob.setCustomNameVisible(true);
        var health = mob.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(20.0D + wave * 2.0D);
            mob.setHealth((float) health.getValue());
        }
        mob.getAttribute(Attributes.ATTACK_DAMAGE);
        level.addFreshEntity(mob);
    }

    private static void spawnBoss(Level level, ServerPlayer player, int wave) {
        Mob boss = EntityType.RAVAGER.create(level);
        if (boss == null) return;
        placeAroundPlayer(level, player, boss, 0);
        boss.setCustomName(Component.literal("БОСС — ВОЛНА " + wave).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        boss.setCustomNameVisible(true);
        var health = boss.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(250.0D + wave * 20.0D);
            boss.setHealth((float) health.getValue());
        }
        level.addFreshEntity(boss);
    }

    private static void placeAroundPlayer(Level level, ServerPlayer player, Mob mob, int index) {
        double angle = (index * 2.399963229728653D) + level.getRandom().nextDouble() * 0.4D;
        double radius = 9.0D + level.getRandom().nextDouble() * 5.0D;
        int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * radius);
        int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * radius);
        BlockPos ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        mob.moveTo(x + 0.5D, ground.getY(), z + 0.5D, level.getRandom().nextFloat() * 360.0F, 0.0F);
    }
}