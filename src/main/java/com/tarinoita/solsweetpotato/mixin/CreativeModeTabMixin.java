package com.tarinoita.solsweetpotato.mixin;

import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import java.util.Collection;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts the items at the end of the game's own food tab, the same way on every loader. */
@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {
    @Shadow
    private Collection<ItemStack> displayItems;
    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @Inject(method = "buildContents", at = @At("TAIL"))
    private void solapplepie$add(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        SOLSweetPotatoItems.fillTab((CreativeModeTab) (Object) this, stack -> {
            displayItems.add(stack);
            displayItemsSearchTab.add(stack);
        });
    }
}
