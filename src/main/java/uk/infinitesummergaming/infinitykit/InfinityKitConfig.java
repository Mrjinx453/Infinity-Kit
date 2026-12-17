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
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private InfinityKitConfig() {
    }

    private static boolean isValidItemId(Object value) {
        return value instanceof String text && Identifier.tryParse(text) != null;
    }
}
