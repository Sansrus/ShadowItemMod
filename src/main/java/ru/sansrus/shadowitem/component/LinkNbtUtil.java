package ru.sansrus.shadowitem.component;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.*;

public final class LinkNbtUtil {
    private static final String LINK_KEY = "shadowitem_link_id";
    public static final String LORE_PREFIX = "Link ID: ";

    private LinkNbtUtil() {}

    public static Optional<String> getLinkId(ItemStack stack) {
        NbtComponent custom = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (custom == null || custom.isEmpty()) {
            return Optional.empty();
        }

        NbtCompound nbt = custom.getNbt();
        if (!nbt.contains(LINK_KEY)) {
            return Optional.empty();
        }

        String id = nbt.getString(LINK_KEY).get();
        if (id.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(id);
    }

    public static boolean hasLinkId(ItemStack stack) {
        return getLinkId(stack).isPresent();
    }

    public static void setLinkId(ItemStack stack, String id) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putString(LINK_KEY, id));
    }

    public static void clearLinkId(ItemStack stack) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.remove(LINK_KEY));
    }

    public static String ensureLinkId(ItemStack stack) {
        Optional<String> current = getLinkId(stack);
        if (current.isPresent()) {
            return current.get();
        }
        String id = UUID.randomUUID().toString();
        setLinkId(stack, id);
        return id;
    }

    public static boolean customDataEqualIgnoringLink(NbtComponent a, NbtComponent b) {
        if (a == null && b == null) {
            return true;
        }
        if (a == null) {
            return customDataIsOnlyLink(b);
        }
        if (b == null) {
            return customDataIsOnlyLink(a);
        }

        NbtCompound ca = a.getNbt();
        NbtCompound cb = b.getNbt();

        for (String key : ca.getKeys()) {
            if (key.equals(LINK_KEY)) continue;
            if (!cb.contains(key)) return false;
            if (!Objects.equals(ca.get(key), cb.get(key))) return false;
        }

        for (String key : cb.getKeys()) {
            if (key.equals(LINK_KEY)) continue;
            if (!ca.contains(key)) return false;
        }

        boolean hasA = ca.contains(LINK_KEY);
        boolean hasB = cb.contains(LINK_KEY);
        if (hasA && hasB) {
            String idA = ca.getString(LINK_KEY).get();
            String idB = cb.getString(LINK_KEY).get();
            if (!idA.equals(idB)) {
                return false;
            }
        }

        return true;
    }

    private static boolean customDataIsOnlyLink(NbtComponent comp) {
        if (comp == null || comp.isEmpty()) return true;
        NbtCompound nbt = comp.getNbt();

        for (String key : nbt.getKeys()) {
            if (!key.equals(LINK_KEY)) {
                return false;
            }
        }
        return true;
    }
}
