package ru.sansrus.shadowitem.mixin.inventory;

import net.minecraft.inventory.SimpleInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.sansrus.shadowitem.LinkRegistry;

@Mixin(SimpleInventory.class)
public abstract class SimpleInventoryMixin {

    @Inject(method = "markDirty", at = @At("TAIL"))
    private void shadowitem$onMarkDirty(CallbackInfo ci) {
        SimpleInventory self = (SimpleInventory) (Object) this;
        LinkRegistry.syncInventory(self);
    }
}
