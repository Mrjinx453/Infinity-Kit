package uk.infinitesummergaming.infinitykit.compat;

import java.util.List;

/**
 * Shared recipe-viewer info pages (toolbox repair/upgrade,
 * cookie, gold lava immunity, Infinity Armour 3D sets,
 * Void Model Features pack format). Pure data, no Minecraft
 * or viewer imports, so it is safe to load anywhere; the JEI
 * and REI plugins are the only callers. Mirrors
 * data/infinitykit/recipe_viewer/info.json and the EMI data
 * pages under assets/emi/ — keep all three in sync.
 *
 * <p>Standard recipes (toolbox, Infinity Armour) are shown
 * by viewers directly. Repair/upgrade are custom recipe
 * types, so viewers get these info pages instead of a grid
 * layout. NEI: no standalone NEI exists for 26.1.2 NeoForge;
 * modern NEI-style addons run on top of JEI, so the JEI
 * plugin is the NEI route. No viewer is required — install
 * at most one of JEI/REI/EMI.</p>
 */
public final class RecipeViewerInfo {
    public static final String INFO_TITLE = "Infinity Kit Info";
    public static final String ICON_ITEM =
            "infinitykit:repair_toolbox";

    /** One info page. {@code jei} pages are also registered
     *  as JEI ingredient info; the pack-format page shares
     *  the Infinity Helmet with the armour page, so JEI gets
     *  the armour page there and REI/EMI carry both. */
    public record InfoPage(String id, String name,
                           String itemId, boolean jei,
                           List<String> lines) {
    }

    private static final List<InfoPage> PAGES = List.of(
            new InfoPage("toolbox", "Infinity Repair Toolbox",
                    "infinitykit:repair_toolbox", true,
                    List.of(
                        "Infinity Repair Toolbox — repairs and upgrades soulbound Infinity Kit gear. Never used up.",
                        "Repair (any crafting grid): damaged kit item + matching material = full repair. 1 material at half durability or better; 2 when near-broken (the 2-material repair needs the toolbox in the grid; it is returned).",
                        "Repair materials: leather gear = leather, chain/iron = iron ingot, gold = gold ingot, diamond = diamond, netherite = netherite ingot, stone tools = cobblestone, shield = planks or a log.",
                        "Upgrade: kit item + toolbox + 2 of the next material (config: upgrade_cost, default 2), in a crafting grid or smithing table (toolbox as template). The toolbox is required and never used up; upgrade repairs to full.",
                        "Armour path: leather > chainmail > iron > gold > diamond > netherite (leather > chainmail is vanilla armour only; Infinity armour starts at Infinpain). Own tool path: Infinpain > Infinron > InfinGold > Infindia > Infinrite. Vanilla gear still upgrades along the vanilla path.",
                        "Repair works on damaged kit gear (1-material repair needs soulbound; with the toolbox any matching gear repairs). These are custom recipes, so viewers show this info page instead of a grid layout; the toolbox crafting recipe itself is a normal shaped recipe.")),
            new InfoPage("infinity_tools", "Infinity Tools",
                    "infinitykit:infinpain_pickaxe", true,
                    List.of(
                        "Own Infinity tools in five tiers: Infinpain (stone tier) > Infinron > InfinGold > Infindia > Infinrite — sword, axe, shovel and pickaxe each, blade style with the Low (2D) / High (3D) quality switch (Controls > Infinity Kit).",
                        "Starter kit: Infinron sword plus Infinpain axe, shovel and pickaxe. Infinpain tools are craftable with cobblestone and sticks, and repair with cobblestone; higher tiers repair with their tier material.",
                        "Swords and axes carry +2 attack damage, axes +0.2 attack speed. Durability grows every tier: 700 / 1200 / 1800 / 2500 / 4000.",
                        "With Apotheosis installed, Infinity tools and armour can be reforged and gemmed like normal gear (sword/axe = melee, pickaxe/shovel = breaker). Gems, affixes and enchants survive toolbox upgrades, repair and death. The cookie and toolbox can never be gemmed.")),
            new InfoPage("cookie", "Infinite Cookie",
                    "infinitykit:infinite_cookie", true,
                    List.of(
                        "Infinite Cookie — given once with your Infinity Kit. It is never quite finished and is never consumed.",
                        "Holds 8 bites by default (config: cookie uses). One bite comes back every 30 seconds by default (config: recharge_seconds).",
                        "At 0 uses it looks cracked and cannot be eaten until a bite refills. The bar under it shows uses left.",
                        "No crafting recipe: it arrives with the kit (existing kit owners get it on next login).")),
            new InfoPage("gold_lava", "Gold Set: Lava & Fire Immunity",
                    "minecraft:golden_chestplate", true,
                    List.of(
                        "Pass a full soulbound armour set through gold (upgrade every piece iron > gold with the toolbox) and lava and fire cannot hurt you or wear the set.",
                        "All four worn pieces must have passed through gold. The unlock is kept after upgrading past gold to diamond and netherite.",
                        "Gold still repairs with gold ingots, not lava. Server config can turn this off (gold_lava_immunity, default on).")),
            new InfoPage("infinity_armour_3d", "Infinity Armour & 3D Sets",
                    "minecraft:chainmail_helmet", true,
                    List.of(
                        "Your Infinity Kit armour (leather, chainmail, iron, gold, diamond, netherite tiers) renders as true 3D armour — no duplicate armour items, the kit gear itself is the set.",
                        "Built-in Void Model Features definitions cover leather, chainmail, iron, copper, gold, diamond and netherite armour.",
                        "Only armour a pack/engine definition claims renders 3D; everything else stays vanilla. No EMF/ETF needed.")),
            new InfoPage("engine_pack_format", "Void Model Features Pack Format",
                    "minecraft:chainmail_helmet", false,
                    List.of(
                        "Void Model Features (built into Infinity Kit) lets resource packs define true 3D armour and held items. No EMF/ETF needed.",
                        "Armour: assets/<namespace>/voidmodel/armour/<name>.json — {\"format\":1, \"items\":{\"helmet\":\"<item id>\",\"chestplate\":...,\"leggings\":...,\"boots\":...}, \"texture\":\"<ns>:textures/...\", \"emissive_texture\":..., \"boxes\":[...]}.",
                        "Held item (CIT-style): assets/<namespace>/voidmodel/item/<name>.json — {\"format\":1, \"item\":\"<item id>\", \"match\":{\"name_contains\":\"...\"}, \"texture\":..., \"boxes\":[...]}.",
                        "Each box: {\"slot\":\"helmet|chestplate|leggings|boots\", \"part\":\"head|body|right_arm|left_arm|right_leg|left_leg\", \"from\":[x,y,z], \"to\":[x,y,z], \"color\":\"#RRGGBB\"} in model pixels, part-local (front = -Z, y down). Optional: uv, rotation, emissive, animation (bob/sway/spin), texture_variants, texture_frames + frame_time_ticks, emissive_blink, priority.",
                        "Put the files in a resource pack and enable it; F3+T reloads definitions. If two packs define the same file, the higher-priority pack wins.")));

    public static List<InfoPage> pages() {
        return PAGES;
    }

    public static InfoPage page(String id) {
        for (InfoPage page : PAGES) {
            if (page.id().equals(id)) return page;
        }
        return null;
    }

    private RecipeViewerInfo() {
    }
}
