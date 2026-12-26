package com.kolokoko.animetowerdefense;

import com.kolokoko.animetowerdefense.registry.ModItems;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AnimeTowerDefense.MOD_ID)
public class AnimeTowerDefense {
    public static final String MOD_ID = "anime_tower_defense";

    public AnimeTowerDefense() {
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
