package ru.sansrus.shadowitem.mixin;

import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.sansrus.shadowitem.LinkWorldSync;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerMixin {

    @Shadow
    @Final
    public DefaultedList<Slot> slots;

    @Redirect(
            method = "internalOnSlotClick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerInventory;setStack(ILnet/minecraft/item/ItemStack;)V",
                    ordinal = 1
            )
    )
    private void shadowitem$redirectPlayerInventorySet(PlayerInventory inventory, int button, ItemStack stack,
                                                       int slotIndex, int buttonParam, SlotActionType actionType,
                                                       PlayerEntity player) {
        Slot slot = this.slots.get(slotIndex);
        ItemStack cursorStack = inventory.getStack(button);

        boolean shouldCreateLink = false;

        if (slot.inventory instanceof HopperBlockEntity inv) {
            if (inv.hasCustomName()) {
                Text customName = inv.getCustomName();
                if (customName != null) {
                    String name = customName.getString();
                    if ("Linked".equals(name)) {
                        shouldCreateLink = true;
                    }
                }
            }
        }

        if (shouldCreateLink) {
            if (!cursorStack.isEmpty()) {
                String linkId = LinkNbtUtil.ensureLinkId(cursorStack);
                ItemStack linkStack = cursorStack.copy();
                LinkNbtUtil.setLinkId(linkStack, linkId);
                slot.setStack(linkStack);
            }
        } else {
            inventory.setStack(button, ItemStack.EMPTY);
            slot.setStack(cursorStack);
        }
    }



    @Inject(method = "internalOnSlotClick", at = @At("HEAD"), cancellable = true)
    private void shadowitem$blockQuickMoveForLinks(int slotIndex,
                                                   int button,
                                                   SlotActionType actionType,
                                                   PlayerEntity player,
                                                   CallbackInfo ci) {
        if (actionType != SlotActionType.QUICK_MOVE) {
            return;
        }

        if (slotIndex < 0 || slotIndex >= this.slots.size()) {
            return;
        }

        Slot slot = this.slots.get(slotIndex);
        ItemStack stack = slot.getStack();
        if (stack.isEmpty()) {
            return;
        }

        if (LinkNbtUtil.hasLinkId(stack)) {
            ci.cancel();
        }
    }


    @Inject(method = "internalOnSlotClick", at = @At("TAIL"))
    private void shadowitem$syncLinksAfterClick(int slotIndex,
                                                int button,
                                                SlotActionType actionType,
                                                PlayerEntity player,
                                                CallbackInfo ci) {
        if (player == null) {
            return;
        }

        if (player.getWorld().isClient) {
            return;
        }

        LinkWorldSync.scanInventory(player.getInventory(), "экран-игрок", player.getGameProfile().getName());

        if (slotIndex >= 0 && slotIndex < this.slots.size()) {
            Slot slot = this.slots.get(slotIndex);
            if (slot.inventory != null) {
                String sourceId = slot.inventory.getClass().getSimpleName();
                LinkWorldSync.scanInventory(slot.inventory, "экран-инвентарь", sourceId);
            }
        }
    }

    @Redirect(
            method = "internalOnSlotClick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/screen/slot/Slot;tryTakeStackRange(IILnet/minecraft/entity/player/PlayerEntity;)Ljava/util/Optional;",
                    ordinal = 0
            )
    )
    private java.util.Optional<ItemStack> shadowitem$unlinkOnSplit(Slot slot, int count, int limit, PlayerEntity player,
                                                                   int slotIndex, int button, SlotActionType actionType, PlayerEntity playerArg) {
        java.util.Optional<ItemStack> result = slot.tryTakeStackRange(count, limit, player);

        if (actionType == SlotActionType.PICKUP && button == 1) {
            result.ifPresent(stack -> {
                if (LinkNbtUtil.hasLinkId(stack)) {
                    LinkNbtUtil.clearLinkId(stack);
                }
            });
        }

        return result;
    }
}
