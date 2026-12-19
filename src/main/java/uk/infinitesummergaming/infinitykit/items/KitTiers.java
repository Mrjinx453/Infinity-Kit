package uk.infinitesummergaming.infinitykit.items;
import uk.infinitesummergaming.infinitykit.config.InfinityKitConfig;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class KitTiers {
   public static final List<KitTiers.Step> STEPS = List.of(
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
      s((Item)InfinityKit.INFINPAIN[0].get(), Items.IRON_INGOT, (Item)InfinityKit.INFINRON[0].get(), "iron"),
      s((Item)InfinityKit.INFINPAIN[1].get(), Items.IRON_INGOT, (Item)InfinityKit.INFINRON[1].get(), "iron"),
      s((Item)InfinityKit.INFINPAIN[2].get(), Items.IRON_INGOT, (Item)InfinityKit.INFINRON[2].get(), "iron"),
      s((Item)InfinityKit.INFINPAIN[3].get(), Items.IRON_INGOT, (Item)InfinityKit.INFINRON[3].get(), "iron"),
      s((Item)InfinityKit.INFINRON[0].get(), Items.GOLD_INGOT, (Item)InfinityKit.INFIN_GOLD[0].get(), "gold"),
      s((Item)InfinityKit.INFINRON[1].get(), Items.GOLD_INGOT, (Item)InfinityKit.INFIN_GOLD[1].get(), "gold"),
      s((Item)InfinityKit.INFINRON[2].get(), Items.GOLD_INGOT, (Item)InfinityKit.INFIN_GOLD[2].get(), "gold"),
      s((Item)InfinityKit.INFINRON[3].get(), Items.GOLD_INGOT, (Item)InfinityKit.INFIN_GOLD[3].get(), "gold"),
      s((Item)InfinityKit.INFIN_GOLD[0].get(), Items.DIAMOND, (Item)InfinityKit.INFINDIA[0].get(), "diamond"),
      s((Item)InfinityKit.INFIN_GOLD[1].get(), Items.DIAMOND, (Item)InfinityKit.INFINDIA[1].get(), "diamond"),
      s((Item)InfinityKit.INFIN_GOLD[2].get(), Items.DIAMOND, (Item)InfinityKit.INFINDIA[2].get(), "diamond"),
      s((Item)InfinityKit.INFIN_GOLD[3].get(), Items.DIAMOND, (Item)InfinityKit.INFINDIA[3].get(), "diamond"),
      s((Item)InfinityKit.INFINDIA[0].get(), Items.NETHERITE_INGOT, (Item)InfinityKit.INFINRITE[0].get(), "netherite"),
      s((Item)InfinityKit.INFINDIA[1].get(), Items.NETHERITE_INGOT, (Item)InfinityKit.INFINRITE[1].get(), "netherite"),
      s((Item)InfinityKit.INFINDIA[2].get(), Items.NETHERITE_INGOT, (Item)InfinityKit.INFINRITE[2].get(), "netherite"),
      s((Item)InfinityKit.INFINDIA[3].get(), Items.NETHERITE_INGOT, (Item)InfinityKit.INFINRITE[3].get(), "netherite"),
      s(Items.SHIELD, Items.GOLD_INGOT, (Item)InfinityKit.INFINITY_SHIELD.get(), "gold"),
      s((Item)InfinityKit.INFINITY_SHIELD.get(), Items.DIAMOND, (Item)InfinityKit.INFINDIA_SHIELD.get(), "diamond")
   );
   private static final Map<Item, Item> REPAIR = Map.ofEntries(
      Map.entry(Items.LEATHER_HELMET, Items.LEATHER),
      Map.entry(Items.LEATHER_CHESTPLATE, Items.LEATHER),
      Map.entry(Items.LEATHER_LEGGINGS, Items.LEATHER),
      Map.entry(Items.LEATHER_BOOTS, Items.LEATHER),
      Map.entry(Items.CHAINMAIL_HELMET, Items.IRON_INGOT),
      Map.entry(Items.CHAINMAIL_CHESTPLATE, Items.IRON_INGOT),
      Map.entry(Items.CHAINMAIL_LEGGINGS, Items.IRON_INGOT),
      Map.entry(Items.CHAINMAIL_BOOTS, Items.IRON_INGOT),
      Map.entry(Items.IRON_HELMET, Items.IRON_INGOT),
      Map.entry(Items.IRON_CHESTPLATE, Items.IRON_INGOT),
      Map.entry(Items.IRON_LEGGINGS, Items.IRON_INGOT),
      Map.entry(Items.IRON_BOOTS, Items.IRON_INGOT),
      Map.entry(Items.IRON_SWORD, Items.IRON_INGOT),
      Map.entry(Items.IRON_AXE, Items.IRON_INGOT),
      Map.entry(Items.IRON_SHOVEL, Items.IRON_INGOT),
      Map.entry(Items.IRON_PICKAXE, Items.IRON_INGOT),
      Map.entry(Items.GOLDEN_HELMET, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_CHESTPLATE, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_LEGGINGS, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_BOOTS, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_SWORD, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_AXE, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_SHOVEL, Items.GOLD_INGOT),
      Map.entry(Items.GOLDEN_PICKAXE, Items.GOLD_INGOT),
      Map.entry(Items.DIAMOND_HELMET, Items.DIAMOND),
      Map.entry(Items.DIAMOND_CHESTPLATE, Items.DIAMOND),
      Map.entry(Items.DIAMOND_LEGGINGS, Items.DIAMOND),
      Map.entry(Items.DIAMOND_BOOTS, Items.DIAMOND),
      Map.entry(Items.DIAMOND_SWORD, Items.DIAMOND),
      Map.entry(Items.DIAMOND_AXE, Items.DIAMOND),
      Map.entry(Items.DIAMOND_SHOVEL, Items.DIAMOND),
      Map.entry(Items.DIAMOND_PICKAXE, Items.DIAMOND),
      Map.entry(Items.NETHERITE_HELMET, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_CHESTPLATE, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_LEGGINGS, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_BOOTS, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_SWORD, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_AXE, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_SHOVEL, Items.NETHERITE_INGOT),
      Map.entry(Items.NETHERITE_PICKAXE, Items.NETHERITE_INGOT),
      Map.entry(Items.STONE_AXE, Items.COBBLESTONE),
      Map.entry(Items.STONE_SHOVEL, Items.COBBLESTONE),
      Map.entry(Items.STONE_PICKAXE, Items.COBBLESTONE),
      Map.entry(Items.STONE_SWORD, Items.COBBLESTONE)
   );

   private static KitTiers.Step s(Item var0, Item var1, Item var2, String var3) {
      return new KitTiers.Step(var0, var1, var2, var3, var3.equals("gold"));
   }

   public static KitTiers.Step stepFor(ItemStack var0) {
      for (KitTiers.Step var2 : STEPS) {
         if (var0.is(var2.from())) {
            return var2;
         }
      }

      try {
         for (String var9 : (List)InfinityKitConfig.MODDED_UPGRADES.get()) {
            String[] var3 = var9.split("\\|");
            if (var3.length == 3) {
               Optional var4 = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(var3[0].trim()));
               Optional var5 = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(var3[1].trim()));
               Optional var6 = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(var3[2].trim()));
               if (var4.isPresent() && var5.isPresent() && var6.isPresent() && var0.is((Item)var4.get())) {
                  return new KitTiers.Step((Item)var4.get(), (Item)var5.get(), (Item)var6.get(), "modded", false);
               }
            }
         }
      } catch (RuntimeException var7) {
      }

      return null;
   }

   public static boolean isRepairMaterial(ItemStack var0, ItemStack var1) {
      Item var2 = var0.getItem();
      String var3 = var2.toString();
      if (var3.contains("infindia_shield")) {
         return var1.is(Items.DIAMOND);
      }

      if (var3.contains("infinity_shield")) {
         return var1.is(Items.GOLD_INGOT) || var1.is(ItemTags.PLANKS) || var1.is(ItemTags.LOGS);
      }

      if (var3.contains("infinrite")) {
         return var1.is(Items.NETHERITE_INGOT);
      }

      if (var3.contains("infindia")) {
         return var1.is(Items.DIAMOND);
      }

      if (var3.contains("infin_gold")) {
         return var1.is(Items.GOLD_INGOT);
      }

      if (var3.contains("infinron") || var3.contains("infinpain")) {
         return var1.is(Items.IRON_INGOT);
      }

      if (var2 == Items.SHIELD) {
         return var1.is(ItemTags.PLANKS) || var1.is(ItemTags.LOGS);
      }

      if (repairItem(var2) == Items.NETHERITE_INGOT) {
         return var1.is(Items.NETHERITE_INGOT) || var1.is(Items.NETHERITE_INGOT);
      }

      Item var4 = repairItem(var2);
      return var4 != null && var1.is(var4);
   }

   public static Item repairItem(Item var0) {
      return REPAIR.get(var0);
   }

   public static boolean hasRepairMaterial(ItemStack var0) {
      return var0.is(Items.SHIELD) || var0.getItem().toString().contains("infinitykit:") || REPAIR.containsKey(var0.getItem());
   }

   public static int repairCost(ItemStack var0) {
      if (var0.isDamageableItem() && var0.getMaxDamage() > 0) {
         return var0.getDamageValue() * 2 <= var0.getMaxDamage() ? 1 : 2;
      } else {
         return 1;
      }
   }

   public static int durabilityFor(Item var0) {
      String var1 = var0.toString();
      if (var1.contains("infindia_shield")) {
         return 2500;
      } else if (var1.contains("infinity_shield") || var0 == Items.SHIELD) {
         return 1500;
      } else if (var1.contains("infinrite")) {
         return 4000;
      } else if (var1.contains("infindia")) {
         return 2500;
      } else if (var1.contains("infin_gold")) {
         return 1800;
      } else if (var1.contains("infinron")) {
         return 1200;
      } else if (var1.contains("infinpain")) {
         return 700;
      } else if (var1.contains("netherite")) {
         return 4000;
      } else if (var1.contains("diamond")) {
         return 2500;
      } else if (var1.contains("golden")) {
         return 1800;
      } else if (var1.contains("iron")) {
         return 1200;
      } else if (var1.contains("chainmail")) {
         return 700;
      } else if (var1.contains("stone")) {
         return 350;
      } else {
         return var1.contains("leather") ? 350 : 0;
      }
   }

   public static void stampDurability(ItemStack var0) {
      stampWeaponBuff(var0);
      int var1 = durabilityFor(var0.getItem());
      if (var1 > 0 && var0.isDamageableItem()) {
         int var2 = Math.max(1, var0.getMaxDamage());
         if (var2 != var1) {
            double var3 = (double)var0.getDamageValue() / var2;
            var0.set(DataComponents.MAX_DAMAGE, var1);
            var0.setDamageValue((int)Math.round(var3 * var1));
         }
      }
   }

   private static void stampWeaponBuff(ItemStack var0) {
      String var1 = var0.getItem().toString();
      boolean var2 = var1.endsWith("_sword");
      boolean var3 = var1.endsWith("_axe");
      if (var2 || var3) {
         double var4 = 2.0;
         double var6 = 0.2;

         try {
            var4 = (Double)InfinityKitConfig.WEAPON_DAMAGE_BONUS.get();
            var6 = (Double)InfinityKitConfig.AXE_SPEED_BONUS.get();
         } catch (RuntimeException var9) {
         }

         ItemAttributeModifiers var8 = (ItemAttributeModifiers)var0.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
         var8 = var8.withModifierAdded(
            Attributes.ATTACK_DAMAGE,
            new AttributeModifier(Identifier.fromNamespaceAndPath("infinitykit", "kit_damage"), var4, Operation.ADD_VALUE),
            EquipmentSlotGroup.MAINHAND
         );
         if (var3) {
            var8 = var8.withModifierAdded(
               Attributes.ATTACK_SPEED,
               new AttributeModifier(Identifier.fromNamespaceAndPath("infinitykit", "kit_axe_speed"), var6, Operation.ADD_VALUE),
               EquipmentSlotGroup.MAINHAND
            );
         }

         var0.set(DataComponents.ATTRIBUTE_MODIFIERS, var8);
      }
   }

   public static ItemStack upgraded(ItemStack var0, KitTiers.Step var1) {
      ItemStack var2 = var0.transmuteCopy(var1.to(), 1);
      stampDurability(var2);
      if (var2.isDamageableItem()) {
         var2.setDamageValue(0);
      }

      InfinityKit.markTier(var2, var1.tier(), var1.grantsLava());
      return var2;
   }

   private KitTiers() {
   }

   public record Step(Item from, Item material, Item to, String tier, boolean grantsLava) {
   }
}
