package uk.infinitesummergaming.infinitykit.items;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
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
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class InfiniteCookieItem extends Item {
   public InfiniteCookieItem(Properties var1) {
      super(var1);
   }

   public InteractionResult use(Level var1, Player var2, InteractionHand var3) {
      ItemStack var4 = var2.getItemInHand(var3);
      InfinityKit.applyCookieRecharge(var4, var1.getGameTime());
      if (InfinityKit.cookieUses(var4) <= 0) {
         if (!var1.isClientSide()) {
            var2.sendOverlayMessage(Component.translatable("item.infinitykit.infinite_cookie.empty"));
         }

         return InteractionResult.FAIL;
      } else {
         return super.use(var1, var2, var3);
      }
   }

   public ItemStack finishUsingItem(ItemStack var1, Level var2, LivingEntity var3) {
      if (var3.hasInfiniteMaterials()) {
         return super.finishUsingItem(var1, var2, var3);
      }

      ItemStack var4 = var1.copy();
      var4.setCount(1);
      ItemStack var5 = super.finishUsingItem(var1, var2, var3);
      if (var5.isEmpty()) {
         var5 = var4;
      } else {
         var5.setCount(1);
      }

      InfinityKit.spendCookieUse(var5, var2.getGameTime());
      return var5;
   }

   public void inventoryTick(ItemStack var1, ServerLevel var2, Entity var3, @Nullable EquipmentSlot var4) {
      if (var2.getGameTime() % 20L == 0L) {
         InfinityKit.applyCookieRecharge(var1, var2.getGameTime());
      }
   }

   public boolean isBarVisible(ItemStack var1) {
      return InfinityKit.cookieUses(var1) < InfinityKit.cookieMaxUses();
   }

   public int getBarWidth(ItemStack var1) {
      int var2 = InfinityKit.cookieMaxUses();
      return Math.max(0, Math.min(13, Math.round(13.0F * InfinityKit.cookieUses(var1) / var2)));
   }

   public int getBarColor(ItemStack var1) {
      return InfinityKit.cookieUses(var1) <= 0 ? 16733525 : 14723646;
   }

   @Deprecated
   public void appendHoverText(ItemStack var1, TooltipContext var2, TooltipDisplay var3, Consumer<Component> var4, TooltipFlag var5) {
      int var6 = InfinityKit.cookieUses(var1);
      int var7 = InfinityKit.cookieMaxUses();
      var4.accept(Component.translatable("item.infinitykit.infinite_cookie.uses", new Object[]{var6, var7}).withStyle(ChatFormatting.GOLD));
      var4.accept(
         Component.translatable(var6 > 0 ? "item.infinitykit.infinite_cookie.refills" : "item.infinitykit.infinite_cookie.waiting")
            .withStyle(ChatFormatting.GRAY)
      );
   }
}
