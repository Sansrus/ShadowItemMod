package ru.sansrus.shadowitem.mixin.unlink;

import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "insert", at = @At("HEAD"))
    private static void shadowitem$unlinkOnInsert(World world, BlockPos pos, HopperBlockEntity blockEntity, CallbackInfoReturnable<Boolean> cir) {
        String name = blockEntity.getName().getString();
        if (name.equals("UnLinked")) {
            int size = blockEntity.size();
            for (int i = 0; i < size; i++) {
                ItemStack stack = blockEntity.getStack(i);
                if (LinkNbtUtil.hasLinkId(stack)) {
                    LinkNbtUtil.clearLinkId(stack);
                }
            }
        }
    }
}

