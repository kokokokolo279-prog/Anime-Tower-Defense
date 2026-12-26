package com.kolokoko.animetowerdefense.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TowerUpgradeItem extends Item {
    public TowerUpgradeItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                   InteractionHand hand) {
        if (!(target instanceof ArmorStand tower) || !tower.getPersistentData().getBoolean("atd_tower"))
            return InteractionResult.PASS;

        Level level = player.level();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        var data = tower.getPersistentData();
        if (!player.getUUID().toString().equals(data.getString("atd_owner"))) {
            player.sendSystemMessage(Component.literal("Ты не владелец этого бойца.")
                    .withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }
        int currentLevel = Math.max(1, data.getInt("atd_level"));
        if (currentLevel >= 3) {
            player.sendSystemMessage(Component.literal("Этот боец уже достиг максимального уровня!")
                    .withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        int nextLevel = currentLevel + 1;
        float damage = data.getFloat("atd_damage") * 1.4F;
        double range = data.getDouble("atd_range") + 1.0D;
        int cooldown = Math.max(5, data.getInt("atd_cooldown") - 2);
        data.putInt("atd_level", nextLevel);
        data.putFloat("atd_damage", damage);
        data.putDouble("atd_range", range);
        data.putInt("atd_cooldown", cooldown);

        Component oldName = tower.getCustomName();
        String name = oldName == null ? "Боец" : oldName.getString().replaceAll(" ★[0-9]+$", "");
        tower.setCustomName(Component.literal(name + " ★" + nextLevel).withStyle(ChatFormatting.AQUA));
        tower.setCustomNameVisible(true);

        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.sendSystemMessage(Component.literal("Улучшение " + nextLevel + "/3! Урон: "
                + String.format(java.util.Locale.ROOT, "%.1f", damage)
                + " | Радиус: " + String.format(java.util.Locale.ROOT, "%.1f", range))
                .withStyle(ChatFormatting.GREEN));
        return InteractionResult.CONSUME;
    }
}