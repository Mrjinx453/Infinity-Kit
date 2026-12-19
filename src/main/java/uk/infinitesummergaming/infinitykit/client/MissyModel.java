package uk.infinitesummergaming.infinitykit.client;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;

/**
 * Missy's entity model: the 120 VMF boxes Dark approved, as model parts
 * grouped by head/body/arms/legs so she can walk and sit. Static pose
 * otherwise, arms out as modelled. Smooth NPC mesh stays in the viewer;
 * boxes are what Minecraft renders well.
 */
final class MissyModel extends EntityModel<MissyRenderState> {
   private final ModelPart head;
   private final ModelPart body;
   private final ModelPart rightArm;
   private final ModelPart leftArm;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;

   MissyModel() {
      super(buildRoot());
      this.head = this.root.getChild("head");
      this.body = this.root.getChild("body");
      this.rightArm = this.root.getChild("right_arm");
      this.leftArm = this.root.getChild("left_arm");
      this.rightLeg = this.root.getChild("right_leg");
      this.leftLeg = this.root.getChild("left_leg");
   }

   private static ModelPart buildRoot() {
      String[] names = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
      Map<String, List<ModelPart.Cube>> cubes = new HashMap<>();
      for (String name : names) {
         cubes.put(name, new ArrayList<>());
      }
      for (float[] box : MissyModelData.BOXES) {
         String part = names[(int) box[0]];
         cubes.get(part).add(new ModelPart.Cube(
            (int) box[7], (int) box[8],
            box[1], box[2], box[3], box[4], box[5], box[6],
            0.0F, 0.0F, 0.0F, false, 512.0F, 512.0F,
            EnumSet.allOf(Direction.class)));
      }
      Map<String, ModelPart> children = new HashMap<>();
      for (int i = 0; i < names.length; i++) {
         ModelPart part = new ModelPart(cubes.get(names[i]), Map.of());
         part.setPos(MissyModelData.PIVOTS[i][0], MissyModelData.PIVOTS[i][1], MissyModelData.PIVOTS[i][2]);
         children.put(names[i], part);
      }
      return new ModelPart(List.of(), children);
   }

   @Override
   public void setupAnim(MissyRenderState state) {
      super.setupAnim(state);
      float swing = state.walkAnimationPos;
      float amount = Math.min(1.0F, state.walkAnimationSpeed);
      float legSwing = (float) Math.cos(swing * 0.6662F) * 0.9F * amount;
      float armSwing = (float) Math.cos(swing * 0.6662F) * 0.5F * amount;
      this.rightLeg.xRot = legSwing;
      this.leftLeg.xRot = -legSwing;
      this.rightArm.xRot = -armSwing;
      this.leftArm.xRot = armSwing;
      this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
      this.head.xRot = state.xRot * ((float) Math.PI / 180.0F);
      // Sitting: lower whole body 6 units so feet rest near ground
      // instead of hovering at standing hip height (Dark 0.5.1 test).
      float sitDrop = state.sitting ? 6.0F : 0.0F;
      this.head.y = 2.0F + sitDrop;
      this.body.y = 8.0F + sitDrop;
      this.rightArm.y = 8.0F + sitDrop;
      this.leftArm.y = 8.0F + sitDrop;
      this.rightLeg.y = 12.0F + sitDrop;
      this.leftLeg.y = 12.0F + sitDrop;
      if (state.sitting) {
         this.rightLeg.xRot = -1.4F;
         this.leftLeg.xRot = -1.4F;
         this.rightArm.xRot = 0.2F;
         this.leftArm.xRot = 0.2F;
         this.body.xRot = 0.15F;
      } else {
         this.body.xRot = 0.0F;
      }
   }
}
