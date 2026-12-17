package uk.infinitesummergaming.infinitykit;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * A cookie that is never fully eaten. It holds a small number of uses
 * (8 by default); eating spends one use instead of the item, and uses
 * slowly come back over time while it sits in a player's inventory.
 * Food value matches bread, so a bite gives useful hunger and saturation.
 */
public final class InfiniteCookieItem extends Item {
    public InfiniteCookieItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        InfinityKit.applyCookieRecharge(stack, level.getGameTime());
        if (InfinityKit.cookieUses(stack) <= 0) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("item.infinitykit.infinite_cookie.empty"));
            }
            return InteractionResult.FAIL;
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity.hasInfiniteMaterials()) {
            // Creative: vanilla does not consume the item; leave uses alone.
            return super.finishUsingItem(stack, level, entity);
        }
        // Consumable.onConsume shrinks the stack by one. Keep a one-cookie
        // copy so the cookie itself survives the bite without ever creating
        // an illegal stack of two; only a use is spent.
        ItemStack surviving = stack.copy();
        surviving.setCount(1);
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (result.isEmpty()) {
            result = surviving;
        } else {
            result.setCount(1);
        }
        InfinityKit.spendCookieUse(result, level.getGameTime());
        updateModel(result);
        return result;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        // Once a second is plenty for a once-a-minute recharge.
        if (level.getGameTime() % 20L == 0L) {
            InfinityKit.applyCookieRecharge(stack, level.getGameTime());
            updateModel(stack);
        }
    }

    private static void updateModel(ItemStack stack) {
        stack.set(DataComponents.ITEM_MODEL,
            ResourceLocation.fromNamespaceAndPath("infinitykit",
                InfinityKit.cookieUses(stack) <= 0 ? "infinite_cookie_cracked" : "infinite_cookie"));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return InfinityKit.cookieUses(stack) < InfinityKit.cookieMaxUses();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int max = InfinityKit.cookieMaxUses();
        return Math.max(0, Math.min(13, Math.round(13.0F * InfinityKit.cookieUses(stack) / max)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return InfinityKit.cookieUses(stack) <= 0 ? 0xFF5555 : 0xE0AA3E;
    }

    @Override
    @Deprecated
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        int uses = InfinityKit.cookieUses(stack);
        int max = InfinityKit.cookieMaxUses();
        builder.accept(Component.translatable("item.infinitykit.infinite_cookie.uses", uses, max)
                .withStyle(ChatFormatting.GOLD));
        builder.accept(Component.translatable(uses > 0
                        ? "item.infinitykit.infinite_cookie.refills"
                        : "item.infinitykit.infinite_cookie.waiting")
                .withStyle(ChatFormatting.GRAY));
    }
}
