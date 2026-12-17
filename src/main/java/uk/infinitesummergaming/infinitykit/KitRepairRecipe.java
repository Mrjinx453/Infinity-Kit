package uk.infinitesummergaming.infinitykit;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Grid repair: damaged soulbound kit item + matching material.
 * 1 material at half durability or better, 2 when near-broken.
 * Toolbox optional in grid and returned; without toolbox only the
 * 1-material repair works (simple grid repair, as before). */
public final class KitRepairRecipe extends CustomRecipe {
    public static final KitRepairRecipe INSTANCE = new KitRepairRecipe();
    public static final MapCodec<KitRepairRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, KitRepairRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<KitRepairRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private static ItemStack kitItem(CraftingInput in) {
        ItemStack kit = null;
        boolean toolbox = false;
        int toolboxCount = 0;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty()) continue;
            if (s.is(InfinityKit.REPAIR_TOOLBOX.get())) {
                toolbox = true;
                toolboxCount++;
            } else if (kit == null && InfinityKit.isSoulbound(s) && s.isDamageableItem()
                    && s.getDamageValue() > 0) {
                kit = s;
            }
        }
        if (kit == null || toolboxCount > 1) return null;
        int materials = 0;
        for (int i = 0; i < in.size(); i++) {
            ItemStack s = in.getItem(i);
            if (s.isEmpty() || s == kit || s.is(InfinityKit.REPAIR_TOOLBOX.get())) continue;
            if (!KitTiers.isRepairMaterial(kit, s)) return null;
            materials += s.getCount();
        }
        int cost = KitTiers.repairCost(kit);
        if (materials != cost) return null;
        if (cost > 1 && !toolbox) return null;
        return kit;
    }

    @Override
    public boolean matches(CraftingInput in, Level level) {
        return kitItem(in) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput in) {
        ItemStack kit = kitItem(in);
        if (kit == null) return ItemStack.EMPTY;
        ItemStack out = kit.copy();
        out.setCount(1);
        out.setDamageValue(0);
        return out;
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
    public RecipeSerializer<KitRepairRecipe> getSerializer() {
        return SERIALIZER;
    }
}
