package uk.infinitesummergaming.infinitykit.compat;

import java.util.ArrayList;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

@JeiPlugin
public final class InfinityKitJeiPlugin implements IModPlugin {
   public Identifier getPluginUid() {
      return Identifier.fromNamespaceAndPath("infinitykit", "jei_plugin");
   }

   public void registerRecipes(IRecipeRegistration var1) {
      for (RecipeViewerInfo.InfoPage var3 : RecipeViewerInfo.pages()) {
         if (var3.jei()) {
            Item var4 = ViewerItems.item(var3.itemId());
            if (var4 != null) {
               ArrayList var5 = new ArrayList();

               for (String var7 : var3.lines()) {
                  var5.add(Component.literal(var7));
               }

               var1.addIngredientInfo(var4, var5.toArray(new Component[0]));
            }
         }
      }
   }
}
