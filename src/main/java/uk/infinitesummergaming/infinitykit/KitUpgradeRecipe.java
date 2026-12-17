package uk.infinitesummergaming.infinitykit;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/** Crafting-grid upgrade: soulbound kit item + 2 of next material,
 * toolbox optional and returned. Smithing variant below uses the
 * toolbox as template, kit item as base, 1 material shown per slot
 * (smithing addition is one stack; cost 2 via stack count check). */
public final class KitUpgradeRecipe extends CustomRecipe {
    public static final KitUpgradeRecipe INSTANCE = new KitUpgradeRecipe();
    public static final MapCodec<KitUpgradeRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KitUpgradeRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<KitUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    record Match(ItemStack kit, KitTiers.Step step, int toolboxSlot) {}

    static Match match(CraftingInput in) {
        ItemStack kit = null;
        KitTiers.Step step = null;
        int toolboxSlot = -1;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty()) continue;
            if (s.is(InfinityKit.REPAIR_TOOLBOX.get())) {
                if (toolboxSlot >= 0) return null;
                toolboxSlot = i;
            } else if (kit == null && InfinityKit.isSoulbound(s) && KitTiers.stepFor(s) != null) {
                kit = s;
                step = KitTiers.stepFor(s);
            }
        }
        if (kit == null || step == null) return null;
        int materials = 0;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || s == kit || i == toolboxSlot) continue;
            if (!s.is(step.material())) return null;
            materials += s.getCount();
        }
        if (materials != InfinityKit.upgradeCost()) return null;
        return new Match(kit, step, toolboxSlot);
    }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        return match(in) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput in) {
        Match m = match(in);
        return m == null ? ItemStack.EMPTY : KitTiers.upgraded(m.kit(), m.step());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput in) {
        NonNullList<ItemStack> rem = NonNullList.withSize(in.size(), ItemStack.EMPTY);
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.is(InfinityKit.REPAIR_TOOLBOX.get())) {
                rem.set(i, s.copyWithCount(1));
            }
        }
        return rem;
    }

    @Override
    public RecipeSerializer<KitUpgradeRecipe> getSerializer() {
        return SERIALIZER;
    }

    /** Smithing table: toolbox template + kit base + 2 material addition. */
    public static final class Smithing implements SmithingRecipe {
        public static final Smithing INSTANCE = new Smithing();
        public static final MapCodec<Smithing> MAP_CODEC = MapCodec.unit(INSTANCE);
        public static final StreamCodec<RegistryFriendlyByteBuf, Smithing> STREAM_CODEC = StreamCodec.unit(INSTANCE);
        public static final RecipeSerializer<Smithing> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

        @Override
        public boolean matches(SmithingRecipeInput in, Level level) {
            if (!in.template().is(InfinityKit.REPAIR_TOOLBOX.get())) return false;
            if (!InfinityKit.isSoulbound(in.base())) return false;
            KitTiers.Step step = KitTiers.stepFor(in.base());
            return step != null && in.addition().is(step.material())
                    && in.addition().getCount() >= InfinityKit.upgradeCost();
        }

        @Override
        public ItemStack assemble(SmithingRecipeInput in) {
            KitTiers.Step step = KitTiers.stepFor(in.base());
            return step == null ? ItemStack.EMPTY : KitTiers.upgraded(in.base(), step);
        }

        @Override
        public Optional<Ingredient> templateIngredient() {
            return Optional.of(Ingredient.of(InfinityKit.REPAIR_TOOLBOX.get()));
        }

        @Override
        public Ingredient baseIngredient() {
            return Ingredient.of(KitTiers.STEPS.stream().map(KitTiers.Step::from).distinct()
                    .toArray(net.minecraft.world.item.Item[]::new));
        }

        @Override
        public Optional<Ingredient> additionIngredient() {
            return Optional.of(Ingredient.of(KitTiers.STEPS.stream().map(KitTiers.Step::material).distinct()
                    .toArray(net.minecraft.world.item.Item[]::new)));
        }

        @Override
        public boolean showNotification() { return true; }

        @Override
        public String group() { return "infinitykit_upgrade"; }

        @Override
        public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
            return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
        }

        @Override
        public RecipeSerializer<Smithing> getSerializer() { return SERIALIZER; }
    }
}
