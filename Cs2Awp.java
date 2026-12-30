package com.dr1xx.cs2awp;

import com.dr1xx.cs2awp.item.AwpItem;
import com.dr1xx.cs2awp.network.AwpNetwork;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(Cs2Awp.MOD_ID)
public final class Cs2Awp {
    public static final String MOD_ID = "cs2awp";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<AwpItem> AWP =
            ITEMS.register("awp", () -> new AwpItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AWP_AMMO =
            ITEMS.register("awp_ammo", () -> new Item(new Item.Properties()));

    public Cs2Awp() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        modBus.addListener(Cs2Awp::onCommonSetup);
        modBus.addListener(Cs2Awp::onBuildTabs);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AwpConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, AwpConfig.CLIENT_SPEC);
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(AwpNetwork::register);
    }

    private static void onBuildTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(AWP.get());
            event.accept(AWP_AMMO.get());
        }
    }
}
