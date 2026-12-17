package dev.voidmodel.client;

/**
 * Public handshake for other mods (e.g. 3D Test): if VMF
 * has a pack definition claiming an item, VMF renders it
 * and the other mod should skip its own model, so a piece
 * never renders twice. Safe to call via reflection; no
 * compile dependency needed.
 */
public final class VoidModelApi {
    private VoidModelApi() {
    }

    /** True when a loaded pack definition targets this item
     *  id, e.g. "minecraft:chainmail_helmet". */
    public static boolean isClaimed(String itemId) {
        return itemId != null
                && DefRegistry.claimedItems().contains(itemId);
    }

    /** How many armour definitions packs currently provide. */
    public static int definitionCount() {
        return DefRegistry.definitionCount();
    }
}
