package com.tarinoita.solsweetpotato.platform.neoforge;

//? neoforge {
/*import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.command.FoodListCommand;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import java.nio.file.Path;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(SOLSweetPotato.MOD_ID)
public final class NeoForgeEntry implements Platform {
    private final Dist dist;

    public NeoForgeEntry(IEventBus modBus, Dist dist) {
        this.dist = dist;
        SOLSweetPotato.init(this);
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.ITEM)) SOLSweetPotatoItems.registerItems((id, item) -> event.register(Registries.ITEM, id, () -> item));
            else if (event.getRegistryKey().equals(Registries.MENU)) SOLSweetPotatoItems.registerMenus((id, menu) -> event.register(Registries.MENU, id, () -> menu));
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> FoodListCommand.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((LivingEntityUseItemEvent.Finish event) -> {
            if (event.getEntity() instanceof ServerPlayer player) FoodTracker.onFoodEaten(player, event.getItem());
        });
    }

    @Override
    public String loader() {
        return "neoforge";
    }

    @Override
    public boolean isClient() {
        return dist.isClient();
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
        return EventHooks.onItemUseFinish(player, food, 0, left);
    }
}
*///?}
