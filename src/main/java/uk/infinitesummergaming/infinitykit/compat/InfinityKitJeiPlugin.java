package uk.infinitesummergaming.infinitykit.compat;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Native JEI integration: ingredient-info pages for the
 * repair toolbox (repair/upgrade rules), the Infinite
 * Cookie, gold-set lava immunity (on the golden chestplate)
 * and the Infinity Armour 3D sets (on the Infinity Helmet).
 * Standard recipes (toolbox, Infinity Armour) already show
 * in JEI as normal crafting recipes; repair/upgrade are
 * custom recipe types, hence info pages instead of grids.
 *
 * <p>Optional by construction: JEI's API is compileOnly and
 * this class is discovered by JEI's {@code @JeiPlugin}
 * annotation scan, so it is never loaded — and JEI's classes
 * are never needed — when JEI is absent. Modern NEI-style
 * addons run on top of JEI, so this is also the NEI route
 * (no standalone NEI exists for 26.1.2 NeoForge).</p>
 */
@JeiPlugin
public final class InfinityKitJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(
                "infinitykit", "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (RecipeViewerInfo.InfoPage page
                : RecipeViewerInfo.pages()) {
            if (!page.jei()) continue;
            Item item = ViewerItems.item(page.itemId());
            if (item == null) continue;
            List<Component> lines = new ArrayList<>();
            for (String line : page.lines()) {
                lines.add(Component.literal(line));
            }
            registration.addIngredientInfo(item,
                    lines.toArray(new Component[0]));
        }
    }
}
