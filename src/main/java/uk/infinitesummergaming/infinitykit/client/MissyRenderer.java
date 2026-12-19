package uk.infinitesummergaming.infinitykit.client;
import uk.infinitesummergaming.infinitykit.follower.MissyEntity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import uk.infinitesummergaming.infinitykit.MissyEntity;

/** Renders Missy with the generated colour atlas texture. */
final class MissyRenderer extends MobRenderer<MissyEntity, MissyRenderState, MissyModel> {
   private static final Identifier TEXTURE =
      Identifier.fromNamespaceAndPath("infinitykit", "textures/entity/missy.png");

   MissyRenderer(EntityRendererProvider.Context context) {
      super(context, new MissyModel(), 0.4F);
   }

   @Override
   public Identifier getTextureLocation(MissyRenderState state) {
      return TEXTURE;
   }

   @Override
   public MissyRenderState createRenderState() {
      return new MissyRenderState();
   }

   @Override
   public void extractRenderState(MissyEntity entity, MissyRenderState state, float partialTick) {
      super.extractRenderState(entity, state, partialTick);
      state.sitting = entity.isInSittingPose();
   }
}
