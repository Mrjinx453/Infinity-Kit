package uk.infinitesummergaming.infinitykit.client;

import com.mojang.serialization.MapCodec;
import dev.voidmodel.ModelModulesConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record QualityHighProperty() implements ConditionalItemModelProperty {
   public static final MapCodec<QualityHighProperty> MAP_CODEC = MapCodec.unit(QualityHighProperty::new);

   public boolean get(ItemStack var1, ClientLevel var2, LivingEntity var3, int var4, ItemDisplayContext var5) {
      return ModelModulesConfig.qualityHigh();
   }

   public MapCodec<QualityHighProperty> type() {
      return MAP_CODEC;
   }
}
