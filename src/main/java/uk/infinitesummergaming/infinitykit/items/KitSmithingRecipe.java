package uk.infinitesummergaming.infinitykit.items;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.Recipe.CommonInfo;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

public final class KitSmithingRecipe extends SimpleSmithingRecipe {
   public static final KitSmithingRecipe INSTANCE = new KitSmithingRecipe();
   public static final MapCodec<KitSmithingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
   public static final StreamCodec<RegistryFriendlyByteBuf, KitSmithingRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
   public static final RecipeSerializer<KitSmithingRecipe> SERIALIZER = new RecipeSerializer(MAP_CODEC, STREAM_CODEC);
   public static final TagKey<Item> UPGRADE_TEMPLATE = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("infinitykit", "upgrade_template"));

   private KitSmithingRecipe() {
      super(new CommonInfo(true));
   }

   public boolean isSpecial() {
      return true;
   }

   protected PlacementInfo createPlacementInfo() {
      return PlacementInfo.NOT_PLACEABLE;
   }

   public Optional<Ingredient> templateIngredient() {
      return BuiltInRegistries.ITEM
         .get(UPGRADE_TEMPLATE)
         .map(var0 -> Ingredient.of(var0))
         .or(() -> Optional.of(Ingredient.of((ItemLike)InfinityKit.REPAIR_TOOLBOX.get())));
   }

   public Ingredient baseIngredient() {
      return Ingredient.of(KitTiers.STEPS.stream().map(KitTiers.Step::from).distinct());
   }

   public Optional<Ingredient> additionIngredient() {
      return Optional.of(Ingredient.of(KitTiers.STEPS.stream().map(KitTiers.Step::material).distinct()));
   }

   public SizedIngredient sizedAddition(ItemStack var1) {
      KitTiers.Step var2 = KitTiers.stepFor(var1);
      return var2 == null ? null : SizedIngredient.of(var2.material(), InfinityKit.upgradeCost());
   }

   public boolean matches(SmithingRecipeInput var1, Level var2) {
      if (!InfinityKit.smithingUpgrades()) {
         return false;
      }

      if (!var1.template().is(UPGRADE_TEMPLATE) && !var1.template().is((Item)InfinityKit.REPAIR_TOOLBOX.get())) {
         return false;
      }

      KitTiers.Step var3 = KitTiers.stepFor(var1.base());
      if (var3 == null) {
         return false;
      }

      SizedIngredient var4 = this.sizedAddition(var1.base());
      return var4 != null && var4.test(var1.addition());
   }

   public ItemStack assemble(SmithingRecipeInput var1) {
      KitTiers.Step var2 = KitTiers.stepFor(var1.base());
      return var2 == null ? ItemStack.EMPTY : KitTiers.upgraded(var1.base(), var2);
   }

   public RecipeSerializer<KitSmithingRecipe> getSerializer() {
      return SERIALIZER;
   }
}
