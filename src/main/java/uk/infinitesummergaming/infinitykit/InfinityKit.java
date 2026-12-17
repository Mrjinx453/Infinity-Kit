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
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantments;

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
    static final Supplier<net.minecraft.world.item.crafting.RecipeSerializer<KitUpgradeRecipe.Smithing>> KIT_SMITHING = RECIPE_SERIALIZERS.register("kit_smithing_upgrade", () -> KitUpgradeRecipe.Smithing.SERIALIZER);
    static final net.neoforged.neoforge.registries.DeferredItem<ToolboxItem> REPAIR_TOOLBOX =
            ITEMS.registerItem("repair_toolbox", ToolboxItem::new, properties -> properties.stacksTo(1));

    static final net.neoforged.neoforge.registries.DeferredItem<InfiniteCookieItem> INFINITE_COOKIE =
            ITEMS.registerItem("infinite_cookie", InfiniteCookieItem::new,
                    properties -> properties.stacksTo(1).food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).alwaysEdible().build()));

    public InfinityKit(IEventBus modEventBus, ModContainer modContainer) {
        ATTACHMENTS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        ITEMS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(InfinityKit::onBuildCreativeTab);

        modContainer.registerConfig(ModConfig.Type.COMMON, InfinityKitConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, InfinityKit::onPlayerDrops);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(InfinityKit::onPlayerTick);

        LOGGER.info("Infinity Kit loading: the kit you start with, and the kit you end with.");
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().identifier().getPath().equals("food_and_drinks")) {
            event.accept(INFINITE_COOKIE.get());
        }
        if (event.getTabKey().identifier().getPath().equals("tools_and_utilities")) {
            event.accept(REPAIR_TOOLBOX.get());
        }
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        restorePendingSoulboundItems(player);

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

    static int upgradeCost() {
        try { return Math.max(1, InfinityKitConfig.UPGRADE_COST.get()); }
        catch (RuntimeException e) { return 2; }
    }

    static void markTier(ItemStack stack, String tier, boolean grantsLava) {
        stack.set(SOULBOUND.get(), true);
        stack.set(KIT_TIER.get(), tier);
        if (grantsLava || Boolean.TRUE.equals(stack.get(LAVA_UNLOCKED.get()))) {
            stack.set(LAVA_UNLOCKED.get(), true);
        }
    }

    static boolean lavaUnlocked(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(LAVA_UNLOCKED.get()))
                || "gold".equals(stack.get(KIT_TIER.get()))
                || "diamond".equals(stack.get(KIT_TIER.get()))
                || "netherite".equals(stack.get(KIT_TIER.get()));
    }

    /** Full armour set that has passed through gold keeps lava immunity. */
    static boolean fullLavaSet(net.minecraft.world.entity.player.Player player) {
        try {
            if (!InfinityKitConfig.GOLD_LAVA_IMMUNITY.get()) return false;
        } catch (RuntimeException ignored) { }
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack piece = player.getItemBySlot(slot);
            if (!isSoulbound(piece) || !lavaUnlocked(piece)) return false;
        }
        return true;
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var source = event.getSource();
        boolean lavaOrFire = source.is(DamageTypes.LAVA) || source.is(DamageTypeTags.IS_FIRE);
        if (lavaOrFire && fullLavaSet(player)) {
            event.setCanceled(true);
            player.setRemainingFireTicks(0);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && fullLavaSet(player)
                && player.getRemainingFireTicks() > 0) {
            player.setRemainingFireTicks(0);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        var give = Commands.literal("give")
                .executes(ctx -> {
                    ServerPlayer target = ctx.getSource().getPlayerOrException();
                    giveKit(target);
                    ((IAttachmentHolder) target).setData(KIT_GIVEN.get(), true);
                    ((IAttachmentHolder) target).setData(COOKIE_GIVEN.get(), true);
                    ctx.getSource().sendSuccess(() -> Component.translatable("infinitykit.command.given"), true);
                    return 1;
                })
                .then(Commands.argument("player", EntityArgument.player())
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                            giveKit(target);
                            ((IAttachmentHolder) target).setData(KIT_GIVEN.get(), true);
                            ((IAttachmentHolder) target).setData(COOKIE_GIVEN.get(), true);
                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                    "infinitykit.command.given_to", target.getGameProfile().name()), true);
                            return 1;
                        }));
        event.getDispatcher().register(Commands.literal("infinitykit").then(give));
        event.getDispatcher().register(Commands.literal("ik").then(give));
    }

    private static void giveKit(ServerPlayer player) {
        equipOrGive(player, EquipmentSlot.HEAD, makeKitItem(player, Items.CHAINMAIL_HELMET));
        equipOrGive(player, EquipmentSlot.CHEST, makeKitItem(player, Items.CHAINMAIL_CHESTPLATE));
        equipOrGive(player, EquipmentSlot.LEGS, makeKitItem(player, Items.CHAINMAIL_LEGGINGS));
        equipOrGive(player, EquipmentSlot.FEET, makeKitItem(player, Items.CHAINMAIL_BOOTS));
        equipOrGive(player, EquipmentSlot.OFFHAND, makeKitItem(player, Items.SHIELD));

        give(player, makeKitItem(player, Items.IRON_SWORD));
        give(player, makeKitItem(player, Items.STONE_AXE));
        give(player, makeKitItem(player, Items.STONE_SHOVEL));
        give(player, makeKitItem(player, Items.STONE_PICKAXE));
        give(player, makeCookie());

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

        var mending = player.level()
                .registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.MENDING);
        stack.enchant(mending, 1);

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
        if (stack.is(Items.SHIELD)) {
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
