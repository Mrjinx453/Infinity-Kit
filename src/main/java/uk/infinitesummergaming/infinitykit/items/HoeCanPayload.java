package uk.infinitesummergaming.infinitykit.items;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> server: cycle hoe-can area while it is held. 0.5.6. */
public record HoeCanPayload() implements CustomPacketPayload {
   public static final Type<HoeCanPayload> TYPE = new Type<>(
      Identifier.fromNamespaceAndPath("infinitykit", "hoe_can_cycle_area"));
   public static final StreamCodec<RegistryFriendlyByteBuf, HoeCanPayload> STREAM_CODEC =
      StreamCodec.unit(new HoeCanPayload());

   @Override
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(HoeCanPayload payload, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            HoeCanItem.cycleArea(player);
         }
      });
   }
}
