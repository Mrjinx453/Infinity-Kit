package uk.infinitesummergaming.infinitykit;

import java.util.List;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class InfinityKitConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OPTIONAL_ITEMS;
    public static final ModConfigSpec.IntValue COOKIE_USES;
    public static final ModConfigSpec.IntValue COOKIE_RECHARGE_SECONDS;
    public static final ModConfigSpec.IntValue UPGRADE_COST;
    public static final ModConfigSpec.BooleanValue GOLD_LAVA_IMMUNITY;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MODDED_UPGRADES;
    public static final ModConfigSpec.BooleanValue POWDERED_SNOW_BOOTS;
    public static final ModConfigSpec.BooleanValue COOKIE_SPRINT;
    public static final ModConfigSpec.IntValue COOKIE_SPRINT_BONUS;
    public static final ModConfigSpec.IntValue COOKIE_SPRINT_LEVEL;
    public static final ModConfigSpec.IntValue COOKIE_SPRINT_SECONDS;
    public static final ModConfigSpec.BooleanValue CRAFTING_GRID_REPAIRS;
    public static final ModConfigSpec.BooleanValue SMITHING_UPGRADES;
    public static final ModConfigSpec.IntValue STARTER_TORCHES;
    public static final ModConfigSpec.IntValue STARTER_LANTERNS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_ITEMS;
    public static final ModConfigSpec.BooleanValue FLY_ENABLED;
    public static final ModConfigSpec.IntValue FLY_MINUTES;
    public static final ModConfigSpec.IntValue FLY_FADE_SECONDS;
    public static final ModConfigSpec.ConfigValue<String> FLY_FADE_EFFECT;
    public static final ModConfigSpec.DoubleValue WEAPON_DAMAGE_BONUS;
    public static final ModConfigSpec.DoubleValue AXE_SPEED_BONUS;
    public static final ModConfigSpec.BooleanValue INSTALL_QUESTS;
    public static final ModConfigSpec.BooleanValue UPDATE_QUESTS;

    static {
        BUILDER.push("kit");
        OPTIONAL_ITEMS = BUILDER
                .comment(
                        "Extra item IDs to add to the Infinity Kit when those items exist.",
                        "Use full IDs such as \"minecraft:torch\" or \"examplemod:example_item\".",
                        "Missing or invalid items are skipped and logged instead of crashing.")
                .defineListAllowEmpty(
                        "optional_items",
                        List.of(),
                        () -> "",
                        InfinityKitConfig::isValidItemId);
        STARTER_TORCHES = BUILDER
                .comment("Torches in the starter kit. Example: 16 gives 16 torches. Set 0 for none.")
                .defineInRange("starter_torches", 16, 0, 64);
        STARTER_LANTERNS = BUILDER
                .comment("Lanterns in the starter kit. Example: 2 gives 2 lanterns. Set 0 for none.")
                .defineInRange("starter_lanterns", 2, 0, 64);
        EXTRA_ITEMS = BUILDER
                .comment("Extra items for the starter kit, each as itemId|count.",
                        "Leave the list empty for no extras. Missing items are skipped and logged.",
                        "Example only, commented out so it does nothing until you copy it:",
                        "# extra_items = [\"minecraft:bread|16\", \"minecraft:oak_log|8\"]",
                        "To use it: delete the # at the start of that example line,",
                        "change the items/counts to what you want, and remove the empty list below.")
                .defineListAllowEmpty("extra_items", List.of(), () -> "", v -> v instanceof String);
        WEAPON_DAMAGE_BONUS = BUILDER
                .comment("Extra attack damage on Infinity Kit swords and axes.",
                        "Example: 2.0 means +2 damage on top of vanilla. Set 0 to turn off.")
                .defineInRange("weapon_damage_bonus", 2.0, 0.0, 20.0);
        AXE_SPEED_BONUS = BUILDER
                .comment("Extra attack speed on Infinity Kit axes only (slight).",
                        "Example: 0.2 is a small speed-up. Set 0 to turn off.")
                .defineInRange("axe_speed_bonus", 0.2, 0.0, 2.0);
        POWDERED_SNOW_BOOTS = BUILDER
                .comment("Chainmail-or-better Infinity Kit boots walk on powdered snow, like leather boots do.",
                        "Set to false to turn this off.")
                .define("powdered_snow_boots", true);
        BUILDER.pop();

        BUILDER.push("cookie");
        COOKIE_USES = BUILDER
                .comment("How many bites the infinite cookie holds before it needs to refill.")
                .defineInRange("uses", 8, 1, 64);
        COOKIE_RECHARGE_SECONDS = BUILDER
                .comment("Seconds for one bite of the infinite cookie to come back.")
                .defineInRange("recharge_seconds", 30, 1, 86400);
        COOKIE_SPRINT = BUILDER
                .comment("Hold the infinite cookie in your main hand and sprint to get a Speed boost.",
                        "The boost refreshes while you keep sprinting with the cookie held.",
                        "Switch away and it fades. Switch back and it starts again, no cooldown.",
                        "Set to false to turn this off. Fighting is still allowed.")
                .define("sprint_enabled", true);
        COOKIE_SPRINT_LEVEL = BUILDER
                .comment("Speed level while sprinting with the cookie.",
                        "Example: 2 means Speed II. 1 means Speed I.")
                .defineInRange("sprint_speed_level", 2, 1, 5);
        COOKIE_SPRINT_SECONDS = BUILDER
                .comment("Seconds the Speed boost lasts before it needs refreshing.",
                        "Example: 5 means the boost fades 5 seconds after you stop or switch away.")
                .defineInRange("sprint_boost_seconds", 5, 1, 60);
        COOKIE_SPRINT_BONUS = BUILDER
                .comment("Old percent bonus, kept so old config files still load. Not used now Speed level does the job.")
                .defineInRange("sprint_speed_bonus_percent", 20, 0, 100);
        BUILDER.pop();

        BUILDER.push("repairs");
        CRAFTING_GRID_REPAIRS = BUILDER
                .comment("Repair and upgrade kit gear in a crafting grid (toolbox + material).",
                        "Set to false to turn grid repair/upgrade off.")
                .define("crafting_grid_repairs", true);
        SMITHING_UPGRADES = BUILDER
                .comment("Upgrade kit gear in a smithing table (toolbox as template + 2 material).",
                        "Set to false to turn smithing-table upgrades off.",
                        "Turn BOTH this and crafting_grid_repairs off and only vanilla anvil repair is left.")
                .define("smithing_upgrades", true);
        BUILDER.pop();

        BUILDER.push("commands");
        FLY_ENABLED = BUILDER
                .comment("Allow the /fly shortcut command. Set to false to turn /fly off for everyone.")
                .define("fly_enabled", true);
        FLY_MINUTES = BUILDER
                .comment("Minutes of flight one /fly gives. Example: 20 means 20 minutes.")
                .defineInRange("fly_minutes", 20, 1, 1440);
        FLY_FADE_EFFECT = BUILDER
                .comment("Effect when /fly runs out, for a soft landing.",
                        "Write slow_falling to drift down slowly, or levitation to float up gently.",
                        "Example: fly_fade_effect = \"slow_falling\"")
                .define("fly_fade_effect", "slow_falling",
                        v -> v instanceof String s
                                && (s.equalsIgnoreCase("slow_falling") || s.equalsIgnoreCase("levitation")));
        FLY_FADE_SECONDS = BUILDER
                .comment("Seconds the fade effect lasts when /fly runs out.",
                        "Example: 30 means 30 seconds to drift down. Set 0 for no fade (you just fall).")
                .defineInRange("fly_fade_levitation_seconds", 30, 0, 300);
        BUILDER.pop();

        BUILDER.push("upgrades");
        UPGRADE_COST = BUILDER
                .comment("How many of the next material one kit upgrade costs.")
                .defineInRange("upgrade_cost", 2, 1, 64);
        GOLD_LAVA_IMMUNITY = BUILDER
                .comment("Full armour set that passed through gold makes the player lava/fire immune, kept after upgrading past gold.")
                .define("gold_lava_immunity", true);
        MODDED_UPGRADES = BUILDER
                .comment("Extra modded upgrade steps beyond netherite, each as fromItemId|materialItemId|toItemId.",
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
                        "]")
                .defineListAllowEmpty("modded_upgrades", List.of(), () -> "", v -> v instanceof String);
        BUILDER.pop();

        BUILDER.push("quests");
        INSTALL_QUESTS = BUILDER
                .comment("Install the Infinity Kit quest chapter into FTB Quests, if FTB Quests is installed.",
                        "Example: true means first start adds an Infinity Kit chapter to the quest book.",
                        "Set to false and the mod never touches the quest book at all.",
                        "Only our own chapter files are ever written. Other chapters are left alone.")
                .define("install_quests", true);
        UPDATE_QUESTS = BUILDER
                .comment("When the mod updates, update the Infinity Kit quest chapter to match the new mod version.",
                        "Example: true means an older chapter is backed up into a timestamped folder",
                        "inside config/ftbquests/quests/ first, then replaced with the new chapter.",
                        "Set to false to keep your existing chapter exactly as it is, edits and all.",
                        "Deleting the chapter still stays deleted either way.")
                .define("update_quests", true);
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private InfinityKitConfig() {
    }

    private static boolean isValidItemId(Object value) {
        return value instanceof String text && Identifier.tryParse(text) != null;
    }
}
