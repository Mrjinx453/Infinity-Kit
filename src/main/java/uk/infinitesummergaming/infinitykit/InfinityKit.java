package uk.infinitesummergaming.infinitykit;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import org.slf4j.Logger;

@Mod(InfinityKit.MOD_ID)
public final class InfinityKit {
    public static final String MOD_ID = "infinitykit";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    private static final Supplier<AttachmentType<Boolean>> KIT_GIVEN = ATTACHMENTS.register(
            "kit_given",
            () -> AttachmentType.<Boolean>builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("given"))
                    .copyOnDeath()
                    .build());

    /** Set once the infinite cookie has been handed over (0.2.0 onwards). */
    private static final Supplier<AttachmentType<Boolean>> COOKIE_GIVEN = ATTACHMENTS.register(
            "cookie_given",
            () -> AttachmentType.<Boolean>builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("given"))
                    .copyOnDeath()
                    .build());

    private static final Supplier<AttachmentType<List<ItemStack>>> PENDING_SOULBOUND_ITEMS = ATTACHMENTS.register(
            "pending_soulbound_items",
            () -> AttachmentType.<List<ItemStack>>builder((Supplier<List<ItemStack>>) ArrayList::new)
                    .serialize(Codec.list(ItemStack.OPTIONAL_CODEC).fieldOf("items"))
                    .copyOnDeath()
                    .build());

    /** Game tick /fly runs out (0 = not temp-flying). 0.3.7. */
    private static final Supplier<AttachmentType<Long>> FLY_UNTIL = ATTACHMENTS.register(
            "fly_until",
            () -> AttachmentType.<Long>builder(() -> 0L)
                    .serialize(Codec.LONG.fieldOf("until"))
                    .copyOnDeath()
                    .build());

    private static final java.util.Set<java.util.UUID> FLY_WARNED =
            java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    private static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SOULBOUND =
            DATA_COMPONENTS.<Boolean>registerComponentType(
                    "soulbound",
                    builder -> builder
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL));

    /** Uses left on an infinite cookie, and the game tick the next use comes back. */
    public record CookieState(int uses, long nextRechargeTick) {
        public static final Codec<CookieState> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(
                i -> i.group(
                        Codec.INT.fieldOf("uses").forGetter(CookieState::uses),
                        Codec.LONG.optionalFieldOf("next_recharge_tick", 0L).forGetter(CookieState::nextRechargeTick)
                ).apply(i, CookieState::new));
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CookieState> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, CookieState::uses,
                        ByteBufCodecs.VAR_LONG, CookieState::nextRechargeTick,
                        CookieState::new);
    }

    static final DeferredHolder<DataComponentType<?>, DataComponentType<CookieState>> COOKIE_STATE =
            DATA_COMPONENTS.<CookieState>registerComponentType(
                    "cookie_state",
                    builder -> builder
                            .persistent(CookieState.CODEC)
                            .networkSynchronized(CookieState.STREAM_CODEC));

    static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> KIT_TIER =
            DATA_COMPONENTS.<String>registerComponentType("kit_tier",
                    builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LAVA_UNLOCKED =
            DATA_COMPONENTS.<Boolean>registerComponentType("lava_unlocked",
                    builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
    static final Supplier<net.minecraft.world.item.crafting.RecipeSerializer<KitRepairRecipe>> KIT_REPAIR = RECIPE_SERIALIZERS.register("kit_repair", () -> KitRepairRecipe.SERIALIZER);
    static final Supplier<net.minecraft.world.item.crafting.RecipeSerializer<KitUpgradeRecipe>> KIT_UPGRADE = RECIPE_SERIALIZERS.register("kit_upgrade", () -> KitUpgradeRecipe.SERIALIZER);
    static final Supplier<net.minecraft.world.item.crafting.RecipeSerializer<KitSmithingRecipe>> KIT_SMITHING = RECIPE_SERIALIZERS.register("kit_smithing_upgrade", () -> KitSmithingRecipe.SERIALIZER);
    public static final net.neoforged.neoforge.registries.DeferredItem<ToolboxItem> REPAIR_TOOLBOX =
            ITEMS.registerItem("repair_toolbox", ToolboxItem::new, properties -> properties.stacksTo(1));

    public static final net.neoforged.neoforge.registries.DeferredItem<InfiniteCookieItem> INFINITE_COOKIE =
            ITEMS.registerItem("infinite_cookie", InfiniteCookieItem::new,
                    properties -> properties.stacksTo(1).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).alwaysEdible().build()));

    // ADD-1/2 (0.4.5-beta): own InfinityKit armour + shields.
    public static final TagKey<Item> REPAIRS_INFINITY = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "repairs_infinity"));
    private static ArmorMaterial gearMaterial(int factor, int h,int c,int l,int b, float tough, float kb) {
        var asset = net.minecraft.resources.ResourceKey.create(EquipmentAssets.ROOT_ID,
                Identifier.fromNamespaceAndPath(MOD_ID, "infinity"));
        return new ArmorMaterial(factor, java.util.Map.of(ArmorType.HELMET,h,ArmorType.CHESTPLATE,c,
                ArmorType.LEGGINGS,l,ArmorType.BOOTS,b), 15, SoundEvents.ARMOR_EQUIP_NETHERITE,
                tough, kb, REPAIRS_INFINITY, asset);
    }
    private static net.neoforged.neoforge.registries.DeferredItem<GearItem> armourPiece(
            String id, ArmorMaterial m, ArmorType t) {
        return ITEMS.registerItem(id, GearItem::new,
                props -> props.humanoidArmor(m,t).rarity(Rarity.EPIC));
    }
    private static final ArmorMaterial M_CHAIN=gearMaterial(15,2,5,4,2,0,0);
    private static final ArmorMaterial M_IRON=gearMaterial(25,2,6,5,2,0,0);
    private static final ArmorMaterial M_GOLD=gearMaterial(25,3,7,5,3,1,0);
    private static final ArmorMaterial M_DIA=gearMaterial(40,4,9,7,4,2,0);
    private static final ArmorMaterial M_NETH=gearMaterial(45,5,10,8,5,3,0.1F);
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem>[] INFINPAIN=new net.neoforged.neoforge.registries.DeferredItem[]{
        armourPiece("infinpain_helmet",M_CHAIN,ArmorType.HELMET),armourPiece("infinpain_chestplate",M_CHAIN,ArmorType.CHESTPLATE),
        armourPiece("infinpain_leggings",M_CHAIN,ArmorType.LEGGINGS),armourPiece("infinpain_boots",M_CHAIN,ArmorType.BOOTS)};
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem>[] INFINRON=new net.neoforged.neoforge.registries.DeferredItem[]{
        armourPiece("infinron_helmet",M_IRON,ArmorType.HELMET),armourPiece("infinron_chestplate",M_IRON,ArmorType.CHESTPLATE),
        armourPiece("infinron_leggings",M_IRON,ArmorType.LEGGINGS),armourPiece("infinron_boots",M_IRON,ArmorType.BOOTS)};
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem>[] INFIN_GOLD=new net.neoforged.neoforge.registries.DeferredItem[]{
        armourPiece("infin_gold_helmet",M_GOLD,ArmorType.HELMET),armourPiece("infin_gold_chestplate",M_GOLD,ArmorType.CHESTPLATE),
        armourPiece("infin_gold_leggings",M_GOLD,ArmorType.LEGGINGS),armourPiece("infin_gold_boots",M_GOLD,ArmorType.BOOTS)};
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem>[] INFINDIA=new net.neoforged.neoforge.registries.DeferredItem[]{
        armourPiece("infindia_helmet",M_DIA,ArmorType.HELMET),armourPiece("infindia_chestplate",M_DIA,ArmorType.CHESTPLATE),
        armourPiece("infindia_leggings",M_DIA,ArmorType.LEGGINGS),armourPiece("infindia_boots",M_DIA,ArmorType.BOOTS)};
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem>[] INFINRITE=new net.neoforged.neoforge.registries.DeferredItem[]{
        armourPiece("infinrite_helmet",M_NETH,ArmorType.HELMET),armourPiece("infinrite_chestplate",M_NETH,ArmorType.CHESTPLATE),
        armourPiece("infinrite_leggings",M_NETH,ArmorType.LEGGINGS),armourPiece("infinrite_boots",M_NETH,ArmorType.BOOTS)};

    // Own Infinity tools (0.4.7-beta, Route B): same tier names as the armour,
    // blade style, Low (2D) / High (3D) via the existing quality switch.
    // Normal vanilla tool components, so Apotheosis sorts them itself:
    // sword/axe = melee_weapon, pickaxe/shovel = breaker.
    public static final net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] INFINPAIN_TOOLS = toolSet("infinpain", ToolMaterial.STONE, 7.0F, -3.2F, false);
    public static final net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] INFINRON_TOOLS = toolSet("infinron", ToolMaterial.IRON, 6.0F, -3.1F, false);
    public static final net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] INFIN_GOLD_TOOLS = toolSet("infin_gold", ToolMaterial.GOLD, 6.0F, -3.0F, false);
    public static final net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] INFINDIA_TOOLS = toolSet("infindia", ToolMaterial.DIAMOND, 5.0F, -3.0F, false);
    public static final net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] INFINRITE_TOOLS = toolSet("infinrite", ToolMaterial.NETHERITE, 5.0F, -3.0F, true);

    /** One tier of own tools: [sword, axe, shovel, pickaxe], vanilla baselines. */
    @SuppressWarnings("unchecked")
    private static net.neoforged.neoforge.registries.DeferredItem<? extends Item>[] toolSet(
            String prefix, ToolMaterial material, float axeDamage, float axeSpeed, boolean fireResistant) {
        return new net.neoforged.neoforge.registries.DeferredItem[]{
            ITEMS.registerItem(prefix + "_sword", GearItem::new,
                props -> fireResistant ? props.sword(material, 3.0F, -2.4F).rarity(Rarity.EPIC).fireResistant()
                                       : props.sword(material, 3.0F, -2.4F).rarity(Rarity.EPIC)),
            ITEMS.registerItem(prefix + "_axe", props -> new InfinityAxeItem(material, axeDamage, axeSpeed,
                fireResistant ? props.rarity(Rarity.EPIC).fireResistant() : props.rarity(Rarity.EPIC))),
            ITEMS.registerItem(prefix + "_shovel", props -> new InfinityShovelItem(material, 1.5F, -3.0F,
                fireResistant ? props.rarity(Rarity.EPIC).fireResistant() : props.rarity(Rarity.EPIC))),
            ITEMS.registerItem(prefix + "_pickaxe", GearItem::new,
                props -> fireResistant ? props.pickaxe(material, 1.0F, -2.8F).rarity(Rarity.EPIC).fireResistant()
                                       : props.pickaxe(material, 1.0F, -2.8F).rarity(Rarity.EPIC))
        };
    }
    // INF-005: never build an ItemStack during RegisterEvent — vanilla
    // components are not bound yet ("Components not bound yet" crash).
    // Mirror vanilla shield registration instead: equippableUnswappable
    // sets EQUIPPABLE, and BLOCKS_ATTACKS is a delayed component built
    // with the HolderLookup once registries/tags exist (exact vanilla
    // shield values: 0.25s delay, 90-degree full block, item damage
    // threshold 3 / base 1 / factor 1, bypassed-by-shield tag).
    private static Item.Properties shieldProps(Item.Properties props, int durability) {
        return props.stacksTo(1).durability(durability).rarity(Rarity.EPIC)
            .equippableUnswappable(EquipmentSlot.OFFHAND)
            .delayedComponent(DataComponents.BLOCKS_ATTACKS, lookup -> new BlocksAttacks(
                    0.25F, 1.0F,
                    java.util.List.of(new BlocksAttacks.DamageReduction(
                            90.0F, java.util.Optional.empty(), 0.0F, 1.0F)),
                    new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                    java.util.Optional.of(lookup.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                    java.util.Optional.of(SoundEvents.SHIELD_BLOCK),
                    java.util.Optional.of(SoundEvents.SHIELD_BREAK)))
            .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK);
    }
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem> INFINITY_SHIELD =
        ITEMS.registerItem("infinity_shield", GearItem::new, props -> shieldProps(props,1500));
    public static final net.neoforged.neoforge.registries.DeferredItem<GearItem> INFINDIA_SHIELD =
        ITEMS.registerItem("infindia_shield", GearItem::new, props -> shieldProps(props,2500));
    public static java.util.List<Item> ownGear() {
        java.util.List<Item> out=new ArrayList<>();
        for (var a : java.util.List.of(INFINPAIN,INFINRON,INFIN_GOLD,INFINDIA,INFINRITE))
            for (var d : a) out.add(d.get());
        for (var a : java.util.List.of(INFINPAIN_TOOLS,INFINRON_TOOLS,INFIN_GOLD_TOOLS,INFINDIA_TOOLS,INFINRITE_TOOLS))
            for (var d : a) out.add(d.get());
        out.add(INFINITY_SHIELD.get()); out.add(INFINDIA_SHIELD.get()); return out;
    }

    public InfinityKit(IEventBus modEventBus, ModContainer modContainer) {
        ATTACHMENTS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        ITEMS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(InfinityKit::onBuildCreativeTab);
        modEventBus.addListener(QuestInstallerHook::onCommonSetup);

        modContainer.registerConfig(ModConfig.Type.COMMON, InfinityKitConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, InfinityKit::onPlayerDrops);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onItemCrafted);

        LOGGER.info("Infinity Kit loading: the kit you start with, and the kit you end with.");
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().identifier().getPath().equals("food_and_drinks")) {
            event.accept(INFINITE_COOKIE.get());
        }
        if (event.getTabKey().identifier().getPath().equals("tools_and_utilities")) {
            event.accept(REPAIR_TOOLBOX.get());
            for (var a : java.util.List.of(INFINPAIN_TOOLS,INFINRON_TOOLS,INFIN_GOLD_TOOLS,INFINDIA_TOOLS,INFINRITE_TOOLS))
                for (var d : a) event.accept(d.get());
        }
        if (event.getTabKey().identifier().getPath().equals("combat")) {
            for (Item item : ownGear()) event.accept(item);
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        restorePendingSoulboundItems(player);
        // 0.3.3 durability ladder applies to existing kit gear too.
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (isSoulbound(s)) KitTiers.stampDurability(s);
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack s = player.getItemBySlot(slot);
            if (isSoulbound(s)) KitTiers.stampDurability(s);
        }

        if (!Boolean.TRUE.equals(((IAttachmentHolder) player).getData(KIT_GIVEN.get()))) {
            giveKit(player);
            ((IAttachmentHolder) player).setData(KIT_GIVEN.get(), true);
            ((IAttachmentHolder) player).setData(COOKIE_GIVEN.get(), true);
            player.sendSystemMessage(Component.translatable("infinitykit.kit.received"));
            LOGGER.info("Gave the Infinity Kit to {} on first login.", player.getGameProfile().name());
        } else if (!Boolean.TRUE.equals(((IAttachmentHolder) player).getData(COOKIE_GIVEN.get()))) {
            // Existing kit owners (from 0.1.0) get the cookie once, on next login.
            give(player, makeCookie());
            ((IAttachmentHolder) player).setData(COOKIE_GIVEN.get(), true);
            player.sendSystemMessage(Component.translatable("infinitykit.cookie.received"));
            LOGGER.info("Gave the infinite cookie to {} (existing kit owner).", player.getGameProfile().name());
        }
    }

    private static void onPlayerDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        List<ItemStack> pending = new ArrayList<>(((IAttachmentHolder) player).getData(PENDING_SOULBOUND_ITEMS.get()));
        boolean changed = false;

        Iterator<ItemEntity> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemEntity drop = iterator.next();
            ItemStack stack = drop.getItem();
            if (isSoulbound(stack)) {
                pending.add(stack.copy());
                iterator.remove();
                changed = true;
            }
        }

        if (changed) {
            ((IAttachmentHolder) player).setData(PENDING_SOULBOUND_ITEMS.get(), pending);
            LOGGER.debug("Kept {} soulbound Infinity Kit item stack(s) for {} through death.",
                    pending.size(), player.getGameProfile().name());
        }
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            restorePendingSoulboundItems(player);
        }
    }

    public static int upgradeCostPublic() { return upgradeCost(); }

    public static boolean craftingGridRepairs() {
        try { return InfinityKitConfig.CRAFTING_GRID_REPAIRS.get(); }
        catch (RuntimeException e) { return true; }
    }

    public static boolean smithingUpgrades() {
        try { return InfinityKitConfig.SMITHING_UPGRADES.get(); }
        catch (RuntimeException e) { return true; }
    }

    static int upgradeCost() {
        try { return Math.max(1, InfinityKitConfig.UPGRADE_COST.get()); }
        catch (RuntimeException e) { return 2; }
    }

    static void markSoulbound(ItemStack stack) {
        stack.set(SOULBOUND.get(), true);
    }

    static void markTier(ItemStack stack, String tier, boolean grantsLava) {
        stack.set(SOULBOUND.get(), true);
        stack.set(KIT_TIER.get(), tier);
        if (grantsLava || Boolean.TRUE.equals(stack.get(LAVA_UNLOCKED.get()))) {
            stack.set(LAVA_UNLOCKED.get(), true);
        }
    }

    static boolean lavaUnlocked(ItemStack stack) {
        String n = stack.getItem().toString();
        if (n.contains("infin_gold") || n.contains("infindia") || n.contains("infinrite")) return true;
        return Boolean.TRUE.equals(stack.getOrDefault(LAVA_UNLOCKED.get(), false))
                || "gold".equals(stack.get(KIT_TIER.get()))
                || "diamond".equals(stack.get(KIT_TIER.get()))
                || "netherite".equals(stack.get(KIT_TIER.get()));
    }

    /** Golden, diamond or netherite armour piece (any slot). */
    static boolean isGoldOrBetterArmour(ItemStack stack) {
        Item i = stack.getItem();
        return i == Items.GOLDEN_HELMET || i == Items.GOLDEN_CHESTPLATE
                || i == Items.GOLDEN_LEGGINGS || i == Items.GOLDEN_BOOTS
                || i == Items.DIAMOND_HELMET || i == Items.DIAMOND_CHESTPLATE
                || i == Items.DIAMOND_LEGGINGS || i == Items.DIAMOND_BOOTS
                || i == Items.NETHERITE_HELMET || i == Items.NETHERITE_CHESTPLATE
                || i == Items.NETHERITE_LEGGINGS || i == Items.NETHERITE_BOOTS;
    }

    /** Full armour set that has passed through gold keeps lava immunity.
     * 0.3.2: a full golden-or-better set counts even if spawned with
     * /give (no soulbound/tier components) — in 0.3.1 spawned gold
     * armour failed this check, so lava immunity appeared broken. */
    static boolean fullLavaSet(net.minecraft.world.entity.player.Player player) {
        try {
            if (!InfinityKitConfig.GOLD_LAVA_IMMUNITY.get()) return false;
        } catch (RuntimeException ignored) { }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack piece = player.getItemBySlot(slot);
            if (piece.isEmpty() || !lavaUnlocked(piece)) return false;
            if (!isSoulbound(piece) && !isGoldOrBetterArmour(piece)) return false;
        }
        return true;
    }

    /** 0.3.3 dupe fix: crafting repair/upgrade cost can be 2, but
     * vanilla ResultSlot only shrinks each grid slot by 1 and merges
     * same-item remainders back (returning leftovers duped: 8
     * diamonds in, 13 out). Remainders now return material EMPTY;
     * here, before vanilla consumption, shrink the extra cost-1
     * from material stacks. Result item tells repair (same item)
     * from upgrade (next tier item). Fires per take, shift-click
     * safe. Toolbox remainder returns it, never consumed. */
    private static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;
        var grid = event.getInventory();
        ItemStack result = event.getCrafting();
        if (result.isEmpty()) return;
        ItemStack kit = null;
        boolean toolbox = false;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack s = grid.getItem(i);
            if (s.is(REPAIR_TOOLBOX.get())) toolbox = true;
            else if (!s.isEmpty() && KitTiers.hasRepairMaterial(s)
                    && (toolbox || isSoulbound(s) || KitTiers.stepFor(s) != null)) {
                if (kit == null) kit = s;
            }
        }
        if (kit == null) return;
        KitTiers.Step step = KitTiers.stepFor(kit);
        boolean upgrade = step != null && result.is(step.to());
        int cost;
        java.util.function.Predicate<ItemStack> isMaterial;
        if (upgrade) {
            cost = upgradeCost();
            isMaterial = s -> s.is(step.material());
        } else if (result.is(kit.getItem()) && kit.getDamageValue() > 0) {
            cost = KitTiers.repairCost(kit);
            ItemStack k = kit;
            isMaterial = s -> KitTiers.isRepairMaterial(k, s);
        } else {
            return;
        }
        // 0.3.5a: toolbox kept via recipe remainder COPY, not grow.
        // Grow duped it (stack of 2) when this event fired without
        // a matching vanilla shrink on shift-click.
        int extra = cost - 1;
        for (int i = 0; i < grid.getContainerSize() && extra > 0; i++) {
            ItemStack s = grid.getItem(i);
            if (s.isEmpty() || s == kit || s.is(REPAIR_TOOLBOX.get()) || !isMaterial.test(s)) continue;
            int take = Math.min(extra, s.getCount());
            s.shrink(take);
            extra -= take;
            grid.setItem(i, s);
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var source = event.getSource();
        boolean lavaOrFire = source.is(DamageTypes.LAVA) || source.is(DamageTypeTags.IS_FIRE);
        if (lavaOrFire && fullLavaSet(player)) {
            event.setCanceled(true);
            player.clearFire();
            player.setRemainingFireTicks(-20);
        }
    }

    /** Chainmail-or-better soulbound kit boots walk on powdered
     * snow (0.3.4). Used by PowderSnowBlockMixin. */
    public static boolean snowBoots(ItemStack stack) {
        try {
            if (!InfinityKitConfig.POWDERED_SNOW_BOOTS.get()) return false;
        } catch (RuntimeException ignored) { }
        Item i = stack.getItem();
        if (!isSoulbound(stack) && !i.toString().contains("infinitykit:")) return false;
        if (i.toString().contains("infinitykit:")) return true;
        return i == Items.CHAINMAIL_BOOTS || i == Items.IRON_BOOTS
                || i == Items.GOLDEN_BOOTS || i == Items.DIAMOND_BOOTS
                || i == Items.NETHERITE_BOOTS;
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (fullLavaSet(player)) { // FIX-1: clear every tick, visual+ticks
            // No burning visual while lava-immune (0.3.3).
            player.clearFire();
            player.setRemainingFireTicks(-20);
        }
        // Sprint cookie (0.3.6): main-hand cookie + sprinting =
        // Speed II effect, refreshed every tick so it stays at
        // 5 seconds while held, fades after switching away,
        // no cooldown switching back. Config plain in [cookie].
        boolean want = false;
        int level = 2, seconds = 5;
        try {
            want = InfinityKitConfig.COOKIE_SPRINT.get();
            level = InfinityKitConfig.COOKIE_SPRINT_LEVEL.get();
            seconds = InfinityKitConfig.COOKIE_SPRINT_SECONDS.get();
        } catch (RuntimeException ignored) { }
        if (want && player.isSprinting()
                && player.getMainHandItem().is(INFINITE_COOKIE.get())) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.SPEED,
                    seconds * 20, Math.max(0, level - 1), false, false, true));
        }
        // /fly expiry (0.3.7): warn at 1 minute, then flight off
        // plus Levitation fade for a soft landing.
        long flyUntil = ((IAttachmentHolder) player).getData(FLY_UNTIL.get());
        if (flyUntil > 0L && !player.isCreative() && !player.isSpectator()) {
            long now = player.level().getGameTime();
            long left = flyUntil - now;
            if (left <= 0L) {
                ((IAttachmentHolder) player).setData(FLY_UNTIL.get(), 0L);
                FLY_WARNED.remove(player.getUUID());
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                int fade = 30;
                String fadeEffect = "slow_falling";
                try {
                    fade = InfinityKitConfig.FLY_FADE_SECONDS.get();
                    fadeEffect = InfinityKitConfig.FLY_FADE_EFFECT.get();
                } catch (RuntimeException ignored) { }
                if (fade > 0) {
                    // 0.3.7a (Dark): Slow Falling fade, config
                    // choice levitation / slow_falling.
                    var effect = "levitation".equalsIgnoreCase(fadeEffect)
                            ? net.minecraft.world.effect.MobEffects.LEVITATION
                            : net.minecraft.world.effect.MobEffects.SLOW_FALLING;
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            effect, fade * 20, 0, false, false, true));
                }
                player.sendSystemMessage(Component.translatable("infinitykit.fly.ended", fadeName()));
            } else {
                if (left % 20L == 0L) player.sendSystemMessage(Component.translatable(
                    "infinitykit.fly.status", left/1200L, (left/20L)%60L), true);
                if (left <= 20L * 60L && FLY_WARNED.add(player.getUUID())) {
                player.sendSystemMessage(Component.translatable("infinitykit.fly.warning"));
                }
            }
        }
    }

    private static String fadeName(){ try{return "levitation".equalsIgnoreCase(InfinityKitConfig.FLY_FADE_EFFECT.get())?"Levitation":"Slow Falling";}catch(RuntimeException e){return "Slow Falling";} }
    private static int runFlyMode(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> ctx, String mode)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        long activeUntil = ((IAttachmentHolder) player).getData(FLY_UNTIL.get());
        boolean active = activeUntil > player.level().getGameTime();
        if ("status".equals(mode)) {
            if (active) { long left=activeUntil-player.level().getGameTime();
                ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.fly.status", left/1200L,(left/20L)%60L), false);
            } else ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.fly.off_status"), false);
            return 1;
        }
        if ("off".equals(mode) || ("toggle".equals(mode) && active)) {
            ((IAttachmentHolder) player).setData(FLY_UNTIL.get(), 0L); FLY_WARNED.remove(player.getUUID());
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly=false; player.getAbilities().flying=false; player.onUpdateAbilities();
                int fade=30; try{fade=InfinityKitConfig.FLY_FADE_SECONDS.get();}catch(RuntimeException ignored){}
                if (fade>0) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    "Levitation".equals(fadeName())?net.minecraft.world.effect.MobEffects.LEVITATION:net.minecraft.world.effect.MobEffects.SLOW_FALLING,
                    fade*20,0,false,false,true));
            }
            ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.fly.ended", fadeName()), false);
            return 1;
        }
        boolean enabled = true;
        int minutes = 20;
        try {
            enabled = InfinityKitConfig.FLY_ENABLED.get();
            minutes = InfinityKitConfig.FLY_MINUTES.get();
        } catch (RuntimeException ignored) { }
        if (!enabled) {
            ctx.getSource().sendFailure(Component.translatable("infinitykit.fly.disabled"));
            return 0;
        }
        if (player.isCreative() || player.isSpectator()) {
            ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.fly.already"), false);
            return 1;
        }
        long until = player.level().getGameTime() + minutes * 60L * 20L;
        ((IAttachmentHolder) player).setData(FLY_UNTIL.get(), until);
        FLY_WARNED.remove(player.getUUID());
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        int mins = minutes;
        ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.fly.on", mins, fadeName()), false);
        return 1;
    }

    private static int runGive(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> ctx,
                               ServerPlayer target, String tier) {
        giveTierKit(target, tier);
        ((IAttachmentHolder) target).setData(KIT_GIVEN.get(), true);
        ((IAttachmentHolder) target).setData(COOKIE_GIVEN.get(), true);
        ctx.getSource().sendSuccess(() -> Component.translatable(
                "infinitykit.command.given_to", target.getGameProfile().name()), true);
        return 1;
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        var give = Commands.literal("give")
                .executes(ctx -> runGive(ctx, ctx.getSource().getPlayerOrException(), "starter"))
                .then(Commands.argument("player", EntityArgument.player())
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> runGive(ctx, EntityArgument.getPlayer(ctx, "player"), "starter")));
        // Tier kits: /infinitykit give basic|chain|iron|gold|diamond|netherite [player] (also /ik).
        for (String tier : new String[]{"basic", "chain", "iron", "gold", "diamond", "netherite"}) {
            give.then(Commands.literal(tier)
                    .executes(ctx -> runGive(ctx, ctx.getSource().getPlayerOrException(), tier))
                    .then(Commands.argument("player", EntityArgument.player())
                            .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                            .executes(ctx -> runGive(ctx, EntityArgument.getPlayer(ctx, "player"), tier))));
        }
        event.getDispatcher().register(Commands.literal("infinitykit").then(give)
                .then(Commands.literal("fly").executes(ctx -> runFlyMode(ctx,"toggle"))
                .then(Commands.literal("on").executes(ctx -> runFlyMode(ctx,"on")))
                .then(Commands.literal("off").executes(ctx -> runFlyMode(ctx,"off")))
                .then(Commands.literal("status").executes(ctx -> runFlyMode(ctx,"status")))));
        event.getDispatcher().register(Commands.literal("ik").then(give));
        event.getDispatcher().register(Commands.literal("fly").executes(ctx -> runFlyMode(ctx,"toggle"))
                .then(Commands.literal("on").executes(ctx -> runFlyMode(ctx,"on")))
                .then(Commands.literal("off").executes(ctx -> runFlyMode(ctx,"off")))
                .then(Commands.literal("status").executes(ctx -> runFlyMode(ctx,"status"))));
    }

    private static void giveKit(ServerPlayer player) {
        giveTierKit(player, "starter");
    }

    /** Starter kit, or a full gold/diamond/netherite kit for testing.
     * Tier kits are marked with their tier and lava-unlocked: gold
     * grants lava immunity, diamond/netherite count as passed
     * through gold (immunity kept, per design). */
    private static void giveTierKit(ServerPlayer player, String tier) {
        // 0.3.7a (Dark): basic kit is just cookie, torches,
        // lanterns and toolbox. Chain is the full starter kit.
        if ("basic".equals(tier)) {
            give(player, makeCookie());
            give(player, new ItemStack(REPAIR_TOOLBOX.get()));
            int torches = 16, lanterns = 2;
            try {
                torches = InfinityKitConfig.STARTER_TORCHES.get();
                lanterns = InfinityKitConfig.STARTER_LANTERNS.get();
            } catch (RuntimeException ignored) { }
            if (torches > 0) give(player, new ItemStack(Items.TORCH, torches));
            if (lanterns > 0) give(player, new ItemStack(Items.LANTERN, lanterns));
            return;
        }
        Item[] armour;
        Item[] tools;
        switch (tier) {
            case "iron" -> {
                armour = java.util.Arrays.stream(INFINRON).map(d->(Item)d.get()).toArray(Item[]::new);
                tools = java.util.Arrays.stream(INFINRON_TOOLS).map(d->(Item)d.get()).toArray(Item[]::new);
            }
            case "gold" -> {
                armour = java.util.Arrays.stream(INFIN_GOLD).map(d->(Item)d.get()).toArray(Item[]::new);
                tools = java.util.Arrays.stream(INFIN_GOLD_TOOLS).map(d->(Item)d.get()).toArray(Item[]::new);
            }
            case "diamond" -> {
                armour = java.util.Arrays.stream(INFINDIA).map(d->(Item)d.get()).toArray(Item[]::new);
                tools = java.util.Arrays.stream(INFINDIA_TOOLS).map(d->(Item)d.get()).toArray(Item[]::new);
            }
            case "netherite" -> {
                armour = java.util.Arrays.stream(INFINRITE).map(d->(Item)d.get()).toArray(Item[]::new);
                tools = java.util.Arrays.stream(INFINRITE_TOOLS).map(d->(Item)d.get()).toArray(Item[]::new);
            }
            default -> {
                armour = java.util.Arrays.stream(INFINPAIN).map(d->(Item)d.get()).toArray(Item[]::new);
                tools = new Item[]{INFINRON_TOOLS[0].get(), INFINPAIN_TOOLS[1].get(), INFINPAIN_TOOLS[2].get(), INFINPAIN_TOOLS[3].get()};
            }
        }
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            equipOrGive(player, slots[i], makeTierItem(player, armour[i], tier));
        }
        equipOrGive(player, EquipmentSlot.OFFHAND, makeKitItem(player, "diamond".equals(tier)||"netherite".equals(tier)?INFINDIA_SHIELD.get():INFINITY_SHIELD.get()));
        for (Item tool : tools) {
            give(player, makeTierItem(player, tool, tier));
        }
        give(player, makeCookie());

        // 0.3.7 (Dark): starter kit gets torches + lanterns,
        // plain stacks (not soulbound), counts in config.
        if ("starter".equals(tier) || "basic".equals(tier) || "chain".equals(tier)) {
            int torches = 16, lanterns = 2;
            try {
                torches = InfinityKitConfig.STARTER_TORCHES.get();
                lanterns = InfinityKitConfig.STARTER_LANTERNS.get();
            } catch (RuntimeException ignored) { }
            if (torches > 0) give(player, new ItemStack(Items.TORCH, torches));
            if (lanterns > 0) give(player, new ItemStack(Items.LANTERN, lanterns));
            // Config extra_items: "itemId|count" each, plain stacks.
            try {
                for (String raw : InfinityKitConfig.EXTRA_ITEMS.get()) {
                    String[] p = raw.split("\\|");
                    if (p.length != 2) { LOGGER.warn("Skipping bad extra_items entry: {}", raw); continue; }
                    Identifier id = Identifier.tryParse(p[0].trim());
                    int count;
                    try { count = Math.max(1, Math.min(64, Integer.parseInt(p[1].trim()))); }
                    catch (NumberFormatException e) { LOGGER.warn("Skipping extra_items entry with bad count: {}", raw); continue; }
                    var item = id == null ? java.util.Optional.<Item>empty()
                            : BuiltInRegistries.ITEM.getOptional(id);
                    if (item.isEmpty()) { LOGGER.info("Skipping extra item {} because it is not present.", raw); continue; }
                    give(player, new ItemStack(item.get(), count));
                }
            } catch (RuntimeException ignored) { }
        }

        for (String rawId : InfinityKitConfig.OPTIONAL_ITEMS.get()) {
            Identifier id = Identifier.tryParse(rawId);
            if (id == null) {
                LOGGER.warn("Skipping invalid optional Infinity Kit item ID: {}", rawId);
                continue;
            }

            var item = BuiltInRegistries.ITEM.getOptional(id);
            if (item.isEmpty()) {
                LOGGER.info("Skipping optional Infinity Kit item {} because it is not present.", id);
                continue;
            }

            give(player, makeKitItem(player, item.get()));
        }
    }

    private static ItemStack makeKitItem(ServerPlayer player, Item item) {
        ItemStack stack = new ItemStack(item);
        stack.set(SOULBOUND.get(), true);
        KitTiers.stampDurability(stack);

        var mending = player.level()
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.MENDING);
        stack.enchant(mending, 1);

        return stack;
    }

    private static ItemStack makeTierItem(ServerPlayer player, Item item, String tier) {
        ItemStack stack = makeKitItem(player, item);
        if (!"starter".equals(tier) && !"basic".equals(tier) && !"chain".equals(tier)) {
            // gold grants lava; diamond/netherite passed through gold.
            // chain/iron/basic get no lava immunity.
            boolean lava = "gold".equals(tier) || "diamond".equals(tier) || "netherite".equals(tier);
            markTier(stack, tier, lava);
        }
        return stack;
    }

    private static ItemStack makeCookie() {
        ItemStack stack = new ItemStack(INFINITE_COOKIE.get());
        stack.set(SOULBOUND.get(), true);
        stack.set(COOKIE_STATE.get(), new CookieState(cookieMaxUses(), 0L));
        syncCookieModel(stack);
        return stack;
    }

    static int cookieMaxUses() {
        try {
            return InfinityKitConfig.COOKIE_USES.get();
        } catch (RuntimeException e) {
            return 8;
        }
    }

    private static long cookieRechargeTicks() {
        try {
            return InfinityKitConfig.COOKIE_RECHARGE_SECONDS.get() * 20L;
        } catch (RuntimeException e) {
            return 60L * 20L;
        }
    }

    static int cookieUses(ItemStack stack) {
        CookieState state = stack.get(COOKIE_STATE.get());
        return state == null ? cookieMaxUses() : Math.max(0, Math.min(state.uses(), cookieMaxUses()));
    }

    /** Spend one use after a bite; starts the recharge clock if it was full. */
    static void spendCookieUse(ItemStack stack, long gameTime) {
        int max = cookieMaxUses();
        CookieState state = stack.get(COOKIE_STATE.get());
        int uses = state == null ? max : Math.max(0, Math.min(state.uses(), max));
        long next = state == null ? 0L : state.nextRechargeTick();
        if (uses >= max || next <= 0L) {
            next = gameTime + cookieRechargeTicks();
        }
        stack.set(COOKIE_STATE.get(), new CookieState(Math.max(0, uses - 1), next));
        syncCookieModel(stack);
    }

    /** Give back any uses whose recharge time has passed. */
    static void applyCookieRecharge(ItemStack stack, long gameTime) {
        CookieState state = stack.get(COOKIE_STATE.get());
        if (state == null) {
            syncCookieModel(stack);
            return;
        }
        int max = cookieMaxUses();
        int uses = Math.max(0, Math.min(state.uses(), max));
        long next = state.nextRechargeTick();
        if (uses >= max || next <= 0L || gameTime < next) {
            syncCookieModel(stack);
            return;
        }
        long interval = Math.max(1L, cookieRechargeTicks());
        long regained = 1L + (gameTime - next) / interval;
        uses = (int) Math.min(max, uses + regained);
        next = uses >= max ? 0L : next + regained * interval;
        stack.set(COOKIE_STATE.get(), new CookieState(uses, next));
        syncCookieModel(stack);
    }

    /** Cracked texture exactly at 0 uses; full texture otherwise/recharged. */
    static void syncCookieModel(ItemStack stack) {
        boolean cracked = cookieUses(stack) <= 0;
        CustomModelData want = new CustomModelData(List.of(), List.of(cracked), List.of(), List.of());
        if (!want.equals(stack.get(DataComponents.CUSTOM_MODEL_DATA))) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, want);
        }
    }

    static boolean isSoulbound(ItemStack stack) {
        return !stack.isEmpty() && Boolean.TRUE.equals(stack.getOrDefault(SOULBOUND.get(), false));
    }

    private static void restorePendingSoulboundItems(ServerPlayer player) {
        List<ItemStack> pending = ((IAttachmentHolder) player).getData(PENDING_SOULBOUND_ITEMS.get());
        if (pending.isEmpty()) {
            return;
        }

        List<ItemStack> toRestore = new ArrayList<>(pending);
        ((IAttachmentHolder) player).setData(PENDING_SOULBOUND_ITEMS.get(), new ArrayList<>());

        for (ItemStack stack : toRestore) {
            if (!stack.isEmpty()) {
                restore(player, stack);
            }
        }
    }

    private static void restore(ServerPlayer player, ItemStack stack) {
        if (stack.is(Items.SHIELD) || stack.is(INFINITY_SHIELD.get()) || stack.is(INFINDIA_SHIELD.get())) {
            equipOrGive(player, EquipmentSlot.OFFHAND, stack);
            return;
        }

        var equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        EquipmentSlot slot = equippable == null ? null : equippable.slot();
        if (slot != null && slot.isArmor()) {
            equipOrGive(player, slot, stack);
            return;
        }

        give(player, stack);
    }

    private static void equipOrGive(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, stack);
        } else {
            give(player, stack);
        }
    }

    private static void give(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }
}
