package ru.sansrus.shadowitem;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import ru.sansrus.shadowitem.component.LinkNbtUtil;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class LinkRegistry {

    private static final Map<String, ItemStack> CANONICAL = new ConcurrentHashMap<>();

    private LinkRegistry() {}


    public static void updateFromStack(ItemStack stack) {
        Optional<String> opt = LinkNbtUtil.getLinkId(stack);
        if (opt.isEmpty()) return;

        String id = opt.get();
        ItemStack old = CANONICAL.get(id);

        if (old == null || old.isEmpty()) {
            CANONICAL.put(id, stack);
        }
    }

    public static void syncInventory(Inventory inv) {
        int size = inv.size();

        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }

            Optional<String> opt = LinkNbtUtil.getLinkId(stack);
            if (opt.isEmpty()) {
                continue;
            }

            String id = opt.get();
            ItemStack canonical = CANONICAL.get(id);

            if (canonical == null || canonical.isEmpty()) {
                CANONICAL.put(id, stack);
                continue;
            }

            if (stack == canonical) {
                continue;
            }

            inv.setStack(i, canonical);
        }
    }
}
