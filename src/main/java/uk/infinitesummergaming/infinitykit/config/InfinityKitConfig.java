package uk.infinitesummergaming.infinitykit.config;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class InfinityKitConfig {
   private static final Builder BUILDER = new Builder();
   public static final ConfigValue<List<? extends String>> OPTIONAL_ITEMS = BUILDER.comment(
         new String[]{
            "Extra item IDs to add to the Infinity Kit when those items exist.",
            "Use full IDs such as \"minecraft:torch\" or \"examplemod:example_item\".",
            "Missing or invalid items are skipped and logged instead of crashing."
         }
      )
      .defineListAllowEmpty("optional_items", List.of(), () -> "", InfinityKitConfig::isValidItemId);
   public static final IntValue COOKIE_USES = BUILDER.comment("How many bites the infinite cookie holds before it needs to refill.")
      .defineInRange("uses", 8, 1, 64);
   public static final IntValue COOKIE_RECHARGE_SECONDS = BUILDER.comment("Seconds for one bite of the infinite cookie to come back.")
      .defineInRange("recharge_seconds", 30, 1, 86400);
   public static final IntValue UPGRADE_COST = BUILDER.comment("How many of the next material one kit upgrade costs.").defineInRange("upgrade_cost", 2, 1, 64);
   public static final BooleanValue GOLD_LAVA_IMMUNITY = BUILDER.comment(
         "Full armour set that passed through gold makes the player lava/fire immune, kept after upgrading past gold."
      )
      .define("gold_lava_immunity", true);
   public static final ConfigValue<List<? extends String>> MODDED_UPGRADES = BUILDER.comment(
         new String[]{
            "Extra modded upgrade steps beyond netherite, each as fromItemId|materialItemId|toItemId.",
            "Example: minecraft:netherite_chestplate|examplemod:example_ingot|examplemod:example_chestplate",
            "ATM11 Allthemodium example (check exact item IDs in JEI first, names may differ):",
            "modded_upgrades = [",
            "  \"minecraft:netherite_helmet|allthemodium:allthemodium_ingot|allthemodium:allthemodium_helmet\",",
            "  \"minecraft:netherite_chestplate|allthemodium:allthemodium_ingot|allthemodium:allthemodium_chestplate\",",
            "  \"minecraft:netherite_leggings|allthemodium:allthemodium_ingot|allthemodium:allthemodium_leggings\",",
            "  \"minecraft:netherite_boots|allthemodium:allthemodium_ingot|allthemodium:allthemodium_boots\",",
            "  \"minecraft:netherite_sword|allthemodium:allthemodium_ingot|allthemodium:allthemodium_sword\",",
            "  \"minecraft:netherite_axe|allthemodium:allthemodium_ingot|allthemodium:allthemodium_axe\",",
            "  \"minecraft:netherite_shovel|allthemodium:allthemodium_ingot|allthemodium:allthemodium_shovel\",",
            "  \"minecraft:netherite_pickaxe|allthemodium:allthemodium_ingot|allthemodium:allthemodium_pickaxe\"",
            "]"
         }
      )
      .defineListAllowEmpty("modded_upgrades", List.of(), () -> "", var0 -> var0 instanceof String);
   public static final BooleanValue POWDERED_SNOW_BOOTS = BUILDER.comment(
         new String[]{"Chainmail-or-better Infinity Kit boots walk on powdered snow, like leather boots do.", "Set to false to turn this off."}
      )
      .define("powdered_snow_boots", true);
   public static final BooleanValue COOKIE_SPRINT = BUILDER.comment(
         new String[]{
            "Hold the infinite cookie in your main hand and sprint to get a Speed boost.",
            "The boost refreshes while you keep sprinting with the cookie held.",
            "Switch away and it fades. Switch back and it starts again, no cooldown.",
            "Set to false to turn this off. Fighting is still allowed."
         }
      )
      .define("sprint_enabled", true);
   public static final IntValue COOKIE_SPRINT_BONUS = BUILDER.comment(
         "Old percent bonus, kept so old config files still load. Not used now Speed level does the job."
      )
      .defineInRange("sprint_speed_bonus_percent", 20, 0, 100);
   public static final IntValue COOKIE_SPRINT_LEVEL = BUILDER.comment(
         new String[]{"Speed level while sprinting with the cookie.", "Example: 2 means Speed II. 1 means Speed I."}
      )
      .defineInRange("sprint_speed_level", 2, 1, 5);
   public static final IntValue COOKIE_SPRINT_SECONDS = BUILDER.comment(
         new String[]{"Seconds the Speed boost lasts before it needs refreshing.", "Example: 5 means the boost fades 5 seconds after you stop or switch away."}
      )
      .defineInRange("sprint_boost_seconds", 5, 1, 60);
   public static final BooleanValue CRAFTING_GRID_REPAIRS = BUILDER.comment(
         new String[]{"Repair and upgrade kit gear in a crafting grid (toolbox + material).", "Set to false to turn grid repair/upgrade off."}
      )
      .define("crafting_grid_repairs", true);
   public static final BooleanValue SMITHING_UPGRADES = BUILDER.comment(
         new String[]{
            "Upgrade kit gear in a smithing table (toolbox as template + 2 material).",
            "Set to false to turn smithing-table upgrades off.",
            "Turn BOTH this and crafting_grid_repairs off and only vanilla anvil repair is left."
         }
      )
      .define("smithing_upgrades", true);
   public static final IntValue STARTER_TORCHES = BUILDER.comment("Torches in the starter kit. Example: 16 gives 16 torches. Set 0 for none.")
      .defineInRange("starter_torches", 16, 0, 64);
   public static final IntValue STARTER_LANTERNS = BUILDER.comment("Lanterns in the starter kit. Example: 2 gives 2 lanterns. Set 0 for none.")
      .defineInRange("starter_lanterns", 2, 0, 64);
   public static final ConfigValue<List<? extends String>> EXTRA_ITEMS = BUILDER.comment(
         new String[]{
            "Extra items for the starter kit, each as itemId|count.",
            "Leave the list empty for no extras. Missing items are skipped and logged.",
            "Example only, commented out so it does nothing until you copy it:",
            "# extra_items = [\"minecraft:bread|16\", \"minecraft:oak_log|8\"]",
            "To use it: delete the # at the start of that example line,",
            "change the items/counts to what you want, and remove the empty list below."
         }
      )
      .defineListAllowEmpty("extra_items", List.of(), () -> "", var0 -> var0 instanceof String);
   public static final BooleanValue FLY_ENABLED = BUILDER.comment("Allow the /fly shortcut command. Set to false to turn /fly off for everyone.")
      .define("fly_enabled", true);
   public static final IntValue FLY_MINUTES = BUILDER.comment("Minutes of flight one /fly gives. Example: 20 means 20 minutes.")
      .defineInRange("fly_minutes", 20, 1, 1440);
   public static final IntValue FLY_FADE_SECONDS = BUILDER.comment(
         new String[]{"Seconds the fade effect lasts when /fly runs out.", "Example: 30 means 30 seconds to drift down. Set 0 for no fade (you just fall)."}
      )
      .defineInRange("fly_fade_levitation_seconds", 30, 0, 300);
   public static final ConfigValue<String> FLY_FADE_EFFECT = BUILDER.comment(
         new String[]{
            "Effect when /fly runs out, for a soft landing.",
            "Write slow_falling to drift down slowly, or levitation to float up gently.",
            "Example: fly_fade_effect = \"slow_falling\""
         }
      )
      .define(
         "fly_fade_effect",
         "slow_falling",
         var0 -> var0 instanceof String var1 && (var1.equalsIgnoreCase("slow_falling") || var1.equalsIgnoreCase("levitation"))
      );
   public static final DoubleValue WEAPON_DAMAGE_BONUS = BUILDER.comment(
         new String[]{"Extra attack damage on Infinity Kit swords and axes.", "Example: 2.0 means +2 damage on top of vanilla. Set 0 to turn off."}
      )
      .defineInRange("weapon_damage_bonus", 2.0, 0.0, 20.0);
   public static final DoubleValue AXE_SPEED_BONUS = BUILDER.comment(
         new String[]{"Extra attack speed on Infinity Kit axes only (slight).", "Example: 0.2 is a small speed-up. Set 0 to turn off."}
      )
      .defineInRange("axe_speed_bonus", 0.2, 0.0, 2.0);
   public static final BooleanValue INSTALL_QUESTS = BUILDER.comment(
         new String[]{
            "Install the Infinity Kit quest chapter into FTB Quests, if FTB Quests is installed.",
            "Example: true means first start adds an Infinity Kit chapter to the quest book.",
            "Set to false and the mod never touches the quest book at all.",
            "Only our own chapter files are ever written. Other chapters are left alone."
         }
      )
      .define("install_quests", true);
   public static final BooleanValue UPDATE_QUESTS = BUILDER.comment(
         new String[]{
            "When the mod updates, update the Infinity Kit quest chapter to match the new mod version.",
            "Example: true means an older chapter is backed up into a timestamped folder",
            "inside config/ftbquests/quests/ first, then replaced with the new chapter.",
            "Set to false to keep your existing chapter exactly as it is, edits and all.",
            "Deleting the chapter still stays deleted either way."
         }
      )
      .define("update_quests", true);
   public static final BooleanValue MISSY_ENABLED = BUILDER.comment(
         new String[]{
            "Missy the follower: walking quest book and general guide.",
            "Example: true means /ik missy summon and her spawn egg work.",
            "Set to false to turn summoning her off. Existing Missys stay."
         }
      )
      .define("missy_enabled", true);
   public static final DoubleValue MISSY_FOLLOW_DISTANCE = BUILDER.comment(
         new String[]{
            "How far away Missy can be before she hurries to catch up, in blocks.",
            "Example: 3.0 means she follows close. Bigger means she hangs back more.",
            "Far enough away and she teleports to you, like a tamed wolf."
         }
      )
      .defineInRange("missy_follow_distance", 3.0, 2.0, 16.0);
   public static final IntValue MISSY_CHATTINESS = BUILDER.comment(
         new String[]{
            "How often Missy says idle lines on her own. Right-click chat always works.",
            "0 = silent unless clicked. 1 = now and then. 2 = chatty. 3 = very chatty.",
            "Example: missy_chattiness = 1"
         }
      )
      .defineInRange("missy_chattiness", 1, 0, 3);
   public static final DoubleValue MISSY_MAX_HEALTH = BUILDER.comment(
         new String[]{
            "How much health Missy has. Example: 150.0 is her normal tough-guide health.",
            "Lower it to test her death/respawn, raise it to make her harder to kill.",
            "Change it live with: /ik admin config missy_hp 150",
            "She keeps her current health percentage when this changes."
         }
      )
      .defineInRange("missy_max_health", 150.0, 1.0, 1000.0);
   public static final BooleanValue MISSY_INVULNERABLE = BUILDER.comment(
         new String[]{
            "Old god mode, OFF by default since 0.5.3-beta: Missy takes damage",
            "like a normal pet, just with lots of health (see missy_max_health).",
            "Set to true only if you want her unhurtable again.",
            "Void and /kill still work either way.",
            "Note: this is a new setting name on purpose, so an old config with",
            "missy_invulnerable = true does not silently keep god mode on."
         }
      )
      .define("missy_invulnerable_opt_in", false);
   public static final BooleanValue DEBUG_LOG = BUILDER.comment(
         new String[]{
            "Extra Infinity Kit debug lines in the game log (latest.log).",
            "Example: true means Missy summon/dismiss/death/teleport and config",
            "changes print a line starting with [InfinityKit debug].",
            "Set to false for a quiet log. Change it live with:",
            "/ik admin config debug_log true"
         }
      )
      .define("debug_log", false);
   public static final BooleanValue MISSY_CHAT_BUBBLES = BUILDER.comment(
         new String[]{
            "Missy shows what she says above her head for about 10 seconds,",
            "like a chat bubble, as well as in your own chat (only yours,",
            "never server chat). Example: true means bubbles on.",
            "Set to false for chat only. Her nameplate stays Missy either way."
         }
      )
      .define("missy_chat_bubbles", true);
   public static final DoubleValue MISSY_TELEPORT_DISTANCE = BUILDER.comment(
         new String[]{
            "How far away you can get before Missy teleports to catch up,",
            "in blocks. Works however you travelled: walking, flying,",
            "/tp, Waystones, portals. Example: 32.0 is a good default.",
            "She never teleports while sitting/staying."
         }
      )
      .defineInRange("missy_teleport_distance", 32.0, 8.0, 256.0);
   public static final DoubleValue HOE_CAN_GROWTH_CHANCE = BUILDER.comment(
         new String[]{
            "Hoe-can watering: chance each crop in the area gets an extra",
            "growth tick per right-click. Example: 0.25 means 25 percent.",
            "Set 0 to water/hydrate only, with no growth help."
         }
      )
      .defineInRange("hoe_can_growth_chance", 0.25, 0.0, 1.0);
   public static final IntValue HOE_CAN_WATER_PER_BLOCK = BUILDER.comment(
         new String[]{
            "Hoe-can water cost per block watered, in millibuckets.",
            "The can holds 8000 (8 buckets). Example: 2 means a 9x9",
            "watering costs 162, so about 49 full 9x9 waterings per fill.",
            "Bigger number = refill more often."
         }
      )
      .defineInRange("hoe_can_water_per_block_mb", 2, 0, 1000);
   static final ModConfigSpec SPEC = BUILDER.build();

   private InfinityKitConfig() {
   }

   private static boolean isValidItemId(Object var0) {
      return var0 instanceof String var1 && Identifier.tryParse(var1) != null;
   }

   static {
      BUILDER.push("kit");
      BUILDER.pop();
      BUILDER.push("cookie");
      BUILDER.pop();
      BUILDER.push("repairs");
      BUILDER.pop();
      BUILDER.push("commands");
      BUILDER.pop();
      BUILDER.push("upgrades");
      BUILDER.pop();
   }
}
