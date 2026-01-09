package ru.sansrus.shadowitem.mixin;

import net.minecraft.component.ComponentChanges;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.sansrus.shadowitem.LinkRegistry;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

import java.util.Objects;
import java.util.Set;


@Mixin(ItemStack.class)
public abstract class ItemStackEqualMixin {

    @Inject(
            method = "areItemsAndComponentsEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void shadowitem$areItemsAndComponentsEqual(ItemStack a,
                                                              ItemStack b,
                                                              CallbackInfoReturnable<Boolean> cir) {
        if (!a.isOf(b.getItem())) {
            cir.setReturnValue(false);
            return;
        }

        if (a.isEmpty() && b.isEmpty()) {
            cir.setReturnValue(true);
            return;
        }

        ComponentMap mapA = a.getComponents();
        ComponentMap mapB = b.getComponents();

        Set<ComponentType<?>> typesA = mapA.getTypes();
        for (ComponentType<?> type : typesA) {
            if (type == DataComponentTypes.CUSTOM_DATA) {
                continue;
            }

            Object va = mapA.get(type);
            boolean bHas = mapB.contains(type);
            if (!bHas) {
                cir.setReturnValue(false);
                return;
            }

            Object vb = mapB.get(type);
            if (!Objects.equals(va, vb)) {
                cir.setReturnValue(false);
                return;
            }
        }

        Set<ComponentType<?>> typesB = mapB.getTypes();
        for (ComponentType<?> type : typesB) {
            if (type == DataComponentTypes.CUSTOM_DATA) {
                continue;
            }
            if (!mapA.contains(type)) {
                cir.setReturnValue(false);
                return;
            }
        }

        NbtComponent customA = mapA.contains(DataComponentTypes.CUSTOM_DATA)
                ? (NbtComponent) mapA.get(DataComponentTypes.CUSTOM_DATA)
                : null;
        NbtComponent customB = mapB.contains(DataComponentTypes.CUSTOM_DATA)
                ? (NbtComponent) mapB.get(DataComponentTypes.CUSTOM_DATA)
                : null;

        if (!LinkNbtUtil.customDataEqualIgnoringLink(customA, customB)) {
            cir.setReturnValue(false);
            return;
        }

        cir.setReturnValue(true);
    }


    @Inject(method = "setCount", at = @At("TAIL"))
    private void shadowitem$onSetCount(int count, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (LinkNbtUtil.hasLinkId(self)) {
            LinkRegistry.updateFromStack(self);
        }
    }

    @Inject(method = "applyComponentsFrom", at = @At("TAIL"))
    private void shadowitem$onApplyComponentsFrom(ComponentMap components, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (LinkNbtUtil.hasLinkId(self)) {
            LinkRegistry.updateFromStack(self);
        }
    }

    @Inject(method = "applyChanges", at = @At("TAIL"))
    private void shadowitem$onApplyChanges(ComponentChanges changes, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (LinkNbtUtil.hasLinkId(self)) {
            LinkRegistry.updateFromStack(self);
        }
    }

    @Inject(method = "applyUnvalidatedChanges", at = @At("TAIL"))
    private void shadowitem$onApplyUnvalidatedChanges(ComponentChanges changes, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (LinkNbtUtil.hasLinkId(self)) {
            LinkRegistry.updateFromStack(self);
        }
    }

    @Inject(method = "setDamage", at = @At("TAIL"))
    private void shadowitem$onSetDamage(int damage, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (LinkNbtUtil.hasLinkId(self)) {
            LinkRegistry.updateFromStack(self);
        }
    }
}
