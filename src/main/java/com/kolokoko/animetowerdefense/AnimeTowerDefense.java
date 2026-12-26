package com.kolokoko.animetowerdefense;

import com.kolokoko.animetowerdefense.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AnimeTowerDefense.MOD_ID)
public class AnimeTowerDefense {
    public static final String MOD_ID = "anime_tower_defense";

    public AnimeTowerDefense() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        modBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.SUMMON_TICKET);
            event.accept(ModItems.UNIT_CARD);
            event.accept(ModItems.WAVE_BEACON);
            event.accept(ModItems.TOWER_UPGRADE);
        }
    }
}