package dev.voidmodel.client;

import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * CIT-style held-item definition from a pack:
 * assets/&lt;ns&gt;/voidmodel/item/&lt;name&gt;.json
 * Matches an item id plus optional custom-name substring;
 * boxes are item-local pixels drawn in hand around the
 * vanilla item (toolbox demo). See PACK-FORMAT.md.
 */
public record ItemDef(Identifier id, String item,
                      String nameContains,
                      Identifier texture,
                      Identifier emissiveTexture,
                      List<ArmourDef.BoxDef> boxes) {
}
