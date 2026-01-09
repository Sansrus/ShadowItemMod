package ru.sansrus.shadowitem.mixin.unlink;

import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

@Mixin(ServerPlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Shadow public abstract ServerWorld getWorld();

    @Inject(
            method = "dropItem(Lnet/minecraft/item/ItemStack;ZZ)Lnet/minecraft/entity/ItemEntity;",
            at = @At("HEAD")
    )
    private void shadowitem$unlinkOnDrop(ItemStack stack,
                                         boolean throwRandomly,
                                         boolean retainOwnership,
                                         CallbackInfoReturnable<ItemEntity> cir) {

        if (this.getWorld().isClient) {
            return;
        }

        if (stack != null && !stack.isEmpty() && LinkNbtUtil.hasLinkId(stack)) {
            LinkNbtUtil.clearLinkId(stack);
        }
    }
}
