package com.kolokoko.animetowerdefense.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;

import java.util.List;

public class UnitCardItem extends Item {
    public UnitCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        String unitName = stack.getOrCreateTag().getString("atd_unit_name");
        if (unitName.isBlank()) {
            if (context.getPlayer() != null) {
                context.getPlayer().sendSystemMessage(Component.literal("Эта карта пустая. Используй билет призыва."));
            }
            return InteractionResult.FAIL;
        }

        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(placePos).isAir() || !level.getBlockState(placePos.above()).isAir()) {
            if (context.getPlayer() != null) {
                context.getPlayer().sendSystemMessage(Component.literal("Для бойца нужно два свободных блока."));
            }
            return InteractionResult.FAIL;
        }

        ArmorStand stand = EntityType.ARMOR_STAND.create(level);
        if (stand == null) return InteractionResult.FAIL;

        var tag = stack.getOrCreateTag();
        String rarity = tag.getString("atd_unit_rarity");
        float damage = Math.max(1.0F, tag.getFloat("atd_unit_damage"));
        double range = Math.max(2.0D, tag.getDouble("atd_unit_range"));
        int cooldown = Math.max(5, tag.getInt("atd_unit_cooldown"));

        stand.moveTo(placePos.getX() + 0.5D, placePos.getY(), placePos.getZ() + 0.5D,
                context.getPlayer() == null ? 0.0F : context.getPlayer().getYRot(), 0.0F);
        stand.setCustomName(Component.literal(unitName + " [" + rarity + "]").withStyle(ChatFormatting.AQUA));
        stand.setCustomNameVisible(true);
        stand.setShowArms(true);
        stand.setNoBasePlate(true);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.setSilent(true);
        applyVisualEquipment(stand, unitName);
        stand.getPersistentData().putBoolean("atd_tower", true);
        stand.getPersistentData().putFloat("atd_damage", damage);
        stand.getPersistentData().putDouble("atd_range", range);
        stand.getPersistentData().putInt("atd_cooldown", cooldown);
        stand.getPersistentData().putLong("atd_next_attack", 0L);
        stand.getPersistentData().putString("atd_owner", context.getPlayer() == null ? "" : context.getPlayer().getUUID().toString());

        if (!level.addFreshEntity(stand)) return InteractionResult.FAIL;

        if (context.getPlayer() instanceof ServerPlayer player) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.sendSystemMessage(Component.literal(unitName + " размещён! Он автоматически атакует монстров поблизости.")
                    .withStyle(ChatFormatting.GREEN));
        }
        return InteractionResult.CONSUME;
    }

    private static void applyVisualEquipment(ArmorStand stand, String unitName) {
        if (unitName.contains("Yuji")) {
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
            stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        } else if (unitName.contains("Ichigo")) {
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        } else if (unitName.contains("Denji")) {
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        } else if (unitName.contains("Tanjiro")) {
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        } else if (unitName.contains("Gojo")) {
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.END_ROD));
        } else {
            stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
            stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BLAZE_ROD));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        var tag = stack.getTag();
        if (tag == null || !tag.contains("atd_unit_name")) {
            tooltip.add(Component.literal("Пустая карта").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("Используй билет призыва").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.literal("Редкость: " + tag.getString("atd_unit_rarity")).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Урон: " + tag.getFloat("atd_unit_damage")).withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("Радиус: " + tag.getDouble("atd_unit_range")).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("ПКМ по блоку — разместить бойца").withStyle(ChatFormatting.YELLOW));
    }
}