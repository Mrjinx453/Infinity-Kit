package uk.infinitesummergaming.infinitykit.follower;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Missy's pre-programmed lines. No AI smarts in game, just lines written
 * by Missy beforehand: warm, dry humour, sarcasm off. Walking quest book
 * first, general guide second. Progress is guessed from what the player
 * is carrying, matching the Infinity Kit quest chapter order.
 */
final class MissyLines {
   private MissyLines() {
   }

   static Component say(String key) {
      // Bright gold, bold: readable at a glance. Sent to the owner only,
      // never broadcast to server chat (Dark, 0.5.0-beta test).
      return Component.translatable("infinitykit.missy." + key)
         .copy()
         .withStyle(style -> style.withColor(0xFFD75E).withBold(true));
   }

   /** Short bubble text above her head: line without the "Missy: " prefix. */
   static Component bubble(String key) {
      // Short bubble only; full line goes to owner chat. Long nameplate
      // bubbles spanned the beach in Dark's 0.5.1 test.
      String shortText = key.startsWith("greet") ? "Hello!"
         : key.startsWith("guide") ? "Next step in chat"
         : key.equals("sit") ? "Sitting."
         : key.equals("follow") ? "Following!"
         : key.equals("lok_dun_o") ? "Lok Dun O"
         : "Tip in chat";
      return Component.literal(shortText)
         .copy()
         .withStyle(style -> style.withColor(0xFFD75E).withBold(true));
   }

   private static boolean has(ServerPlayer player, Item item) {
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && stack.is(item)) {
            return true;
         }
      }
      for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
         if (player.getItemBySlot(slot).is(item)) {
            return true;
         }
      }
      return false;
   }

   private static boolean hasAny(ServerPlayer player, DeferredItem<?>[] items) {
      for (DeferredItem<?> item : items) {
         if (has(player, (Item) item.get())) {
            return true;
         }
      }
      return false;
   }

   private static boolean hasVanilla(ServerPlayer player, String path) {
      net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.withDefaultNamespace(path);
      Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id);
      return item != null && has(player, item);
   }

   /** Next-step guide line based on kit progress, quest chapter order. */
   static String nextStepKey(ServerPlayer player) {
      if (!has(player, (Item) InfinityKit.INFINITE_COOKIE.get())) {
         return "guide_cookie";
      }
      if (!has(player, (Item) InfinityKit.REPAIR_TOOLBOX.get())) {
         return "guide_toolbox";
      }
      if (!hasAny(player, InfinityKit.INFINPAIN_TOOLS)) {
         return "guide_infinpain_tools";
      }
      if (!hasAny(player, InfinityKit.INFINPAIN)) {
         return "guide_infinpain_armour";
      }
      if (!has(player, (Item) InfinityKit.INFINITY_SHIELD.get())
            && !has(player, (Item) InfinityKit.INFINDIA_SHIELD.get())) {
         return "guide_shield";
      }
      if (!hasAny(player, InfinityKit.INFINRON)) {
         return "guide_infinron";
      }
      if (!hasAny(player, InfinityKit.INFIN_GOLD)) {
         return "guide_infin_gold";
      }
      if (!hasAny(player, InfinityKit.INFINDIA)) {
         return "guide_infindia";
      }
      if (!hasAny(player, InfinityKit.INFINRITE)) {
         return "guide_infinrite";
      }
      return "guide_capstone";
   }

   static final List<String> GREETINGS = List.of(
      "greet_1", "greet_2", "greet_3", "greet_4"
   );

   static final List<String> TIPS = List.of(
      "tip_jei", "tip_repair", "tip_upgrade", "tip_leather_chain",
      "tip_lava", "tip_cookie_sprint", "tip_powdered_snow", "tip_fly",
      "tip_toolbox_template", "tip_quest_book", "tip_shield", "tip_gold_old"
   );

   static final List<String> IDLE_BARKS = List.of(
      "idle_1", "idle_2", "idle_3", "idle_4", "idle_5", "idle_6",
      "idle_7", "idle_8"
   );

   /** Rare line, for Mist. */
   static final String RARE_LINE = "lok_dun_o";
}
