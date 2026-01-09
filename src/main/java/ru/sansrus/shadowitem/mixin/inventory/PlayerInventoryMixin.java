package ru.sansrus.shadowitem.mixin.inventory;

import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.sansrus.shadowitem.LinkRegistry;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {

    @Inject(method = "markDirty", at = @At("TAIL"))
    private void shadowitem$onMarkDirty(CallbackInfo ci) {
        PlayerInventory self = (PlayerInventory) (Object) this;

        if (self.player.getWorld().isClient) {
            return;
        }

        LinkRegistry.syncInventory(self);
    }
}
