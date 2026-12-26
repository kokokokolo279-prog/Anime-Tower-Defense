package com.kolokoko.animetowerdefense.item;

import com.kolokoko.animetowerdefense.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

public class SummonTicketItem extends Item {
    private static final List<Unit> UNITS = List.of(
            new Unit("Yuji Itadori", "Common", ChatFormatting.WHITE, 30, 3.0F, 6.0D, 25),
            new Unit("Ichigo Kurosaki", "Rare", ChatFormatting.BLUE, 22, 5.0F, 8.0D, 22),
            new Unit("Denji", "Epic", ChatFormatting.DARK_PURPLE, 18, 7.0F, 5.0D, 18),
            new Unit("Tanjiro Kamado", "Epic", ChatFormatting.DARK_PURPLE, 15, 6.0F, 8.0D, 20),
            new Unit("Satoru Gojo", "Legendary", ChatFormatting.GOLD, 10, 14.0F, 10.0D, 14),
            new Unit("Kisuke Urahara", "Mythic", ChatFormatting.LIGHT_PURPLE, 5, 18.0F, 9.0D, 12)
    );

    public SummonTicketItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ticket = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            Unit unit = rollUnit(level);
            ItemStack card = new ItemStack(ModItems.UNIT_CARD.get());
            card.getOrCreateTag().putString("atd_unit_name", unit.name);
            card.getOrCreateTag().putString("atd_unit_rarity", unit.rarity);
            card.getOrCreateTag().putFloat("atd_unit_damage", unit.damage);
            card.getOrCreateTag().putDouble("atd_unit_range", unit.range);
            card.getOrCreateTag().putInt("atd_unit_cooldown", unit.cooldown);
            card.setHoverName(Component.literal(unit.name + " [" + unit.rarity + "]").withStyle(unit.color));

            if (!serverPlayer.getInventory().add(card)) {
                serverPlayer.drop(card, false);
            }
            if (!serverPlayer.getAbilities().instabuild) {
                ticket.shrink(1);
            }
            serverPlayer.sendSystemMessage(Component.literal("Призыв: " + unit.name + " — " + unit.rarity)
                    .withStyle(unit.color));
        }
        return InteractionResultHolder.sidedSuccess(ticket, level.isClientSide);
    }

    private static Unit rollUnit(Level level) {
        int total = UNITS.stream().mapToInt(Unit::weight).sum();
        int roll = level.getRandom().nextInt(total);
        for (Unit unit : UNITS) {
            roll -= unit.weight;
            if (roll < 0) return unit;
        }
        return UNITS.get(0);
    }

    private record Unit(String name, String rarity, ChatFormatting color, int weight,
                        float damage, double range, int cooldown) {}
}