package uk.infinitesummergaming.infinitykit;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.common.crafting.SizedIngredient;

/** Smithing-table upgrade (0.3.3), technique learned from Apotheosis
 * sized upgrade recipes, original code: toolbox in template slot
 * (tag infinitykit:upgrade_template, never consumed), kit item as
 * base, 2 of next material as sized addition. Vanilla smithing only
 * shrinks each slot by 1, so SmithingMenuMixin consumes the extra
 * material and restores the toolbox on take. isSpecial +
 * NOT_PLACEABLE avoids the empty-ingredients log warning. */
public final class KitSmithingRecipe extends SimpleSmithingRecipe {
    public static final KitSmithingRecipe INSTANCE = new KitSmithingRecipe();
    public static final MapCodec<KitSmithingRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KitSmithingRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<KitSmithingRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public static final TagKey<Item> UPGRADE_TEMPLATE = TagKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(InfinityKit.MOD_ID, "upgrade_template"));

    private KitSmithingRecipe() {
        super(new Recipe.CommonInfo(true));
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return BuiltInRegistries.ITEM.get(UPGRADE_TEMPLATE)
                .map(named -> Ingredient.of(named))
                .or(() -> Optional.of(Ingredient.of(InfinityKit.REPAIR_TOOLBOX.get())));
    }

    @Override
    public Ingredient baseIngredient() {
        return Ingredient.of(KitTiers.STEPS.stream().map(KitTiers.Step::from).distinct());
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(Ingredient.of(
                KitTiers.STEPS.stream().map(KitTiers.Step::material).distinct()));
    }

    /** Sized addition: exact next material, at least upgrade cost. */
    public SizedIngredient sizedAddition(ItemStack base) {
        KitTiers.Step step = KitTiers.stepFor(base);
        if (step == null) return null;
        return SizedIngredient.of(step.material(), InfinityKit.upgradeCost());
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        if (!InfinityKit.smithingUpgrades()) return false;
        if (!input.template().is(UPGRADE_TEMPLATE)
                && !input.template().is(InfinityKit.REPAIR_TOOLBOX.get())) return false;
        KitTiers.Step step = KitTiers.stepFor(input.base());
        if (step == null) return false;
        SizedIngredient addition = sizedAddition(input.base());
        return addition != null && addition.test(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        KitTiers.Step step = KitTiers.stepFor(input.base());
        return step == null ? ItemStack.EMPTY : KitTiers.upgraded(input.base(), step);
    }

    @Override
    public RecipeSerializer<KitSmithingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
