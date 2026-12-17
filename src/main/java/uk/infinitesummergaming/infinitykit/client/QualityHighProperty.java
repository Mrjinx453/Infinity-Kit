package uk.infinitesummergaming.infinitykit.client;

import com.mojang.serialization.MapCodec;
import dev.voidmodel.ModelModulesConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Live Infinity Blade model switch (0.4.6-beta, merged from
 * Infinity Sword Test): true = 3D model (HIGH), false = 2D
 * texture blade (LOW). Read every render on this client only,
 * so toggling swaps models on your screen with no reload and
 * never changes what other players see. */
public record QualityHighProperty()
        implements ConditionalItemModelProperty {
    public static final MapCodec<QualityHighProperty> MAP_CODEC =
            MapCodec.unit(QualityHighProperty::new);

    @Override
    public boolean get(ItemStack stack, ClientLevel level,
                       LivingEntity entity, int seed,
                       ItemDisplayContext context) {
        return ModelModulesConfig.qualityHigh();
    }

    @Override
    public MapCodec<QualityHighProperty> type() {
        return MAP_CODEC;
    }
}
