package com.tarinoita.solsweetpotato.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tarinoita.solsweetpotato.client.TooltipHandler;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @ModifyReturnValue(method = "getTooltipLines", at = @At("RETURN"))
    private List<Component> solapplepie$diversity(List<Component> tooltip) {
        return TooltipHandler.add((ItemStack) (Object) this, tooltip);
    }
}
