package uk.infinitesummergaming.infinitykit;

import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponents;

/** Upgrade paths. Armour leather>chain>iron>gold>diamond>netherite;
 * other gear stone/leather>iron>gold>diamond>netherite.
 * Modded steps beyond netherite are data-driven via config:
 * "fromItemId|materialItemId|toItemId" entries. */
public final class KitTiers {
    public record Step(Item from, Item material, Item to, String tier, boolean grantsLava) {}

    private static Step s(Item f, Item m, Item t, String tier) {
        return new Step(f, m, t, tier, tier.equals("gold"));
    }

    public static final List<Step> STEPS = List.of(
            // Armour
            s(Items.LEATHER_HELMET, Items.IRON_INGOT, Items.CHAINMAIL_HELMET, "chain"),
            s(Items.LEATHER_CHESTPLATE, Items.IRON_INGOT, Items.CHAINMAIL_CHESTPLATE, "chain"),
            s(Items.LEATHER_LEGGINGS, Items.IRON_INGOT, Items.CHAINMAIL_LEGGINGS, "chain"),
            s(Items.LEATHER_BOOTS, Items.IRON_INGOT, Items.CHAINMAIL_BOOTS, "chain"),
            s(Items.CHAINMAIL_HELMET, Items.IRON_INGOT, Items.IRON_HELMET, "iron"),
            s(Items.CHAINMAIL_CHESTPLATE, Items.IRON_INGOT, Items.IRON_CHESTPLATE, "iron"),
            s(Items.CHAINMAIL_LEGGINGS, Items.IRON_INGOT, Items.IRON_LEGGINGS, "iron"),
            s(Items.CHAINMAIL_BOOTS, Items.IRON_INGOT, Items.IRON_BOOTS, "iron"),
            s(Items.IRON_HELMET, Items.GOLD_INGOT, Items.GOLDEN_HELMET, "gold"),
            s(Items.IRON_CHESTPLATE, Items.GOLD_INGOT, Items.GOLDEN_CHESTPLATE, "gold"),
            s(Items.IRON_LEGGINGS, Items.GOLD_INGOT, Items.GOLDEN_LEGGINGS, "gold"),
            s(Items.IRON_BOOTS, Items.GOLD_INGOT, Items.GOLDEN_BOOTS, "gold"),
            s(Items.GOLDEN_HELMET, Items.DIAMOND, Items.DIAMOND_HELMET, "diamond"),
            s(Items.GOLDEN_CHESTPLATE, Items.DIAMOND, Items.DIAMOND_CHESTPLATE, "diamond"),
            s(Items.GOLDEN_LEGGINGS, Items.DIAMOND, Items.DIAMOND_LEGGINGS, "diamond"),
            s(Items.GOLDEN_BOOTS, Items.DIAMOND, Items.DIAMOND_BOOTS, "diamond"),
            s(Items.DIAMOND_HELMET, Items.NETHERITE_INGOT, Items.NETHERITE_HELMET, "netherite"),
            s(Items.DIAMOND_CHESTPLATE, Items.NETHERITE_INGOT, Items.NETHERITE_CHESTPLATE, "netherite"),
            s(Items.DIAMOND_LEGGINGS, Items.NETHERITE_INGOT, Items.NETHERITE_LEGGINGS, "netherite"),
            s(Items.DIAMOND_BOOTS, Items.NETHERITE_INGOT, Items.NETHERITE_BOOTS, "netherite"),
            // Other gear: stone -> iron costs iron ingots (0.3.6, Dark tested ingots)
            s(Items.STONE_AXE, Items.IRON_INGOT, Items.IRON_AXE, "iron"),
            s(Items.STONE_SHOVEL, Items.IRON_INGOT, Items.IRON_SHOVEL, "iron"),
            s(Items.STONE_PICKAXE, Items.IRON_INGOT, Items.IRON_PICKAXE, "iron"),
            s(Items.STONE_SWORD, Items.IRON_INGOT, Items.IRON_SWORD, "iron"),
            s(Items.IRON_SWORD, Items.GOLD_INGOT, Items.GOLDEN_SWORD, "gold"),
            s(Items.IRON_AXE, Items.GOLD_INGOT, Items.GOLDEN_AXE, "gold"),
            s(Items.IRON_SHOVEL, Items.GOLD_INGOT, Items.GOLDEN_SHOVEL, "gold"),
            s(Items.IRON_PICKAXE, Items.GOLD_INGOT, Items.GOLDEN_PICKAXE, "gold"),
            s(Items.GOLDEN_SWORD, Items.DIAMOND, Items.DIAMOND_SWORD, "diamond"),
            s(Items.GOLDEN_AXE, Items.DIAMOND, Items.DIAMOND_AXE, "diamond"),
            s(Items.GOLDEN_SHOVEL, Items.DIAMOND, Items.DIAMOND_SHOVEL, "diamond"),
            s(Items.GOLDEN_PICKAXE, Items.DIAMOND, Items.DIAMOND_PICKAXE, "diamond"),
            s(Items.DIAMOND_SWORD, Items.NETHERITE_INGOT, Items.NETHERITE_SWORD, "netherite"),
            s(Items.DIAMOND_AXE, Items.NETHERITE_INGOT, Items.NETHERITE_AXE, "netherite"),
            s(Items.DIAMOND_SHOVEL, Items.NETHERITE_INGOT, Items.NETHERITE_SHOVEL, "netherite"),
            s(Items.DIAMOND_PICKAXE, Items.NETHERITE_INGOT, Items.NETHERITE_PICKAXE, "netherite"),
            s(InfinityKit.INFINPAIN[0].get(), Items.IRON_INGOT, InfinityKit.INFINRON[0].get(), "iron"),
            s(InfinityKit.INFINPAIN[1].get(), Items.IRON_INGOT, InfinityKit.INFINRON[1].get(), "iron"),
            s(InfinityKit.INFINPAIN[2].get(), Items.IRON_INGOT, InfinityKit.INFINRON[2].get(), "iron"),
            s(InfinityKit.INFINPAIN[3].get(), Items.IRON_INGOT, InfinityKit.INFINRON[3].get(), "iron"),
            s(InfinityKit.INFINRON[0].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD[0].get(), "gold"),
            s(InfinityKit.INFINRON[1].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD[1].get(), "gold"),
            s(InfinityKit.INFINRON[2].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD[2].get(), "gold"),
            s(InfinityKit.INFINRON[3].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD[3].get(), "gold"),
            s(InfinityKit.INFIN_GOLD[0].get(), Items.DIAMOND, InfinityKit.INFINDIA[0].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD[1].get(), Items.DIAMOND, InfinityKit.INFINDIA[1].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD[2].get(), Items.DIAMOND, InfinityKit.INFINDIA[2].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD[3].get(), Items.DIAMOND, InfinityKit.INFINDIA[3].get(), "diamond"),
            s(InfinityKit.INFINDIA[0].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE[0].get(), "netherite"),
            s(InfinityKit.INFINDIA[1].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE[1].get(), "netherite"),
            s(InfinityKit.INFINDIA[2].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE[2].get(), "netherite"),
            s(InfinityKit.INFINDIA[3].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE[3].get(), "netherite"),
            s(InfinityKit.INFINPAIN_TOOLS[0].get(), Items.IRON_INGOT, InfinityKit.INFINRON_TOOLS[0].get(), "iron"),
            s(InfinityKit.INFINPAIN_TOOLS[1].get(), Items.IRON_INGOT, InfinityKit.INFINRON_TOOLS[1].get(), "iron"),
            s(InfinityKit.INFINPAIN_TOOLS[2].get(), Items.IRON_INGOT, InfinityKit.INFINRON_TOOLS[2].get(), "iron"),
            s(InfinityKit.INFINPAIN_TOOLS[3].get(), Items.IRON_INGOT, InfinityKit.INFINRON_TOOLS[3].get(), "iron"),
            s(InfinityKit.INFINRON_TOOLS[0].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD_TOOLS[0].get(), "gold"),
            s(InfinityKit.INFINRON_TOOLS[1].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD_TOOLS[1].get(), "gold"),
            s(InfinityKit.INFINRON_TOOLS[2].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD_TOOLS[2].get(), "gold"),
            s(InfinityKit.INFINRON_TOOLS[3].get(), Items.GOLD_INGOT, InfinityKit.INFIN_GOLD_TOOLS[3].get(), "gold"),
            s(InfinityKit.INFIN_GOLD_TOOLS[0].get(), Items.DIAMOND, InfinityKit.INFINDIA_TOOLS[0].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD_TOOLS[1].get(), Items.DIAMOND, InfinityKit.INFINDIA_TOOLS[1].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD_TOOLS[2].get(), Items.DIAMOND, InfinityKit.INFINDIA_TOOLS[2].get(), "diamond"),
            s(InfinityKit.INFIN_GOLD_TOOLS[3].get(), Items.DIAMOND, InfinityKit.INFINDIA_TOOLS[3].get(), "diamond"),
            s(InfinityKit.INFINDIA_TOOLS[0].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE_TOOLS[0].get(), "netherite"),
            s(InfinityKit.INFINDIA_TOOLS[1].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE_TOOLS[1].get(), "netherite"),
            s(InfinityKit.INFINDIA_TOOLS[2].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE_TOOLS[2].get(), "netherite"),
            s(InfinityKit.INFINDIA_TOOLS[3].get(), Items.NETHERITE_INGOT, InfinityKit.INFINRITE_TOOLS[3].get(), "netherite"),
            s(Items.SHIELD, Items.GOLD_INGOT, InfinityKit.INFINITY_SHIELD.get(), "gold"),
            s(InfinityKit.INFINITY_SHIELD.get(), Items.DIAMOND, InfinityKit.INFINDIA_SHIELD.get(), "diamond"));

    public static Step stepFor(ItemStack stack) {
        for (Step step : STEPS) {
            if (stack.is(step.from())) return step;
        }
        // Data-driven modded steps from config.
        try {
            for (String raw : InfinityKitConfig.MODDED_UPGRADES.get()) {
                String[] p = raw.split("\\|");
                if (p.length != 3) continue;
                var from = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(p[0].trim()));
                var mat = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(p[1].trim()));
                var to = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(p[2].trim()));
                if (from.isPresent() && mat.isPresent() && to.isPresent() && stack.is(from.get())) {
                    return new Step(from.get(), mat.get(), to.get(), "modded", false);
                }
            }
        } catch (RuntimeException ignored) {
            // Config not loaded yet (recipe viewer / early calls).
        }
        return null;
    }

    /** Matching repair material for a kit item, or null. Shield: planks/logs. */
    public static boolean isRepairMaterial(ItemStack kit, ItemStack mat) {
        Item i = kit.getItem();
        String n=i.toString();
        if (n.contains("infindia_shield")) return mat.is(Items.DIAMOND);
        if (n.contains("infinity_shield")) return mat.is(Items.GOLD_INGOT) || mat.is(ItemTags.PLANKS) || mat.is(ItemTags.LOGS);
        if (n.contains("infinrite")) return mat.is(Items.NETHERITE_INGOT);
        if (n.contains("infindia")) return mat.is(Items.DIAMOND);
        if (n.contains("infin_gold")) return mat.is(Items.GOLD_INGOT);
        if (n.contains("infinpain")
                && (n.endsWith("_sword") || n.endsWith("_axe") || n.endsWith("_shovel") || n.endsWith("_pickaxe"))) {
            return mat.is(Items.COBBLESTONE);
        }
        if (n.contains("infinron") || n.contains("infinpain")) return mat.is(Items.IRON_INGOT);
        if (i == Items.SHIELD) return mat.is(ItemTags.PLANKS) || mat.is(ItemTags.LOGS);
        // 0.3.4: netherite repairs with a netherite INGOT (Dark
        // tested ingot, map wanted scrap, repair never matched).
        // Scrap still accepted too.
        if (repairItem(i) == Items.NETHERITE_INGOT) {
            return mat.is(Items.NETHERITE_INGOT) || mat.is(Items.NETHERITE_INGOT);
        }
        Item need = repairItem(i);
        return need != null && mat.is(need);
    }

    private static final Map<Item, Item> REPAIR = Map.ofEntries(
            Map.entry(Items.LEATHER_HELMET, Items.LEATHER), Map.entry(Items.LEATHER_CHESTPLATE, Items.LEATHER),
            Map.entry(Items.LEATHER_LEGGINGS, Items.LEATHER), Map.entry(Items.LEATHER_BOOTS, Items.LEATHER),
            Map.entry(Items.CHAINMAIL_HELMET, Items.IRON_INGOT), Map.entry(Items.CHAINMAIL_CHESTPLATE, Items.IRON_INGOT),
            Map.entry(Items.CHAINMAIL_LEGGINGS, Items.IRON_INGOT), Map.entry(Items.CHAINMAIL_BOOTS, Items.IRON_INGOT),
            Map.entry(Items.IRON_HELMET, Items.IRON_INGOT), Map.entry(Items.IRON_CHESTPLATE, Items.IRON_INGOT),
            Map.entry(Items.IRON_LEGGINGS, Items.IRON_INGOT), Map.entry(Items.IRON_BOOTS, Items.IRON_INGOT),
            Map.entry(Items.IRON_SWORD, Items.IRON_INGOT), Map.entry(Items.IRON_AXE, Items.IRON_INGOT),
            Map.entry(Items.IRON_SHOVEL, Items.IRON_INGOT), Map.entry(Items.IRON_PICKAXE, Items.IRON_INGOT),
            Map.entry(Items.GOLDEN_HELMET, Items.GOLD_INGOT), Map.entry(Items.GOLDEN_CHESTPLATE, Items.GOLD_INGOT),
            Map.entry(Items.GOLDEN_LEGGINGS, Items.GOLD_INGOT), Map.entry(Items.GOLDEN_BOOTS, Items.GOLD_INGOT),
            Map.entry(Items.GOLDEN_SWORD, Items.GOLD_INGOT), Map.entry(Items.GOLDEN_AXE, Items.GOLD_INGOT),
            Map.entry(Items.GOLDEN_SHOVEL, Items.GOLD_INGOT), Map.entry(Items.GOLDEN_PICKAXE, Items.GOLD_INGOT),
            Map.entry(Items.DIAMOND_HELMET, Items.DIAMOND), Map.entry(Items.DIAMOND_CHESTPLATE, Items.DIAMOND),
            Map.entry(Items.DIAMOND_LEGGINGS, Items.DIAMOND), Map.entry(Items.DIAMOND_BOOTS, Items.DIAMOND),
            Map.entry(Items.DIAMOND_SWORD, Items.DIAMOND), Map.entry(Items.DIAMOND_AXE, Items.DIAMOND),
            Map.entry(Items.DIAMOND_SHOVEL, Items.DIAMOND), Map.entry(Items.DIAMOND_PICKAXE, Items.DIAMOND),
            Map.entry(Items.NETHERITE_HELMET, Items.NETHERITE_INGOT), Map.entry(Items.NETHERITE_CHESTPLATE, Items.NETHERITE_INGOT),
            Map.entry(Items.NETHERITE_LEGGINGS, Items.NETHERITE_INGOT), Map.entry(Items.NETHERITE_BOOTS, Items.NETHERITE_INGOT),
            Map.entry(Items.NETHERITE_SWORD, Items.NETHERITE_INGOT), Map.entry(Items.NETHERITE_AXE, Items.NETHERITE_INGOT),
            Map.entry(Items.NETHERITE_SHOVEL, Items.NETHERITE_INGOT), Map.entry(Items.NETHERITE_PICKAXE, Items.NETHERITE_INGOT),
            Map.entry(Items.STONE_AXE, Items.COBBLESTONE), Map.entry(Items.STONE_SHOVEL, Items.COBBLESTONE),
            Map.entry(Items.STONE_PICKAXE, Items.COBBLESTONE), Map.entry(Items.STONE_SWORD, Items.COBBLESTONE));

    public static Item repairItem(Item item) {
        return REPAIR.get(item);
    }

    /** True if this item has a known repair material (shield included). */
    public static boolean hasRepairMaterial(ItemStack stack) {
        return stack.is(Items.SHIELD) || stack.getItem().toString().contains("infinitykit:") || REPAIR.containsKey(stack.getItem());
    }

    /** 1 material from half durability or better, 2 from near-broken. */
    public static int repairCost(ItemStack kit) {
        if (!kit.isDamageableItem() || kit.getMaxDamage() <= 0) return 1;
        return kit.getDamageValue() * 2 <= kit.getMaxDamage() ? 1 : 2;
    }

    /** Durability ladder (0.3.3, Dark): every tier tougher than the
     * last, exponential growth, gold buffed well past vanilla weak,
     * diamond 2500, netherite higher again. Armour and tools share
     * the ladder; shield sits at iron-plus. */
    public static int durabilityFor(Item item) {
        String n = item.toString();
        if (n.contains("infindia_shield")) return 2500;
        if (n.contains("infinity_shield") || item == Items.SHIELD) return 1500;
        if (n.contains("infinrite")) return 4000;
        if (n.contains("infindia")) return 2500;
        if (n.contains("infin_gold")) return 1800;
        if (n.contains("infinron")) return 1200;
        if (n.contains("infinpain")) return 700;
        if (n.contains("netherite")) return 4000;
        if (n.contains("diamond")) return 2500;
        if (n.contains("golden")) return 1800;
        if (n.contains("iron")) return 1200;
        if (n.contains("chainmail")) return 700;
        if (n.contains("stone")) return 350;
        if (n.contains("leather")) return 350;
        return 0;
    }

    /** Stamp ladder max-damage onto kit gear, keeping damage
     * fraction, plus weapon buff (0.3.7, Dark): swords and axes
     * +2 attack damage, axes slight attack-speed up. Modifier IDs
     * are ours, so re-stamping replaces, never stacks. */
    public static void stampDurability(ItemStack stack) {
        stampWeaponBuff(stack);
        int want = durabilityFor(stack.getItem());
        if (want <= 0 || !stack.isDamageableItem()) return;
        int oldMax = Math.max(1, stack.getMaxDamage());
        if (oldMax == want) return;
        double frac = (double) stack.getDamageValue() / oldMax;
        stack.set(DataComponents.MAX_DAMAGE, want);
        stack.setDamageValue((int) Math.round(frac * want));
    }

    private static void stampWeaponBuff(ItemStack stack) {
        String n = stack.getItem().toString();
        boolean sword = n.endsWith("_sword");
        boolean axe = n.endsWith("_axe"); // pickaxe ends _pickaxe, not _axe
        if (!sword && !axe) return;
        double dmg = 2.0, spd = 0.2;
        try {
            dmg = InfinityKitConfig.WEAPON_DAMAGE_BONUS.get();
            spd = InfinityKitConfig.AXE_SPEED_BONUS.get();
        } catch (RuntimeException ignored) { }
        var mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        mods = mods.withModifierAdded(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                        Identifier.fromNamespaceAndPath(InfinityKit.MOD_ID, "kit_damage"),
                        dmg, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND);
        if (axe) {
            mods = mods.withModifierAdded(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                            Identifier.fromNamespaceAndPath(InfinityKit.MOD_ID, "kit_axe_speed"),
                            spd, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND);
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, mods);
    }

    public static ItemStack upgraded(ItemStack kit, Step step) {
        ItemStack out = kit.transmuteCopy(step.to(), 1);
        rebuildAttributeModifiers(out);
        stampDurability(out);
        // 0.3.7 (Dark): upgrading also repairs to full, every
        // tier, final tier included. Damaged diamond -> netherite
        // comes out at full durability.
        if (out.isDamageableItem()) {
            out.setDamageValue(0);
        }
        InfinityKit.markTier(out, step.tier(), step.grantsLava());
        return out;
    }

    /**
     * transmuteCopy carries the whole component patch, including the old
     * tier's ATTRIBUTE_MODIFIERS (base damage/speed, armour values, kit
     * buffs), which would override the new tier's own stats. Rebuild from
     * the new item's prototype modifiers and keep only foreign modifiers
     * (e.g. Apotheosis affix/gem modifiers), so gems and affixes survive
     * an upgrade at the new tier's base stats. Kit buffs are re-stamped
     * by stampDurability.
     */
    private static void rebuildAttributeModifiers(ItemStack stack) {
        if (!stack.hasNonDefault(DataComponents.ATTRIBUTE_MODIFIERS)) return;
        var current = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        var rebuilt = new ItemStack(stack.getItem()).getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS,
                net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
        for (var entry : current.modifiers()) {
            Identifier id = entry.modifier().id();
            boolean baseOrKit = id.getNamespace().equals("minecraft")
                    && (id.getPath().equals("base_attack_damage")
                        || id.getPath().equals("base_attack_speed")
                        || id.getPath().startsWith("armor."))
                || id.getNamespace().equals("infinitykit");
            if (!baseOrKit) {
                rebuilt = rebuilt.withModifierAdded(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, rebuilt);
    }

    private KitTiers() {}
}
