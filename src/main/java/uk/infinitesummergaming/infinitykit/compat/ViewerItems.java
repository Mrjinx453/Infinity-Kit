package uk.infinitesummergaming.infinitykit.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Namespaced-id to Item/ItemStack resolution shared by the
 * JEI and REI plugins. Only ever loaded from those plugin
 * classes, so it never runs when no viewer is installed.
 * Unknown ids resolve to null / an empty stack and callers
 * skip the page or slot rather than crashing registration.
 */
public final class ViewerItems {
    private ViewerItems() {
    }

    /** Item for a namespaced id, or null if unregistered. */
    public static Item item(String namespacedId) {
        if (namespacedId == null || namespacedId.isEmpty()) {
            return null;
        }
        Identifier id = Identifier.tryParse(namespacedId);
        if (id == null
                || !BuiltInRegistries.ITEM.containsKey(id)) {
            return null;
        }
        return BuiltInRegistries.ITEM.getValue(id);
    }

    /** Stack of {@code count} for a namespaced id (empty if
     *  the id is unknown or the count is not positive). */
    public static ItemStack stack(String namespacedId,
                                  int count) {
        Item item = item(namespacedId);
        if (item == null || count <= 0) return ItemStack.EMPTY;
        return new ItemStack(item, count);
    }
}
