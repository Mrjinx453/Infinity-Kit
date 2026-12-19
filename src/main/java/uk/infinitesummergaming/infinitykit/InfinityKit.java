package uk.infinitesummergaming.infinitykit;
import uk.infinitesummergaming.infinitykit.follower.MissyLines;
import uk.infinitesummergaming.infinitykit.follower.MissyEntity;
import uk.infinitesummergaming.infinitykit.items.ToolboxItem;
import uk.infinitesummergaming.infinitykit.items.KitUpgradeRecipe;
import uk.infinitesummergaming.infinitykit.items.KitTiers;
import uk.infinitesummergaming.infinitykit.items.KitSmithingRecipe;
import uk.infinitesummergaming.infinitykit.items.KitRepairRecipe;
import uk.infinitesummergaming.infinitykit.items.InfinityHoeItem;
import uk.infinitesummergaming.infinitykit.items.InfiniteCookieItem;
import uk.infinitesummergaming.infinitykit.items.HoeCanPayload;
import uk.infinitesummergaming.infinitykit.items.HoeCanItem;
import uk.infinitesummergaming.infinitykit.items.GearItem;
import uk.infinitesummergaming.infinitykit.config.InfinityKitConfig;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.BlocksAttacks.DamageReduction;
import net.minecraft.world.item.component.BlocksAttacks.ItemDamageFunction;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import org.slf4j.Logger;

@Mod("infinitykit")
public final class InfinityKit {
   public static final String MOD_ID = "infinitykit";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "infinitykit");
   private static final Supplier<AttachmentType<Boolean>> KIT_GIVEN = ATTACHMENTS.register(
      "kit_given", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("given")).copyOnDeath().build()
   );
   private static final Supplier<AttachmentType<Boolean>> COOKIE_GIVEN = ATTACHMENTS.register(
      "cookie_given", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL.fieldOf("given")).copyOnDeath().build()
   );
   private static final Supplier<AttachmentType<List<ItemStack>>> PENDING_SOULBOUND_ITEMS = ATTACHMENTS.register(
      "pending_soulbound_items",
      () -> AttachmentType.<List<ItemStack>>builder(() -> new ArrayList<>()).serialize(Codec.list(ItemStack.OPTIONAL_CODEC).fieldOf("items")).copyOnDeath().build()
   );
   private static final Supplier<AttachmentType<Long>> FLY_UNTIL = ATTACHMENTS.register(
      "fly_until", () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG.fieldOf("until")).copyOnDeath().build()
   );
   private static final Set<UUID> FLY_WARNED = ConcurrentHashMap.newKeySet();
   private static final DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "infinitykit");
   private static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SOULBOUND = DATA_COMPONENTS.registerComponentType(
      "soulbound", var0 -> var0.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   static final DeferredHolder<DataComponentType<?>, DataComponentType<InfinityKit.CookieState>> COOKIE_STATE = DATA_COMPONENTS.registerComponentType(
      "cookie_state", var0 -> var0.persistent(InfinityKit.CookieState.CODEC).networkSynchronized(InfinityKit.CookieState.STREAM_CODEC)
   );
   static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> KIT_TIER = DATA_COMPONENTS.registerComponentType(
      "kit_tier", var0 -> var0.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
   );
   static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LAVA_UNLOCKED = DATA_COMPONENTS.registerComponentType(
      "lava_unlocked", var0 -> var0.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HOE_CAN_WATER = DATA_COMPONENTS.registerComponentType(
      "hoe_can_water", var0 -> var0.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HOE_CAN_AREA = DATA_COMPONENTS.registerComponentType(
      "hoe_can_area", var0 -> var0.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HOE_CAN_WATER_MODE = DATA_COMPONENTS.registerComponentType(
      "hoe_can_water_mode", var0 -> var0.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
   );
   private static final Items ITEMS = DeferredRegister.createItems("infinitykit");
   private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities("infinitykit");
   public static final DeferredHolder<EntityType<?>, EntityType<MissyEntity>> MISSY = ENTITIES.registerEntityType(
      "missy", MissyEntity::new, MobCategory.CREATURE,
      builder -> builder.sized(0.6F, 1.9F).eyeHeight(1.62F).clientTrackingRange(10)); // 0.5.5-beta: no fireImmune, lava/fire hurt Missy (god-mode opt-in still protects)
   public static final DeferredItem<SpawnEggItem> MISSY_SPAWN_EGG = ITEMS.registerItem(
      "missy_spawn_egg", SpawnEggItem::new, props -> props.spawnEgg(MISSY.get()));
   private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "infinitykit");
   static final Supplier<RecipeSerializer<KitRepairRecipe>> KIT_REPAIR = RECIPE_SERIALIZERS.register("kit_repair", () -> KitRepairRecipe.SERIALIZER);
   static final Supplier<RecipeSerializer<KitUpgradeRecipe>> KIT_UPGRADE = RECIPE_SERIALIZERS.register("kit_upgrade", () -> KitUpgradeRecipe.SERIALIZER);
   static final Supplier<RecipeSerializer<KitSmithingRecipe>> KIT_SMITHING = RECIPE_SERIALIZERS.register(
      "kit_smithing_upgrade", () -> KitSmithingRecipe.SERIALIZER
   );
   public static final DeferredItem<ToolboxItem> REPAIR_TOOLBOX = ITEMS.registerItem("repair_toolbox", ToolboxItem::new, var0 -> var0.stacksTo(1));
   public static final DeferredItem<InfiniteCookieItem> INFINITE_COOKIE = ITEMS.registerItem(
      "infinite_cookie", InfiniteCookieItem::new, var0 -> var0.stacksTo(1).food(new Builder().nutrition(5).saturationModifier(0.6F).alwaysEdible().build())
   );
   /** One hoe-can, no tiers (0.5.6): hoe + watering can, 8 buckets. */
   public static final DeferredItem<HoeCanItem> INFINITY_HOE_CAN = ITEMS.registerItem(
      "infinity_hoe_can", HoeCanItem::new, var0 -> var0.stacksTo(1).durability(1200).rarity(Rarity.EPIC));
   public static final TagKey<Item> REPAIRS_INFINITY = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("infinitykit", "repairs_infinity"));
   private static final ArmorMaterial M_CHAIN = gearMaterial(15, 2, 5, 4, 2, 0.0F, 0.0F);
   private static final ArmorMaterial M_IRON = gearMaterial(25, 2, 6, 5, 2, 0.0F, 0.0F);
   private static final ArmorMaterial M_GOLD = gearMaterial(25, 3, 7, 5, 3, 1.0F, 0.0F);
   private static final ArmorMaterial M_DIA = gearMaterial(40, 4, 9, 7, 4, 2.0F, 0.0F);
   private static final ArmorMaterial M_NETH = gearMaterial(45, 5, 10, 8, 5, 3.0F, 0.1F);
   public static final DeferredItem<GearItem>[] INFINPAIN = new DeferredItem[]{
      armourPiece("infinpain_helmet", M_CHAIN, ArmorType.HELMET),
      armourPiece("infinpain_chestplate", M_CHAIN, ArmorType.CHESTPLATE),
      armourPiece("infinpain_leggings", M_CHAIN, ArmorType.LEGGINGS),
      armourPiece("infinpain_boots", M_CHAIN, ArmorType.BOOTS)
   };
   public static final DeferredItem<GearItem>[] INFINRON = new DeferredItem[]{
      armourPiece("infinron_helmet", M_IRON, ArmorType.HELMET),
      armourPiece("infinron_chestplate", M_IRON, ArmorType.CHESTPLATE),
      armourPiece("infinron_leggings", M_IRON, ArmorType.LEGGINGS),
      armourPiece("infinron_boots", M_IRON, ArmorType.BOOTS)
   };
   public static final DeferredItem<GearItem>[] INFIN_GOLD = new DeferredItem[]{
      armourPiece("infin_gold_helmet", M_GOLD, ArmorType.HELMET),
      armourPiece("infin_gold_chestplate", M_GOLD, ArmorType.CHESTPLATE),
      armourPiece("infin_gold_leggings", M_GOLD, ArmorType.LEGGINGS),
      armourPiece("infin_gold_boots", M_GOLD, ArmorType.BOOTS)
   };
   public static final DeferredItem<GearItem>[] INFINDIA = new DeferredItem[]{
      armourPiece("infindia_helmet", M_DIA, ArmorType.HELMET),
      armourPiece("infindia_chestplate", M_DIA, ArmorType.CHESTPLATE),
      armourPiece("infindia_leggings", M_DIA, ArmorType.LEGGINGS),
      armourPiece("infindia_boots", M_DIA, ArmorType.BOOTS)
   };
   public static final DeferredItem<GearItem>[] INFINRITE = new DeferredItem[]{
      armourPiece("infinrite_helmet", M_NETH, ArmorType.HELMET),
      armourPiece("infinrite_chestplate", M_NETH, ArmorType.CHESTPLATE),
      armourPiece("infinrite_leggings", M_NETH, ArmorType.LEGGINGS),
      armourPiece("infinrite_boots", M_NETH, ArmorType.BOOTS)
   };

   // Own Infinity tools (0.4.7-beta, Route B): same tier names as the armour,
   // blade style, Low (2D) / High (3D) via the existing quality switch.
   // Normal vanilla tool components, so Apotheosis sorts them itself:
   // sword/axe = melee_weapon, pickaxe/shovel = breaker.
   public static final DeferredItem<? extends Item>[] INFINPAIN_TOOLS = toolSet("infinpain", ToolMaterial.STONE, 7.0F, -3.2F, -1.0F, -2.0F, false);
   public static final DeferredItem<? extends Item>[] INFINRON_TOOLS = toolSet("infinron", ToolMaterial.IRON, 6.0F, -3.1F, -2.0F, -1.0F, false);
   public static final DeferredItem<? extends Item>[] INFIN_GOLD_TOOLS = toolSet("infin_gold", ToolMaterial.GOLD, 6.0F, -3.0F, 0.0F, -3.0F, false);
   public static final DeferredItem<? extends Item>[] INFINDIA_TOOLS = toolSet("infindia", ToolMaterial.DIAMOND, 5.0F, -3.0F, -3.0F, 0.0F, false);
   public static final DeferredItem<? extends Item>[] INFINRITE_TOOLS = toolSet("infinrite", ToolMaterial.NETHERITE, 5.0F, -3.0F, -4.0F, 0.0F, true);

   /** One tier of own tools: [sword, axe, shovel, pickaxe, hoe], vanilla baselines. */
   @SuppressWarnings("unchecked")
   private static DeferredItem<? extends Item>[] toolSet(String prefix, ToolMaterial material, float axeDamage, float axeSpeed, float hoeDamage, float hoeSpeed, boolean fireResistant) {
      return new DeferredItem[]{
         ITEMS.registerItem(prefix + "_sword", GearItem::new,
            props -> fireResistant ? props.sword(material, 3.0F, -2.4F).rarity(Rarity.EPIC).fireResistant()
                                   : props.sword(material, 3.0F, -2.4F).rarity(Rarity.EPIC)),
         ITEMS.registerItem(prefix + "_axe", props -> new InfinityAxeItem(material, axeDamage, axeSpeed, fireResistant ? props.rarity(Rarity.EPIC).fireResistant() : props.rarity(Rarity.EPIC))),
         ITEMS.registerItem(prefix + "_shovel", props -> new InfinityShovelItem(material, 1.5F, -3.0F, fireResistant ? props.rarity(Rarity.EPIC).fireResistant() : props.rarity(Rarity.EPIC))),
         ITEMS.registerItem(prefix + "_pickaxe", GearItem::new,
            props -> fireResistant ? props.pickaxe(material, 1.0F, -2.8F).rarity(Rarity.EPIC).fireResistant()
                                   : props.pickaxe(material, 1.0F, -2.8F).rarity(Rarity.EPIC)),
         ITEMS.registerItem(prefix + "_hoe",
            props -> new InfinityHoeItem(material, hoeDamage, hoeSpeed,
               fireResistant ? props.rarity(Rarity.EPIC).fireResistant() : props.rarity(Rarity.EPIC)))
      };
   }
   public static final DeferredItem<GearItem> INFINITY_SHIELD = ITEMS.registerItem("infinity_shield", GearItem::new, var0 -> shieldProps(var0, 1500));
   public static final DeferredItem<GearItem> INFINDIA_SHIELD = ITEMS.registerItem("infindia_shield", GearItem::new, var0 -> shieldProps(var0, 2500));

   private static ArmorMaterial gearMaterial(int var0, int var1, int var2, int var3, int var4, float var5, float var6) {
      ResourceKey var7 = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("infinitykit", "infinity"));
      return new ArmorMaterial(
         var0,
         Map.of(ArmorType.HELMET, var1, ArmorType.CHESTPLATE, var2, ArmorType.LEGGINGS, var3, ArmorType.BOOTS, var4),
         15,
         SoundEvents.ARMOR_EQUIP_NETHERITE,
         var5,
         var6,
         REPAIRS_INFINITY,
         var7
      );
   }

   private static DeferredItem<GearItem> armourPiece(String var0, ArmorMaterial var1, ArmorType var2) {
      return ITEMS.registerItem(var0, GearItem::new, var2x -> var2x.humanoidArmor(var1, var2).rarity(Rarity.EPIC));
   }

   private static Properties shieldProps(Properties var0, int var1) {
      return var0.stacksTo(1)
         .durability(var1)
         .rarity(Rarity.EPIC)
         .equippableUnswappable(EquipmentSlot.OFFHAND)
         .delayedComponent(
            net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS,
            var0x -> new BlocksAttacks(
               0.25F,
               1.0F,
               List.of(new DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
               new ItemDamageFunction(3.0F, 1.0F, 1.0F),
               Optional.of(var0x.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
               Optional.of(SoundEvents.SHIELD_BLOCK),
               Optional.of(SoundEvents.SHIELD_BREAK)
            )
         )
         .component(net.minecraft.core.component.DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
   }

   public static List<Item> ownGear() {
      ArrayList var0 = new ArrayList();

      for (DeferredItem[] var2 : List.of(INFINPAIN, INFINRON, INFIN_GOLD, INFINDIA, INFINRITE)) {
         for (DeferredItem var6 : var2) {
            var0.add((Item)var6.get());
         }
      }

      for (DeferredItem[] var2 : List.of(INFINPAIN_TOOLS, INFINRON_TOOLS, INFIN_GOLD_TOOLS, INFINDIA_TOOLS, INFINRITE_TOOLS)) {
         for (DeferredItem var6 : var2) {
            var0.add((Item)var6.get());
         }
      }

      var0.add((Item)INFINITY_SHIELD.get());
      // Shield is one tier only (0.5.6). Infindia Shield stays registered
      // so old worlds keep their item, but kits/creative no longer give it.
      var0.add((Item)INFINITY_HOE_CAN.get());
      return var0;
   }

   public InfinityKit(IEventBus var1, ModContainer var2) {
      ATTACHMENTS.register(var1);
      DATA_COMPONENTS.register(var1);
      ITEMS.register(var1);
      ENTITIES.register(var1);
      var1.addListener(InfinityKit::onEntityAttributes);
      RECIPE_SERIALIZERS.register(var1);
      var1.addListener(InfinityKit::onBuildCreativeTab);
      var1.addListener(QuestInstallerHook::onCommonSetup);
      var1.addListener(InfinityKit::onRegisterPayloads);
      var2.registerConfig(Type.COMMON, InfinityKitConfig.SPEC);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerLoggedIn);
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, InfinityKit::onPlayerDrops);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerRespawn);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onRegisterCommands);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onIncomingDamage);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerTick);
      NeoForge.EVENT_BUS.addListener(InfinityKit::onItemCrafted);
      LOGGER.info("Infinity Kit loading: the kit you start with, and the kit you end with.");
   }

   private static void onRegisterPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent var0) {
      var0.registrar("1").playToServer(HoeCanPayload.TYPE, HoeCanPayload.STREAM_CODEC, HoeCanPayload::handle);
   }

   private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent var0) {
      if (var0.getTabKey().identifier().getPath().equals("food_and_drinks")) {
         var0.accept((ItemLike)INFINITE_COOKIE.get());
      }

      if (var0.getTabKey().identifier().getPath().equals("tools_and_utilities")) {
         var0.accept((ItemLike)REPAIR_TOOLBOX.get());
         var0.accept((ItemLike)INFINITY_HOE_CAN.get());

         for (DeferredItem[] var2 : List.of(INFINPAIN_TOOLS, INFINRON_TOOLS, INFIN_GOLD_TOOLS, INFINDIA_TOOLS, INFINRITE_TOOLS)) {
            for (DeferredItem var6 : var2) {
               var0.accept((ItemLike)var6.get());
            }
         }
      }

      if (var0.getTabKey().identifier().getPath().equals("spawn_eggs")) {
         var0.accept((ItemLike)MISSY_SPAWN_EGG.get());
      }

      if (var0.getTabKey().identifier().getPath().equals("combat")) {
         for (Item var2 : ownGear()) {
            var0.accept(var2);
         }
      }
   }

   private static void onPlayerLoggedIn(PlayerLoggedInEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         restorePendingSoulboundItems(var1);

         for (int var7 = 0; var7 < var1.getInventory().getContainerSize(); var7++) {
            ItemStack var3 = var1.getInventory().getItem(var7);
            if (isSoulbound(var3)) {
               KitTiers.stampDurability(var3);
            }
         }

         for (EquipmentSlot var5 : EquipmentSlot.values()) {
            ItemStack var6 = var1.getItemBySlot(var5);
            if (isSoulbound(var6)) {
               KitTiers.stampDurability(var6);
            }
         }

         if (!Boolean.TRUE.equals(((IAttachmentHolder)var1).getData(KIT_GIVEN.get()))) {
            giveKit(var1);
            ((IAttachmentHolder)var1).setData(KIT_GIVEN.get(), true);
            ((IAttachmentHolder)var1).setData(COOKIE_GIVEN.get(), true);
            var1.sendSystemMessage(Component.translatable("infinitykit.kit.received"));
            LOGGER.info("Gave the Infinity Kit to {} on first login.", var1.getGameProfile().name());
         } else if (!Boolean.TRUE.equals(((IAttachmentHolder)var1).getData(COOKIE_GIVEN.get()))) {
            give(var1, makeCookie());
            ((IAttachmentHolder)var1).setData(COOKIE_GIVEN.get(), true);
            var1.sendSystemMessage(Component.translatable("infinitykit.cookie.received"));
            LOGGER.info("Gave the infinite cookie to {} (existing kit owner).", var1.getGameProfile().name());
         }
      }
   }

   private static void onPlayerDrops(LivingDropsEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         ArrayList var7 = new ArrayList((Collection)((IAttachmentHolder)var1).getData(PENDING_SOULBOUND_ITEMS.get()));
         boolean var3 = false;
         Iterator var4 = var0.getDrops().iterator();

         while (var4.hasNext()) {
            ItemEntity var5 = (ItemEntity)var4.next();
            ItemStack var6 = var5.getItem();
            if (isSoulbound(var6)) {
               var7.add(var6.copy());
               var4.remove();
               var3 = true;
            }
         }

         if (var3) {
            ((IAttachmentHolder)var1).setData(PENDING_SOULBOUND_ITEMS.get(), var7);
            LOGGER.debug("Kept {} soulbound Infinity Kit item stack(s) for {} through death.", var7.size(), var1.getGameProfile().name());
         }
      }
   }

   private static void onPlayerRespawn(PlayerRespawnEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         restorePendingSoulboundItems(var1);
      }
   }

   public static int upgradeCostPublic() {
      return upgradeCost();
   }

   public static boolean craftingGridRepairs() {
      try {
         return (Boolean)InfinityKitConfig.CRAFTING_GRID_REPAIRS.get();
      } catch (RuntimeException var1) {
         return true;
      }
   }

   public static boolean smithingUpgrades() {
      try {
         return (Boolean)InfinityKitConfig.SMITHING_UPGRADES.get();
      } catch (RuntimeException var1) {
         return true;
      }
   }

   static int upgradeCost() {
      try {
         return Math.max(1, (Integer)InfinityKitConfig.UPGRADE_COST.get());
      } catch (RuntimeException var1) {
         return 2;
      }
   }

   static void markSoulbound(ItemStack var0) {
      var0.set((DataComponentType)SOULBOUND.get(), true);
   }

   static void markTier(ItemStack var0, String var1, boolean var2) {
      var0.set((DataComponentType)SOULBOUND.get(), true);
      var0.set((DataComponentType)KIT_TIER.get(), var1);
      if (var2 || Boolean.TRUE.equals(var0.get((DataComponentType)LAVA_UNLOCKED.get()))) {
         var0.set((DataComponentType)LAVA_UNLOCKED.get(), true);
      }
   }

   static boolean lavaUnlocked(ItemStack var0) {
      String var1 = var0.getItem().toString();
      return !var1.contains("infin_gold") && !var1.contains("infindia") && !var1.contains("infinrite")
         ? Boolean.TRUE.equals(var0.getOrDefault((DataComponentType)LAVA_UNLOCKED.get(), false))
            || "gold".equals(var0.get((DataComponentType)KIT_TIER.get()))
            || "diamond".equals(var0.get((DataComponentType)KIT_TIER.get()))
            || "netherite".equals(var0.get((DataComponentType)KIT_TIER.get()))
         : true;
   }

   static boolean isGoldOrBetterArmour(ItemStack var0) {
      Item var1 = var0.getItem();
      return var1 == net.minecraft.world.item.Items.GOLDEN_HELMET
         || var1 == net.minecraft.world.item.Items.GOLDEN_CHESTPLATE
         || var1 == net.minecraft.world.item.Items.GOLDEN_LEGGINGS
         || var1 == net.minecraft.world.item.Items.GOLDEN_BOOTS
         || var1 == net.minecraft.world.item.Items.DIAMOND_HELMET
         || var1 == net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
         || var1 == net.minecraft.world.item.Items.DIAMOND_LEGGINGS
         || var1 == net.minecraft.world.item.Items.DIAMOND_BOOTS
         || var1 == net.minecraft.world.item.Items.NETHERITE_HELMET
         || var1 == net.minecraft.world.item.Items.NETHERITE_CHESTPLATE
         || var1 == net.minecraft.world.item.Items.NETHERITE_LEGGINGS
         || var1 == net.minecraft.world.item.Items.NETHERITE_BOOTS;
   }

   static boolean fullLavaSet(Player var0) {
      try {
         if (!(Boolean)InfinityKitConfig.GOLD_LAVA_IMMUNITY.get()) {
            return false;
         }
      } catch (RuntimeException var6) {
      }

      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         ItemStack var5 = var0.getItemBySlot(var4);
         if (var5.isEmpty() || !lavaUnlocked(var5)) {
            return false;
         }

         if (!isSoulbound(var5) && !isGoldOrBetterArmour(var5)) {
            return false;
         }
      }

      return true;
   }

   private static void onItemCrafted(ItemCraftedEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer) {
         Container var1 = var0.getInventory();
         ItemStack var2 = var0.getCrafting();
         if (!var2.isEmpty()) {
            ItemStack var3 = null;
            boolean var4 = false;

            for (int var5 = 0; var5 < var1.getContainerSize(); var5++) {
               ItemStack var6 = var1.getItem(var5);
               if (var6.is((Item)REPAIR_TOOLBOX.get())) {
                  var4 = true;
               } else if (!var6.isEmpty() && KitTiers.hasRepairMaterial(var6) && (var4 || isSoulbound(var6) || KitTiers.stepFor(var6) != null) && var3 == null) {
                  var3 = var6;
               }
            }

            if (var3 != null) {
               KitTiers.Step var13 = KitTiers.stepFor(var3);
               boolean var14 = var13 != null && var2.is(var13.to());
               int var7;
               Predicate<ItemStack> var8;
               if (var14) {
                  var7 = upgradeCost();
                  var8 = var1x -> var1x.is(var13.material());
               } else {
                  if (!var2.is(var3.getItem()) || var3.getDamageValue() <= 0) {
                     return;
                  }

                  var7 = KitTiers.repairCost(var3);
                  ItemStack var9 = var3;
                  var8 = var1x -> KitTiers.isRepairMaterial(var9, var1x);
               }

               int var15 = var7 - 1;

               for (int var10 = 0; var10 < var1.getContainerSize() && var15 > 0; var10++) {
                  ItemStack var11 = var1.getItem(var10);
                  if (!var11.isEmpty() && var11 != var3 && !var11.is((Item)REPAIR_TOOLBOX.get()) && var8.test(var11)) {
                     int var12 = Math.min(var15, var11.getCount());
                     var11.shrink(var12);
                     var15 -= var12;
                     var1.setItem(var10, var11);
                  }
               }
            }
         }
      }
   }

   private static void onIncomingDamage(LivingIncomingDamageEvent var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         DamageSource var4 = var0.getSource();
         boolean var3 = var4.is(DamageTypes.LAVA) || var4.is(DamageTypeTags.IS_FIRE);
         if (var3 && fullLavaSet(var1)) {
            var0.setCanceled(true);
            var1.clearFire();
            var1.setRemainingFireTicks(-20);
         }
      }
   }

   public static boolean snowBoots(ItemStack var0) {
      try {
         if (!(Boolean)InfinityKitConfig.POWDERED_SNOW_BOOTS.get()) {
            return false;
         }
      } catch (RuntimeException var2) {
      }

      Item var1 = var0.getItem();
      if (!isSoulbound(var0) && !var1.toString().contains("infinitykit:")) {
         return false;
      } else {
         return var1.toString().contains("infinitykit:")
            ? true
            : var1 == net.minecraft.world.item.Items.CHAINMAIL_BOOTS
               || var1 == net.minecraft.world.item.Items.IRON_BOOTS
               || var1 == net.minecraft.world.item.Items.GOLDEN_BOOTS
               || var1 == net.minecraft.world.item.Items.DIAMOND_BOOTS
               || var1 == net.minecraft.world.item.Items.NETHERITE_BOOTS;
      }
   }

   private static void onPlayerTick(Post var0) {
      if (var0.getEntity() instanceof ServerPlayer var1) {
         if (fullLavaSet(var1)) {
            var1.clearFire();
            var1.setRemainingFireTicks(-20);
         }

         boolean var16 = false;
         int var3 = 2;
         int var4 = 5;

         try {
            var16 = (Boolean)InfinityKitConfig.COOKIE_SPRINT.get();
            var3 = (Integer)InfinityKitConfig.COOKIE_SPRINT_LEVEL.get();
            var4 = (Integer)InfinityKitConfig.COOKIE_SPRINT_SECONDS.get();
         } catch (RuntimeException var15) {
         }

         if (var16 && var1.isSprinting() && var1.getMainHandItem().is((Item)INFINITE_COOKIE.get())) {
            var1.addEffect(new MobEffectInstance(MobEffects.SPEED, var4 * 20, Math.max(0, var3 - 1), false, false, true));
         }

         long var5 = (Long)((IAttachmentHolder)var1).getData(FLY_UNTIL.get());
         if (var5 > 0L && !var1.isCreative() && !var1.isSpectator()) {
            long var7 = var1.level().getGameTime();
            long var9 = var5 - var7;
            if (var9 <= 0L) {
               ((IAttachmentHolder)var1).setData(FLY_UNTIL.get(), 0L);
               FLY_WARNED.remove(var1.getUUID());
               var1.getAbilities().mayfly = false;
               var1.getAbilities().flying = false;
               var1.onUpdateAbilities();
               int var11 = 30;
               String var12 = "slow_falling";

               try {
                  var11 = (Integer)InfinityKitConfig.FLY_FADE_SECONDS.get();
                  var12 = (String)InfinityKitConfig.FLY_FADE_EFFECT.get();
               } catch (RuntimeException var14) {
               }

               if (var11 > 0) {
                  Holder var13 = "levitation".equalsIgnoreCase(var12) ? MobEffects.LEVITATION : MobEffects.SLOW_FALLING;
                  var1.addEffect(new MobEffectInstance(var13, var11 * 20, 0, false, false, true));
               }

               var1.sendSystemMessage(Component.translatable("infinitykit.fly.ended", new Object[]{fadeName()}));
            } else {
               if (var9 % 20L == 0L) {
                  var1.sendSystemMessage(Component.translatable("infinitykit.fly.status", new Object[]{var9 / 1200L, var9 / 20L % 60L}), true);
               }

               if (var9 <= 1200L && FLY_WARNED.add(var1.getUUID())) {
                  var1.sendSystemMessage(Component.translatable("infinitykit.fly.warning"));
               }
            }
         }
      }
   }

   private static String fadeName() {
      try {
         return "levitation".equalsIgnoreCase((String)InfinityKitConfig.FLY_FADE_EFFECT.get()) ? "Levitation" : "Slow Falling";
      } catch (RuntimeException var1) {
         return "Slow Falling";
      }
   }

   private static int runFlyMode(CommandContext<CommandSourceStack> var0, String var1) throws CommandSyntaxException {
      ServerPlayer var2 = ((CommandSourceStack)var0.getSource()).getPlayerOrException();
      long var3 = (Long)((IAttachmentHolder)var2).getData(FLY_UNTIL.get());
      boolean var5 = var3 > var2.level().getGameTime();
      if ("status".equals(var1)) {
         if (var5) {
            long var14 = var3 - var2.level().getGameTime();
            ((CommandSourceStack)var0.getSource())
               .sendSuccess(() -> Component.translatable("infinitykit.fly.status", new Object[]{var14 / 1200L, var14 / 20L % 60L}), false);
         } else {
            ((CommandSourceStack)var0.getSource()).sendSuccess(() -> Component.translatable("infinitykit.fly.off_status"), false);
         }

         return 1;
      } else if ("off".equals(var1) || "toggle".equals(var1) && var5) {
         ((IAttachmentHolder)var2).setData(FLY_UNTIL.get(), 0L);
         FLY_WARNED.remove(var2.getUUID());
         if (!var2.isCreative() && !var2.isSpectator()) {
            var2.getAbilities().mayfly = false;
            var2.getAbilities().flying = false;
            var2.onUpdateAbilities();
            int var13 = 30;

            try {
               var13 = (Integer)InfinityKitConfig.FLY_FADE_SECONDS.get();
            } catch (RuntimeException var12) {
            }

            if (var13 > 0) {
               var2.addEffect(
                  new MobEffectInstance("Levitation".equals(fadeName()) ? MobEffects.LEVITATION : MobEffects.SLOW_FALLING, var13 * 20, 0, false, false, true)
               );
            }
         }

         ((CommandSourceStack)var0.getSource()).sendSuccess(() -> Component.translatable("infinitykit.fly.ended", new Object[]{fadeName()}), false);
         return 1;
      } else {
         boolean var6 = true;
         int var7 = 20;

         try {
            var6 = (Boolean)InfinityKitConfig.FLY_ENABLED.get();
            var7 = (Integer)InfinityKitConfig.FLY_MINUTES.get();
         } catch (RuntimeException var11) {
         }

         if (!var6) {
            ((CommandSourceStack)var0.getSource()).sendFailure(Component.translatable("infinitykit.fly.disabled"));
            return 0;
         } else if (!var2.isCreative() && !var2.isSpectator()) {
            long var8 = var2.level().getGameTime() + var7 * 60L * 20L;
            ((IAttachmentHolder)var2).setData(FLY_UNTIL.get(), var8);
            FLY_WARNED.remove(var2.getUUID());
            var2.getAbilities().mayfly = true;
            var2.getAbilities().flying = true;
            var2.onUpdateAbilities();
            int var10 = var7;
            ((CommandSourceStack)var0.getSource()).sendSuccess(() -> Component.translatable("infinitykit.fly.on", new Object[]{var10, fadeName()}), false);
            return 1;
         } else {
            ((CommandSourceStack)var0.getSource()).sendSuccess(() -> Component.translatable("infinitykit.fly.already"), false);
            return 1;
         }
      }
   }

   private static int runGive(CommandContext<CommandSourceStack> var0, ServerPlayer var1, String var2) {
      giveTierKit(var1, var2);
      ((IAttachmentHolder)var1).setData(KIT_GIVEN.get(), true);
      ((IAttachmentHolder)var1).setData(COOKIE_GIVEN.get(), true);
      ((CommandSourceStack)var0.getSource())
         .sendSuccess(() -> Component.translatable("infinitykit.command.given_to", new Object[]{var1.getGameProfile().name()}), true);
      return 1;
   }

   private static void onEntityAttributes(EntityAttributeCreationEvent var0) {
      var0.put(MISSY.get(), MissyEntity.createAttributes().build());
   }

   /** Every Missy owned by this player, in every dimension. */
   private static java.util.List<MissyEntity> ownedMissys(ServerPlayer var0) {
      java.util.List<MissyEntity> var1 = new java.util.ArrayList<>();
      if (var0.level().getServer() != null) {
         for (net.minecraft.server.level.ServerLevel var2 : var0.level().getServer().getAllLevels()) {
            var1.addAll(var2.getEntities(
               net.minecraft.world.level.entity.EntityTypeTest.forClass(MissyEntity.class),
               var3 -> var3.isOwnedBy(var0)));
         }
      }
      return var1;
   }

   private static boolean debugLog() {
      try {
         return InfinityKitConfig.DEBUG_LOG.get();
      } catch (RuntimeException var0) {
         return false;
      }
   }

   private static int runMissy(CommandContext<CommandSourceStack> var0, String var1) throws CommandSyntaxException {
      ServerPlayer var2 = ((CommandSourceStack)var0.getSource()).getPlayerOrException();
      boolean var3 = true;
      try {
         var3 = InfinityKitConfig.MISSY_ENABLED.get();
      } catch (RuntimeException var8) {
      }
      if (!var3 && !"dismiss".equals(var1)) {
         ((CommandSourceStack)var0.getSource()).sendFailure(Component.translatable("infinitykit.missy.disabled"));
         return 0;
      }
      java.util.List<MissyEntity> var4 = ownedMissys(var2);
      if ("dismiss".equals(var1)) {
         var4.forEach(net.minecraft.world.entity.Entity::discard);
         if (debugLog()) {
            LOGGER.info("[InfinityKit debug] Dismissed {} Missy copy/copies for {}", var4.size(), var2.getGameProfile().name());
         }
         ((CommandSourceStack)var0.getSource()).sendSuccess(() -> Component.translatable("infinitykit.missy.dismissed"), false);
         return 1;
      }
      if (!var4.isEmpty()) {
         // One Missy per owner (0.5.3-beta): summon/recall brings the
         // existing one and clears any duplicates, never makes a new copy.
         MissyEntity var5 = var4.get(0);
         for (int var9 = 1; var9 < var4.size(); var9++) {
            var4.get(var9).discard();
         }
         var5.setOrderedToSit(false);
         var5.setInSittingPose(false);
         if (var5.level() != var2.level()) {
            var5.teleportTo(var2.level(), var2.getX() + 1.0, var2.getY(), var2.getZ() + 1.0,
               java.util.Set.of(), var2.getYRot(), 0.0F, true);
         } else {
            var5.teleportTo(var2.getX() + 1.0, var2.getY(), var2.getZ() + 1.0);
         }
         var5.syncMaxHealth();
         if (debugLog()) {
            LOGGER.info("[InfinityKit debug] Recalled existing Missy for {} ({} duplicate(s) cleared)",
               var2.getGameProfile().name(), var4.size() - 1);
         }
         var2.sendSystemMessage(MissyLines.say("greet_2"));
         return 1;
      }
      MissyEntity var6 = MISSY.get().create(var2.level(), EntitySpawnReason.COMMAND);
      if (var6 == null) {
         return 0;
      }
      var6.snapTo(var2.getX() + 1.0, var2.getY(), var2.getZ() + 1.0, var2.getYRot(), 0.0F);
      var6.tame(var2);
      var6.syncMaxHealth();
      var6.setHealth(var6.getMaxHealth());
      var2.level().addFreshEntity(var6);
      if (debugLog()) {
         LOGGER.info("[InfinityKit debug] Summoned new Missy for {} with {} HP",
            var2.getGameProfile().name(), var6.getMaxHealth());
      }
      var2.sendSystemMessage(MissyLines.say("greet_1"));
      return 1;
   }

   /** /ik admin config missy_hp <number> | debug_log true/false. Live, saved to config. */
   private static int runAdminConfig(CommandContext<CommandSourceStack> var0, String var1) {
      CommandSourceStack var2 = (CommandSourceStack)var0.getSource();
      try {
         if ("missy_hp".equals(var1)) {
            double var3 = com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(var0, "value");
            InfinityKitConfig.MISSY_MAX_HEALTH.set(var3);
            InfinityKitConfig.MISSY_MAX_HEALTH.save();
            if (var2.getEntity() instanceof ServerPlayer var5) {
               ownedMissys(var5).forEach(MissyEntity::syncMaxHealth);
            }
            var2.sendSuccess(() -> Component.literal("Missy max health set to " + var3 + " HP (saved to config)."), false);
            if (debugLog()) {
               LOGGER.info("[InfinityKit debug] Admin config missy_hp set to {}", var3);
            }
         } else if ("debug_log".equals(var1)) {
            boolean var3 = com.mojang.brigadier.arguments.BoolArgumentType.getBool(var0, "value");
            InfinityKitConfig.DEBUG_LOG.set(var3);
            InfinityKitConfig.DEBUG_LOG.save();
            var2.sendSuccess(() -> Component.literal("Infinity Kit debug log " + (var3 ? "ON" : "OFF") + " (saved to config)."), false);
            LOGGER.info("[InfinityKit debug] Admin config debug_log set to {}", var3);
         }
      } catch (RuntimeException var4) {
         var2.sendFailure(Component.literal("Could not set that config value: " + var4.getMessage()));
         return 0;
      }
      return 1;
   }

   private static void onRegisterCommands(RegisterCommandsEvent var0) {
      LiteralArgumentBuilder var1 = (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("give")
            .executes(var0x -> runGive(var0x, ((CommandSourceStack)var0x.getSource()).getPlayerOrException(), "starter")))
         .then(
            ((RequiredArgumentBuilder)Commands.argument("player", EntityArgument.player()).requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
               .executes(var0x -> runGive(var0x, EntityArgument.getPlayer(var0x, "player"), "starter"))
         );

      for (String var5 : new String[]{"basic", "starter", "chain", "infinpain", "iron", "infinron", "gold", "infin_gold", "diamond", "infindia", "netherite", "infinrite"}) {
         var1.then(
            ((LiteralArgumentBuilder)Commands.literal(var5)
                  .executes(var1x -> runGive(var1x, ((CommandSourceStack)var1x.getSource()).getPlayerOrException(), var5)))
               .then(
                  ((RequiredArgumentBuilder)Commands.argument("player", EntityArgument.player()).requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
                     .executes(var1x -> runGive(var1x, EntityArgument.getPlayer(var1x, "player"), var5))
               )
         );
      }

      LiteralArgumentBuilder var10 = (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("missy")
               .executes(var0x -> runMissy(var0x, "summon")))
            .then(Commands.literal("summon").executes(var0x -> runMissy(var0x, "summon"))))
         .then(Commands.literal("recall").executes(var0x -> runMissy(var0x, "recall")))
         .then(Commands.literal("dismiss").executes(var0x -> runMissy(var0x, "dismiss")));
      LiteralArgumentBuilder var11 = (LiteralArgumentBuilder)Commands.literal("admin")
         .requires(var0x -> ((CommandSourceStack)var0x).getServer().isSingleplayer()
            || Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test((CommandSourceStack)var0x))
         .then(Commands.literal("config")
            .then(Commands.literal("missy_hp")
               .then(Commands.argument("value", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(1.0, 1000.0))
                  .executes(var0x -> runAdminConfig(var0x, "missy_hp"))))
            .then(Commands.literal("debug_log")
               .then(Commands.argument("value", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                  .executes(var0x -> runAdminConfig(var0x, "debug_log")))));
      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("infinitykit").then(var1).then(var10).then(var11))
               .then(
                  ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("fly")
                              .executes(var0x -> runFlyMode(var0x, "toggle")))
                           .then(Commands.literal("on").executes(var0x -> runFlyMode(var0x, "on"))))
                        .then(Commands.literal("off").executes(var0x -> runFlyMode(var0x, "off"))))
                     .then(Commands.literal("status").executes(var0x -> runFlyMode(var0x, "status")))
               )
         );
      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("ik").then(var1).then(var10).then(var11));
      // /missy summon|recall|dismiss alias (Dark request, singleplayer-friendly)
      var0.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("missy")
               .executes(var0x -> runMissy(var0x, "summon")))
            .then(Commands.literal("summon").executes(var0x -> runMissy(var0x, "summon"))))
         .then(Commands.literal("recall").executes(var0x -> runMissy(var0x, "recall")))
         .then(Commands.literal("dismiss").executes(var0x -> runMissy(var0x, "dismiss"))));
      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("fly")
                        .executes(var0x -> runFlyMode(var0x, "toggle")))
                     .then(Commands.literal("on").executes(var0x -> runFlyMode(var0x, "on"))))
                  .then(Commands.literal("off").executes(var0x -> runFlyMode(var0x, "off"))))
               .then(Commands.literal("status").executes(var0x -> runFlyMode(var0x, "status")))
         );
   }

   private static void giveKit(ServerPlayer var0) {
      giveTierKit(var0, "starter");
   }

   private static void giveTierKit(ServerPlayer var0, String var1) {
      if ("basic".equals(var1)) {
         give(var0, makeCookie());
         give(var0, new ItemStack((ItemLike)REPAIR_TOOLBOX.get()));
         give(var0, makeHoeCan(var0));
         int var17 = 16;
         int var18 = 2;

         try {
            var17 = (Integer)InfinityKitConfig.STARTER_TORCHES.get();
            var18 = (Integer)InfinityKitConfig.STARTER_LANTERNS.get();
         } catch (RuntimeException var13) {
         }

         if (var17 > 0) {
            give(var0, new ItemStack(net.minecraft.world.item.Items.TORCH, var17));
         }

         if (var18 > 0) {
            give(var0, new ItemStack(net.minecraft.world.item.Items.LANTERN, var18));
         }
      } else {
         Item[] var2;
         Item[] var3;
         switch (var1) {
            case "iron":
            case "infinron":
               var2 = Arrays.stream(INFINRON).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               var3 = Arrays.stream(INFINRON_TOOLS).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               break;
            case "gold":
            case "infin_gold":
               var2 = Arrays.stream(INFIN_GOLD).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               var3 = Arrays.stream(INFIN_GOLD_TOOLS).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               break;
            case "diamond":
            case "infindia":
               var2 = Arrays.stream(INFINDIA).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               var3 = Arrays.stream(INFINDIA_TOOLS).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               break;
            case "netherite":
            case "infinrite":
               var2 = Arrays.stream(INFINRITE).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               var3 = Arrays.stream(INFINRITE_TOOLS).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               break;
            default:
               var2 = Arrays.stream(INFINPAIN).map(var0x -> (Item)var0x.get()).toArray(Item[]::new);
               var3 = new Item[]{(Item)INFINRON_TOOLS[0].get(), (Item)INFINPAIN_TOOLS[1].get(), (Item)INFINPAIN_TOOLS[2].get(), (Item)INFINPAIN_TOOLS[3].get(), (Item)INFINPAIN_TOOLS[4].get()};
         }

         EquipmentSlot[] var19 = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

         for (int var20 = 0; var20 < var19.length; var20++) {
            equipOrGive(var0, var19[var20], makeTierItem(var0, var2[var20], var1));
         }

         equipOrGive(
            var0,
            EquipmentSlot.OFFHAND,
            makeKitItem(var0, (Item)INFINITY_SHIELD.get())
         );

         for (Item var8 : var3) {
            give(var0, makeTierItem(var0, var8, var1));
         }

         give(var0, makeCookie());
         give(var0, makeHoeCan(var0));
         if ("starter".equals(var1) || "basic".equals(var1) || "chain".equals(var1) || "infinpain".equals(var1)) {
            int var22 = 16;
            int var24 = 2;

            try {
               var22 = (Integer)InfinityKitConfig.STARTER_TORCHES.get();
               var24 = (Integer)InfinityKitConfig.STARTER_LANTERNS.get();
            } catch (RuntimeException var14) {
            }

            if (var22 > 0) {
               give(var0, new ItemStack(net.minecraft.world.item.Items.TORCH, var22));
            }

            if (var24 > 0) {
               give(var0, new ItemStack(net.minecraft.world.item.Items.LANTERN, var24));
            }

            try {
               for (String var28 : (List<String>)InfinityKitConfig.EXTRA_ITEMS.get()) {
                  String[] var9 = var28.split("\\|");
                  if (var9.length != 2) {
                     LOGGER.warn("Skipping bad extra_items entry: {}", var28);
                  } else {
                     Identifier var10 = Identifier.tryParse(var9[0].trim());

                     int var11;
                     try {
                        var11 = Math.max(1, Math.min(64, Integer.parseInt(var9[1].trim())));
                     } catch (NumberFormatException var15) {
                        LOGGER.warn("Skipping extra_items entry with bad count: {}", var28);
                        continue;
                     }

                     Optional var12 = var10 == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(var10);
                     if (var12.isEmpty()) {
                        LOGGER.info("Skipping extra item {} because it is not present.", var28);
                     } else {
                        give(var0, new ItemStack((ItemLike)var12.get(), var11));
                     }
                  }
               }
            } catch (RuntimeException var16) {
            }
         }

         for (String var25 : (List<String>)InfinityKitConfig.OPTIONAL_ITEMS.get()) {
            Identifier var27 = Identifier.tryParse(var25);
            if (var27 == null) {
               LOGGER.warn("Skipping invalid optional Infinity Kit item ID: {}", var25);
            } else {
               Optional var29 = BuiltInRegistries.ITEM.getOptional(var27);
               if (var29.isEmpty()) {
                  LOGGER.info("Skipping optional Infinity Kit item {} because it is not present.", var27);
               } else {
                  give(var0, makeKitItem(var0, (Item)var29.get()));
               }
            }
         }
      }
   }

   private static ItemStack makeKitItem(ServerPlayer var0, Item var1) {
      ItemStack var2 = new ItemStack(var1);
      var2.set((DataComponentType)SOULBOUND.get(), true);
      KitTiers.stampDurability(var2);
      Reference var3 = var0.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MENDING);
      var2.enchant(var3, 1);
      return var2;
   }

   private static ItemStack makeTierItem(ServerPlayer var0, Item var1, String var2) {
      ItemStack var3 = makeKitItem(var0, var1);
      if (!"starter".equals(var2) && !"basic".equals(var2) && !"chain".equals(var2) && !"infinpain".equals(var2)) {
         boolean var4 = "gold".equals(var2) || "infin_gold".equals(var2) || "diamond".equals(var2) || "infindia".equals(var2) || "netherite".equals(var2) || "infinrite".equals(var2);
         markTier(var3, var2, var4);
      }

      return var3;
   }

   private static ItemStack makeHoeCan(ServerPlayer var0) {
      ItemStack var1 = makeKitItem(var0, (Item)INFINITY_HOE_CAN.get());
      var1.set((DataComponentType)HOE_CAN_WATER.get(), HoeCanItem.CAPACITY_MB);
      var1.set((DataComponentType)HOE_CAN_AREA.get(), 3);
      var1.set((DataComponentType)HOE_CAN_WATER_MODE.get(), true);
      return var1;
   }

   private static ItemStack makeCookie() {
      ItemStack var0 = new ItemStack((ItemLike)INFINITE_COOKIE.get());
      var0.set((DataComponentType)SOULBOUND.get(), true);
      var0.set((DataComponentType)COOKIE_STATE.get(), new InfinityKit.CookieState(cookieMaxUses(), 0L));
      syncCookieModel(var0);
      return var0;
   }

   static int cookieMaxUses() {
      try {
         return (Integer)InfinityKitConfig.COOKIE_USES.get();
      } catch (RuntimeException var1) {
         return 8;
      }
   }

   private static long cookieRechargeTicks() {
      try {
         return ((Integer)InfinityKitConfig.COOKIE_RECHARGE_SECONDS.get()).intValue() * 20L;
      } catch (RuntimeException var1) {
         return 1200L;
      }
   }

   static int cookieUses(ItemStack var0) {
      InfinityKit.CookieState var1 = (InfinityKit.CookieState)var0.get((DataComponentType)COOKIE_STATE.get());
      return var1 == null ? cookieMaxUses() : Math.max(0, Math.min(var1.uses(), cookieMaxUses()));
   }

   static void spendCookieUse(ItemStack var0, long var1) {
      int var3 = cookieMaxUses();
      InfinityKit.CookieState var4 = (InfinityKit.CookieState)var0.get((DataComponentType)COOKIE_STATE.get());
      int var5 = var4 == null ? var3 : Math.max(0, Math.min(var4.uses(), var3));
      long var6 = var4 == null ? 0L : var4.nextRechargeTick();
      if (var5 >= var3 || var6 <= 0L) {
         var6 = var1 + cookieRechargeTicks();
      }

      var0.set((DataComponentType)COOKIE_STATE.get(), new InfinityKit.CookieState(Math.max(0, var5 - 1), var6));
      syncCookieModel(var0);
   }

   static void applyCookieRecharge(ItemStack var0, long var1) {
      InfinityKit.CookieState var3 = (InfinityKit.CookieState)var0.get((DataComponentType)COOKIE_STATE.get());
      if (var3 == null) {
         syncCookieModel(var0);
      } else {
         int var4 = cookieMaxUses();
         int var5 = Math.max(0, Math.min(var3.uses(), var4));
         long var6 = var3.nextRechargeTick();
         if (var5 < var4 && var6 > 0L && var1 >= var6) {
            long var8 = Math.max(1L, cookieRechargeTicks());
            long var10 = 1L + (var1 - var6) / var8;
            var5 = (int)Math.min(var4, var5 + var10);
            var6 = var5 >= var4 ? 0L : var6 + var10 * var8;
            var0.set((DataComponentType)COOKIE_STATE.get(), new InfinityKit.CookieState(var5, var6));
            syncCookieModel(var0);
         } else {
            syncCookieModel(var0);
         }
      }
   }

   static void syncCookieModel(ItemStack var0) {
      boolean var1 = cookieUses(var0) <= 0;
      CustomModelData var2 = new CustomModelData(List.of(), List.of(var1), List.of(), List.of());
      if (!var2.equals(var0.get(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA))) {
         var0.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, var2);
      }
   }

   static boolean isSoulbound(ItemStack var0) {
      return !var0.isEmpty() && Boolean.TRUE.equals(var0.getOrDefault((DataComponentType)SOULBOUND.get(), false));
   }

   private static void restorePendingSoulboundItems(ServerPlayer var0) {
      List var1 = (List)((IAttachmentHolder)var0).getData(PENDING_SOULBOUND_ITEMS.get());
      if (!var1.isEmpty()) {
         ArrayList<ItemStack> var2 = new ArrayList<ItemStack>(var1);
         ((IAttachmentHolder)var0).setData(PENDING_SOULBOUND_ITEMS.get(), new ArrayList());

         for (ItemStack var4 : var2) {
            if (!var4.isEmpty()) {
               restore(var0, var4);
            }
         }
      }
   }

   private static void restore(ServerPlayer var0, ItemStack var1) {
      if (!var1.is(net.minecraft.world.item.Items.SHIELD) && !var1.is((Item)INFINITY_SHIELD.get()) && !var1.is((Item)INFINDIA_SHIELD.get())) {
         Equippable var2 = (Equippable)var1.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
         EquipmentSlot var3 = var2 == null ? null : var2.slot();
         if (var3 != null && var3.isArmor()) {
            equipOrGive(var0, var3, var1);
         } else {
            give(var0, var1);
         }
      } else {
         equipOrGive(var0, EquipmentSlot.OFFHAND, var1);
      }
   }

   private static void equipOrGive(ServerPlayer var0, EquipmentSlot var1, ItemStack var2) {
      if (var0.getItemBySlot(var1).isEmpty()) {
         var0.setItemSlot(var1, var2);
      } else {
         give(var0, var2);
      }
   }

   private static void give(ServerPlayer var0, ItemStack var1) {
      if (!var0.getInventory().add(var1)) {
         var0.drop(var1, false);
      }
   }

   public record CookieState(int uses, long nextRechargeTick) {
      public static final Codec<InfinityKit.CookieState> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               Codec.INT.fieldOf("uses").forGetter(InfinityKit.CookieState::uses),
               Codec.LONG.optionalFieldOf("next_recharge_tick", 0L).forGetter(InfinityKit.CookieState::nextRechargeTick)
            )
            .apply(var0, InfinityKit.CookieState::new)
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, InfinityKit.CookieState> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, InfinityKit.CookieState::uses, ByteBufCodecs.VAR_LONG, InfinityKit.CookieState::nextRechargeTick, InfinityKit.CookieState::new
      );
   }
}
