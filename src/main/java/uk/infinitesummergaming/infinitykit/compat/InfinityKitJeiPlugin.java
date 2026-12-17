package uk.infinitesummergaming.infinitykit.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;

import uk.infinitesummergaming.infinitykit.InfinityKit;

/** JEI info pages (optional, client only): toolbox repair/upgrade,
 * gold lava, cookie. JEI discovers this via @JeiPlugin; without JEI
 * installed this class is never loaded. */
@JeiPlugin
public final class InfinityKitJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(InfinityKit.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(InfinityKit.REPAIR_TOOLBOX.get(),
                Component.translatable("jei.infinitykit.toolbox.1"),
                Component.translatable("jei.infinitykit.toolbox.2"),
                Component.translatable("jei.infinitykit.toolbox.3"),
                Component.translatable("jei.infinitykit.toolbox.4"));
        registration.addIngredientInfo(InfinityKit.INFINITE_COOKIE.get(),
                Component.translatable("jei.infinitykit.cookie.1"),
                Component.translatable("jei.infinitykit.cookie.2"));
        registration.addIngredientInfo(Items.CHAINMAIL_BOOTS,
                Component.translatable("jei.infinitykit.boots.1"));
        registration.addIngredientInfo(Items.GOLDEN_CHESTPLATE,
                Component.translatable("jei.infinitykit.gold.1"),
                Component.translatable("jei.infinitykit.gold.2"));
    }
}
