package dev.voidmodel.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * CIT-style held items: when the held stack matches a pack
 * item definition (item id + optional custom name), its
 * boxes draw in hand around the vanilla item. Demo: rename
 * a chest "Infinity Toolbox" in an anvil.
 */
@EventBusSubscriber(modid = "infinitykit",
        value = net.neoforged.api.distmarker.Dist.CLIENT)
public final class HandItemRenderer {
    private HandItemRenderer() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (!dev.voidmodel.ModelModulesConfig
                .engineEnabled()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        ItemStack stack = minecraft.player.getItemInHand(
                event.getHand());
        if (stack.isEmpty()) return;
        Identifier id = BuiltInRegistries.ITEM.getKey(
                stack.getItem());
        if (id == null) return;
        ItemDef def = DefRegistry.itemDefFor(id.toString(),
                stack.getHoverName().getString());
        if (def == null) return;
        boolean right = event.getHand()
                == InteractionHand.MAIN_HAND;
        float side = right ? 1f : -1f;
        Matrix4f pose = new Matrix4f()
                .translate(side * 0.56f, -0.52f, -0.72f)
                .rotateY((float) Math.toRadians(side * -18f))
                .rotateX((float) Math.toRadians(8f))
                .scale(1f / 16f);
        Matrix3f normal = new Matrix3f(pose);
        VmfRenderLayer.Mesh solid = new VmfRenderLayer.Mesh();
        VmfRenderLayer.Mesh emissive =
                new VmfRenderLayer.Mesh();
        float age = minecraft.player.tickCount;
        for (ArmourDef.BoxDef box : def.boxes()) {
            VmfRenderLayer.emit(box, pose, normal,
                    box.emissive() ? emissive : solid, age);
        }
        PoseStack poseStack = event.getPoseStack();
        VmfRenderLayer.submitMesh(poseStack,
                event.getSubmitNodeCollector(), solid,
                def.texture(), false, event.getPackedLight(),
                OverlayTexture.NO_OVERLAY);
        VmfRenderLayer.submitMesh(poseStack,
                event.getSubmitNodeCollector(), emissive,
                def.emissiveTexture(), true,
                LightCoordsUtil.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY);
    }
}
