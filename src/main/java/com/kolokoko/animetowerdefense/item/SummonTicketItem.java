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
import java.util.Random;

public class SummonTicketItem extends Item {
    private static final Random RANDOM = new Random();

    private static final List<Unit> UNITS = List.of(
            new Unit("Yuji Itadori", "Common", ChatFormatting.WHITE, 30),
            new Unit("Ichigo Kurosaki", "Rare", ChatFormatting.BLUE, 22),
            new Unit("Denji", "Epic", ChatFormatting.DARK_PURPLE, 18),
            new Unit("Tanjiro Kamado", "Epic", ChatFormatting.DARK_PURPLE, 15),
            new Unit("Satoru Gojo", "Legendary", ChatFormatting.GOLD, 10),
            new Unit("Kisuke Urahara", "Mythic", ChatFormatting.LIGHT_PURPLE, 5)
    );

    public SummonTicketItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack ticket = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            Unit unit = rollUnit();
            ItemStack card = new ItemStack(ModItems.UNIT_CARD.get());
            card.setHoverName(Component.literal(unit.name + " [" + unit.rarity + "]")
                    .withStyle(unit.color));
            if (!serverPlayer.getInventory().add(card)) {
                serverPlayer.drop(card, false);
            }
            ticket.shrink(1);
            serverPlayer.sendSystemMessage(Component.literal("Summon: " + unit.name + " — " + unit.rarity)
                    .withStyle(unit.color));
        }
        return InteractionResultHolder.sidedSuccess(ticket, level.isClientSide());
    }

    private static Unit rollUnit() {
        int total = UNITS.stream().mapToInt(Unit::weight).sum();
        int roll = RANDOM.nextInt(total);
        for (Unit unit : UNITS) {
            roll -= unit.weight;
            if (roll < 0) return unit;
        }
        return UNITS.get(0);
    }

    private record Unit(String name, String rarity, ChatFormatting color, int weight) {}
}
