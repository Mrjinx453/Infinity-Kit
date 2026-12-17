package uk.infinitesummergaming.infinitykit.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.voidmodel.ModelModulesConfig;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

/** Infinity Blade High/Low quality tick (0.4.6-beta, merged
 * from Infinity Sword Test): keybind + sword tooltip.
 * HIGH = 3D model, LOW = 2D texture, switched live by the
 * infinitykit:quality_high condition property. Client-side
 * only: your screen, your setting; friends on a server keep
 * whatever quality they picked. */
@EventBusSubscriber(modid = "infinitykit", value = Dist.CLIENT)
public final class QualityToggle {
    public static final KeyMapping TOGGLE = new KeyMapping(
            "key.infinitykit.toggle_quality",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(
                            "infinitykit", "infinitykit")));

    private static final Set<String> SWORDS = Set.of(
            "minecraft:stone_sword", "minecraft:copper_sword",
            "minecraft:iron_sword", "minecraft:golden_sword",
            "minecraft:diamond_sword",
            "minecraft:netherite_sword");

    private QualityToggle() {
    }

    public static void registerKeys(IEventBus modEventBus) {
        modEventBus.addListener(
                (RegisterKeyMappingsEvent event) ->
                        event.register(TOGGLE));
        modEventBus.addListener(
                (RegisterConditionalItemModelPropertyEvent event) ->
                        event.register(
                                Identifier.fromNamespaceAndPath(
                                        "infinitykit",
                                        "quality_high"),
                                QualityHighProperty.MAP_CODEC));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        while (TOGGLE.consumeClick()) {
            boolean high = ModelModulesConfig.toggleQuality();
            minecraft.player.sendSystemMessage(
                    Component.translatable(high
                            ? "infinitykit.quality.high"
                            : "infinitykit.quality.low"));
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        String id = BuiltInRegistries.ITEM.getKey(
                event.getItemStack().getItem()).toString();
        if (SWORDS.contains(id)) {
            event.getToolTip().add(Component.translatable(
                    ModelModulesConfig.qualityHigh()
                            ? "infinitykit.quality.tooltip_high"
                            : "infinitykit.quality.tooltip_low"));
        }
    }
}
