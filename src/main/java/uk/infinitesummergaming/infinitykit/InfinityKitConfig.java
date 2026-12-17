package uk.infinitesummergaming.infinitykit;

import java.util.List;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class InfinityKitConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<List<? extends String>> OPTIONAL_ITEMS;
    public static final ModConfigSpec.IntValue COOKIE_USES;
    public static final ModConfigSpec.IntValue COOKIE_RECHARGE_SECONDS;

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
                .defineInRange("recharge_seconds", 5, 1, 86400);
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private InfinityKitConfig() {
    }

    private static boolean isValidItemId(Object value) {
        return value instanceof String text && Identifier.tryParse(text) != null;
    }
}
