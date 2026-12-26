package com.kolokoko.animetowerdefense.registry;

import com.kolokoko.animetowerdefense.AnimeTowerDefense;
import com.kolokoko.animetowerdefense.item.SummonTicketItem;
import com.kolokoko.animetowerdefense.item.UnitCardItem;
import com.kolokoko.animetowerdefense.item.WaveBeaconItem;
import com.kolokoko.animetowerdefense.item.TowerUpgradeItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AnimeTowerDefense.MOD_ID);

    public static final RegistryObject<Item> SUMMON_TICKET = ITEMS.register(
            "summon_ticket", () -> new SummonTicketItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> UNIT_CARD = ITEMS.register(
            "unit_card", () -> new UnitCardItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WAVE_BEACON = ITEMS.register(
            "wave_beacon", () -> new WaveBeaconItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> TOWER_UPGRADE = ITEMS.register(
            "tower_upgrade", () -> new TowerUpgradeItem(new Item.Properties().stacksTo(16)));

    private ModItems() {}
}