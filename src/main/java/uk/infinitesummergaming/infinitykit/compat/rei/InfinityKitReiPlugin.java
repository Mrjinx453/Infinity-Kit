package uk.infinitesummergaming.infinitykit.compat.rei;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import uk.infinitesummergaming.infinitykit.compat.RecipeViewerInfo;
import uk.infinitesummergaming.infinitykit.compat.ViewerItems;

/**
 * Native REI integration: one "Infinity Kit Info" category
 * with a display per info page (toolbox repair/upgrade,
 * cookie, gold lava immunity, Infinity Armour 3D sets,
 * Void Model Features pack format). The page's item is the
 * display output, so REI recipe lookup on that item finds
 * the page. No transfer/plus button: nothing here crafts.
 *
 * <p>Optional by construction: REI's API is compileOnly and
 * this class is discovered by REI's {@code @REIPluginClient}
 * annotation scan, so it is never loaded — and REI's classes
 * are never needed — when REI is absent. REI itself needs
 * Architectury + Cloth Config; that is REI's requirement,
 * not Infinity Kit's.</p>
 */
@REIPluginClient
public final class InfinityKitReiPlugin
        implements REIClientPlugin {
    static final CategoryIdentifier<InfoDisplay> INFO =
            CategoryIdentifier.of("infinitykit", "info");

    // removePlusButton is deprecated-for-removal in recent
    // REI but is still the supported way to hide the
    // transfer button; revisit when REI removes it.
    @SuppressWarnings("removal")
    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new InfoCategory(),
                CategoryRegistry.CategoryConfiguration
                        ::removePlusButton);
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (RecipeViewerInfo.InfoPage page
                : RecipeViewerInfo.pages()) {
            registry.add(new InfoDisplay(page));
        }
    }

    /** One info page. Serialized by page id only; the page
     *  is re-read from RecipeViewerInfo on decode, so a
     *  display can never drift from the shared data. */
    static final class InfoDisplay extends BasicDisplay {
        private final RecipeViewerInfo.InfoPage page;

        InfoDisplay(RecipeViewerInfo.InfoPage page) {
            super(List.of(), outputs(page),
                    Optional.of(Identifier.fromNamespaceAndPath(
                            "infinitykit",
                            "info/" + page.id())));
            this.page = page;
        }

        RecipeViewerInfo.InfoPage page() {
            return page;
        }

        private static List<EntryIngredient> outputs(
                RecipeViewerInfo.InfoPage page) {
            ItemStack stack = ViewerItems.stack(page.itemId(), 1);
            return stack.isEmpty() ? List.of()
                    : List.of(EntryIngredients.of(stack));
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return INFO;
        }

        @Override
        public DisplaySerializer<? extends InfoDisplay>
                getSerializer() {
            return SERIALIZER;
        }

        static final DisplaySerializer<InfoDisplay> SERIALIZER =
                DisplaySerializer.of(
                        Codec.STRING.fieldOf("page")
                                .xmap(id -> new InfoDisplay(
                                                requirePage(id)),
                                        display -> display.page
                                                .id()),
                        StreamCodec.composite(
                                ByteBufCodecs.STRING_UTF8,
                                display -> display.page.id(),
                                id -> new InfoDisplay(
                                        requirePage(id))));
    }

    private static RecipeViewerInfo.InfoPage requirePage(
            String pageId) {
        RecipeViewerInfo.InfoPage page =
                RecipeViewerInfo.page(pageId);
        if (page == null) {
            throw new IllegalArgumentException(
                    "Unknown Infinity Kit info page: " + pageId);
        }
        return page;
    }

    static final class InfoCategory
            implements DisplayCategory<InfoDisplay> {
        @Override
        public CategoryIdentifier<? extends InfoDisplay>
                getCategoryIdentifier() {
            return INFO;
        }

        @Override
        public Component getTitle() {
            return Component.literal(
                    RecipeViewerInfo.INFO_TITLE);
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(ViewerItems.stack(
                    RecipeViewerInfo.ICON_ITEM, 1));
        }

        @Override
        public int getDisplayWidth(InfoDisplay display) {
            return 170;
        }

        @Override
        public int getDisplayHeight() {
            return 66;
        }

        @Override
        public List<Widget> setupDisplay(InfoDisplay display,
                                         Rectangle bounds) {
            RecipeViewerInfo.InfoPage page = display.page();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            int x = bounds.x;
            int y = bounds.y;
            if (!display.getOutputEntries().isEmpty()) {
                widgets.add(Widgets.createSlot(
                                new Point(x + 4, y + 4))
                        .entries(display.getOutputEntries()
                                .get(0))
                        .markOutput());
            }
            Component[] tooltip = page.lines().stream()
                    .map(Component::literal)
                    .toArray(Component[]::new);
            widgets.add(Widgets.createLabel(
                    new Point(x + 26, y + 8),
                    Component.literal(page.name()))
                    .leftAligned().tooltip(tooltip));
            // First two body lines under the title; the full
            // page is on the title hover (and in the data
            // file / JEI / EMI info pages).
            List<String> lines = page.lines();
            for (int i = 1; i < Math.min(3, lines.size()); i++) {
                widgets.add(Widgets.createLabel(
                        new Point(x + 4, y + 26 + (i - 1) * 12),
                        Component.literal(
                                truncate(lines.get(i), 34)))
                        .leftAligned().tooltip(tooltip));
            }
            widgets.add(Widgets.createLabel(
                    new Point(x + 4, y + 52),
                    Component.literal(
                            "Hover for the full page."))
                    .leftAligned());
            return widgets;
        }

        private static String truncate(String line, int max) {
            return line.length() <= max ? line
                    : line.substring(0, max - 1) + "\u2026";
        }
    }
}
