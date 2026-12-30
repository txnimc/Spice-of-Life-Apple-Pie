package com.tarinoita.solsweetpotato.platform.forge;

// Forge 1.20.1 (ModDevGradle Legacy). Later versions are NeoForge only.
//? forge {
/*import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.SOLSweetPotatoClient;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.command.FoodListCommand;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.RegisterEvent;

@Mod(SOLSweetPotato.MOD_ID)
public final class ForgeEntry implements Platform {
    public ForgeEntry() {
        SOLSweetPotato.init(this);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.ITEM)) SOLSweetPotatoItems.registerItems((id, item) -> event.register(Registries.ITEM, id, () -> item));
            else if (event.getRegistryKey().equals(Registries.MENU)) SOLSweetPotatoItems.registerMenus((id, menu) -> event.register(Registries.MENU, id, () -> menu));
        });
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> FoodListCommand.register(event.getDispatcher()));
        MinecraftForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Finish event) -> {
            if (event.getEntity() instanceof ServerPlayer player) FoodTracker.onFoodEaten(player, event.getItem());
        });
        if (isClient()) {
            SOLSweetPotatoClient.init();
            modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ForgeClient::registerScreens));
        }
    }

    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public boolean isClient() {
        return FMLEnvironment.dist == Dist.CLIENT;
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public ItemStack finishedEating(ServerPlayer player, ItemStack food, ItemStack left) {
        return ForgeEventFactory.onItemUseFinish(player, food, 0, left);
    }
}
*///?}
