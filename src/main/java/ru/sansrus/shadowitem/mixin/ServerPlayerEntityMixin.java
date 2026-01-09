package ru.sansrus.shadowitem.mixin;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.sansrus.shadowitem.LinkRegistry;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {

    @Inject(
            method = "openHandledScreen(Lnet/minecraft/screen/NamedScreenHandlerFactory;)Ljava/util/OptionalInt;",
            at = @At("RETURN")
    )
    private void shadowitem$syncOnOpen(NamedScreenHandlerFactory factory,
                                       CallbackInfoReturnable<java.util.OptionalInt> cir) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;

        if (cir.getReturnValue().isEmpty()) {
            return;
        }

        ScreenHandler handler = self.currentScreenHandler;
        if (handler == null) {
            return;
        }

        Set<Inventory> seen = Collections.newSetFromMap(new IdentityHashMap<>());

        for (Slot slot : handler.slots) {
            Inventory inv = slot.inventory;
            if (inv != null && seen.add(inv)) {
                LinkRegistry.syncInventory(inv);
            }
        }

        PlayerInventory playerInv = self.getInventory();
        if (seen.add(playerInv)) {
            LinkRegistry.syncInventory(playerInv);
        }
    }
}
