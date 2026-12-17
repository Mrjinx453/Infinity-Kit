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
        BUILDER.pop();

        BUILDER.push("cookie");
        COOKIE_USES = BUILDER
                .comment("How many bites the infinite cookie holds before it needs to refill.")
                .defineInRange("uses", 8, 1, 64);
        COOKIE_RECHARGE_SECONDS = BUILDER
                .comment("Seconds for one bite of the infinite cookie to come back.")
                .defineInRange("recharge_seconds", 30, 1, 86400);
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
                        "Example: minecraft:netherite_chestplate|examplemod:example_ingot|examplemod:example_chestplate")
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
