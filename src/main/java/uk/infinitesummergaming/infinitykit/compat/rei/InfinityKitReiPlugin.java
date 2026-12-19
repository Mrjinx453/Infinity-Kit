package uk.infinitesummergaming.infinitykit.compat.rei;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry.CategoryConfiguration;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import uk.infinitesummergaming.infinitykit.compat.RecipeViewerInfo;
import uk.infinitesummergaming.infinitykit.compat.ViewerItems;

@REIPluginClient
public final class InfinityKitReiPlugin implements REIClientPlugin {
   static final CategoryIdentifier<InfinityKitReiPlugin.InfoDisplay> INFO = CategoryIdentifier.of("infinitykit", "info");

   public void registerCategories(CategoryRegistry var1) {
      var1.add(new InfinityKitReiPlugin.InfoCategory(), CategoryConfiguration::removePlusButton);
   }

   public void registerDisplays(DisplayRegistry var1) {
      for (RecipeViewerInfo.InfoPage var3 : RecipeViewerInfo.pages()) {
         var1.add(new InfinityKitReiPlugin.InfoDisplay(var3));
      }
   }

   private static RecipeViewerInfo.InfoPage requirePage(String var0) {
      RecipeViewerInfo.InfoPage var1 = RecipeViewerInfo.page(var0);
      if (var1 == null) {
         throw new IllegalArgumentException("Unknown Infinity Kit info page: " + var0);
      } else {
         return var1;
      }
   }

   static final class InfoCategory implements DisplayCategory<InfinityKitReiPlugin.InfoDisplay> {
      public CategoryIdentifier<? extends InfinityKitReiPlugin.InfoDisplay> getCategoryIdentifier() {
         return InfinityKitReiPlugin.INFO;
      }

      public Component getTitle() {
         return Component.literal("Infinity Kit Info");
      }

      public Renderer getIcon() {
         return EntryStacks.of(ViewerItems.stack("infinitykit:repair_toolbox", 1));
      }

      public int getDisplayWidth(InfinityKitReiPlugin.InfoDisplay var1) {
         return 170;
      }

      public int getDisplayHeight() {
         return 66;
      }

      public List<Widget> setupDisplay(InfinityKitReiPlugin.InfoDisplay var1, Rectangle var2) {
         RecipeViewerInfo.InfoPage var3 = var1.page();
         ArrayList var4 = new ArrayList();
         var4.add(Widgets.createRecipeBase(var2));
         int var5 = var2.x;
         int var6 = var2.y;
         if (!var1.getOutputEntries().isEmpty()) {
            var4.add(Widgets.createSlot(new Point(var5 + 4, var6 + 4)).entries((Collection)var1.getOutputEntries().get(0)).markOutput());
         }

         Component[] var7 = var3.lines().stream().map(Component::literal).toArray(Component[]::new);
         var4.add(Widgets.createLabel(new Point(var5 + 26, var6 + 8), Component.literal(var3.name())).leftAligned().tooltip(var7));
         List var8 = var3.lines();

         for (int var9 = 1; var9 < Math.min(3, var8.size()); var9++) {
            var4.add(
               Widgets.createLabel(new Point(var5 + 4, var6 + 26 + (var9 - 1) * 12), Component.literal(truncate((String)var8.get(var9), 34)))
                  .leftAligned()
                  .tooltip(var7)
            );
         }

         var4.add(Widgets.createLabel(new Point(var5 + 4, var6 + 52), Component.literal("Hover for the full page.")).leftAligned());
         return var4;
      }

      private static String truncate(String var0, int var1) {
         return var0.length() <= var1 ? var0 : var0.substring(0, var1 - 1) + "…";
      }
   }

   static final class InfoDisplay extends BasicDisplay {
      private final RecipeViewerInfo.InfoPage page;
      static final DisplaySerializer<InfinityKitReiPlugin.InfoDisplay> SERIALIZER = DisplaySerializer.of(
         Codec.STRING.fieldOf("page").xmap(var0 -> new InfinityKitReiPlugin.InfoDisplay(InfinityKitReiPlugin.requirePage(var0)), var0 -> var0.page.id()),
         StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, var0 -> var0.page.id(), var0 -> new InfinityKitReiPlugin.InfoDisplay(InfinityKitReiPlugin.requirePage(var0))
         )
      );

      InfoDisplay(RecipeViewerInfo.InfoPage var1) {
         super(List.of(), outputs(var1), Optional.of(Identifier.fromNamespaceAndPath("infinitykit", "info/" + var1.id())));
         this.page = var1;
      }

      RecipeViewerInfo.InfoPage page() {
         return this.page;
      }

      private static List<EntryIngredient> outputs(RecipeViewerInfo.InfoPage var0) {
         ItemStack var1 = ViewerItems.stack(var0.itemId(), 1);
         return var1.isEmpty() ? List.of() : List.of(EntryIngredients.of(var1));
      }

      public CategoryIdentifier<?> getCategoryIdentifier() {
         return InfinityKitReiPlugin.INFO;
      }

      public DisplaySerializer<? extends InfinityKitReiPlugin.InfoDisplay> getSerializer() {
         return SERIALIZER;
      }
   }
}
